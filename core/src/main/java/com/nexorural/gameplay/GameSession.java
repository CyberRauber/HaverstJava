package com.nexorural.gameplay;

import com.nexorural.automation.DroneProgram;
import com.nexorural.automation.ProgramResult;
import com.nexorural.drone.DroneFleet;
import com.nexorural.farm.CropType;
import com.nexorural.farm.Tile;
import com.nexorural.inventory.Inventory;
import com.nexorural.inventory.Resource;
import com.nexorural.mining.MineWorld;
import com.nexorural.progression.LearningMission;
import com.nexorural.progression.GameStatistics;
import com.nexorural.progression.Progression;
import com.nexorural.progression.ProgramFeature;
import com.nexorural.save.GameSave;
import com.nexorural.technology.TechTree;
import com.nexorural.technology.Technology;
import com.nexorural.world.Direction;
import com.nexorural.world.FarmWorld;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/** Complete offline model used by desktop and Android launchers. */
public final class GameSession {
    private Inventory inventory;
    private FarmWorld farm;
    private MineWorld mine;
    private Shop shop;
    private DroneFleet fleet;
    private Progression progression;
    private TechTree techTree;
    private GameStatistics statistics;
    private String program;
    private ProgramResult lastResult;
    private boolean simulationMode;
    private final EnumSet<ProgramFeature> unlockedFeatures=EnumSet.of(ProgramFeature.HARVEST,ProgramFeature.MOVEMENT);

    public GameSession(){reset();}
    public void reset(){
        inventory=new Inventory();farm=new FarmWorld(8,8,inventory);mine=new MineWorld(8,8,5,inventory);shop=new Shop(inventory);
        fleet=new DroneFleet();progression=new Progression();techTree=new TechTree();
        unlockedFeatures.clear();unlockedFeatures.add(ProgramFeature.HARVEST);unlockedFeatures.add(ProgramFeature.MOVEMENT);
        program="// Colha uma fileira de grama para obter feno\n"+
            "drone.harvest();\ndrone.move(EAST);\ndrone.harvest();\ndrone.move(EAST);\n"+
            "drone.harvest();\ndrone.move(EAST);\ndrone.harvest();\ndrone.move(EAST);\n"+
            "drone.harvest();\ndrone.move(EAST);\ndrone.harvest();\ndrone.move(EAST);\n"+
            "drone.harvest();\ndrone.move(EAST);\ndrone.harvest();";
        fleet.active().program=program;statistics=new GameStatistics();lastResult=null;simulationMode=false;
    }
    public ProgramResult runProgram(){return runProgram(program,false);}
    public ProgramResult runProgram(String source,boolean simulation){return runProgram(source,simulation,0,new AtomicBoolean(false));}
    public ProgramResult runProgram(String source,boolean simulation,long stepDelayMs,AtomicBoolean cancelled){
        program=source==null?"":source;
        if(fleet.active()!=null)fleet.active().program=program;
        int cropsBefore=sumCrops(),woodBefore=inventory.count(Resource.WOOD),mineralsBefore=sumMinerals(),coinsBefore=inventory.coins();
        FarmWorld targetFarm=farm;MineWorld targetMine=mine;Inventory targetInventory=inventory;Shop targetShop=shop;DroneFleet targetFleet=fleet;
        if(simulation){targetInventory=copyInventory(inventory);targetFarm=farm.copy(targetInventory);targetMine=mine.copy(targetInventory);targetShop=new Shop(targetInventory);targetFleet=copyFleet(fleet);}
        ProgramResult result=new DroneProgram(20_000,stepDelayMs>0&&!simulation?30_000:250).run(program,targetFarm,targetMine,targetInventory,targetShop,targetFleet,unlockedFeatures,simulation?0:stepDelayMs,cancelled);
        if(!simulation){if(fleet.active()!=null)fleet.active().status=result.success()?"Concluído":"Erro: "+result.error();statistics.recordProgram(result.instructions());statistics.recordCrops(Math.max(0,sumCrops()-cropsBefore));statistics.recordWood(Math.max(0,inventory.count(Resource.WOOD)-woodBefore));statistics.recordMinerals(Math.max(0,sumMinerals()-mineralsBefore));if(inventory.coins()>coinsBefore)statistics.recordSale();}
        lastResult=result;simulationMode=simulation;
        if(result.success()&&!simulation)checkMission(program);
        return result;
    }
    private void checkMission(String source){
        LearningMission mission=progression.currentMission();if(mission==null)return;
        String s=source.replaceAll("(?s)/\\*.*?\\*/","").replaceAll("//.*","").toLowerCase();boolean qualifies=switch(mission){
            case COMMANDS -> s.contains("drone.harvest(");
            case VARIABLES -> (s.contains("int ")||s.contains("double ")||s.contains("boolean ")||s.contains("string "))&&(s.contains("="));
            case CONDITIONS -> (s.contains("if (")||s.contains("if("))&&s.contains("drone.canharvest(");
            case LOOPS -> s.contains("while (")||s.contains("while(")||s.contains("for (")||s.contains("for(");
            case METHODS -> s.contains("void ")&&s.contains("(")&&s.contains(");");
            case MINING -> s.contains("mine.dig(")||s.contains("mine.descend(");
        };
        if(qualifies&&progression.complete(mission))inventory.earn(mission.reward);
    }
    public int selectNextDrone(){int id=fleet.selectNext();program=fleet.active().program;return id;}
    public int activeDroneId(){return fleet.activeId();}
    public void setProgram(String value){program=value==null?"":value;if(fleet.active()!=null)fleet.active().program=program;}
    public boolean advanceDay(){farm.advanceTick();statistics.recordDay();return true;}
    public boolean unlock(Technology technology){
        if(!techTree.unlock(technology,inventory,progression.level()))return false;
        if(technology==Technology.CARROT_SEEDS)farm.unlockCrop(CropType.CARROT);
        if(technology==Technology.ADVANCED_CROPS){farm.unlockCrop(CropType.PUMPKIN);farm.unlockCrop(CropType.SUNFLOWER);}
        if(technology==Technology.CACTUS_GRAFTING)farm.unlockCrop(CropType.CACTUS);
        if(technology==Technology.MUSHROOM_LAB)farm.unlockCrop(CropType.MUSHROOM);
        if(technology==Technology.MINING_DRILL){mine.setDrillPower(2);mine.unlockDepth(2);}
        if(technology==Technology.DEEP_MINING){mine.setDrillPower(5);mine.unlockDepth(5);}
        if(technology==Technology.AUTOMATION_BAY){fleet.setMaxDrones(4);DroneFleet.Drone drone=fleet.spawn();if(drone!=null)farm.spawnDrone();}
        return true;
    }
    public boolean isFeatureUnlocked(ProgramFeature feature){return unlockedFeatures.contains(feature);}
    public boolean canUnlockFeature(ProgramFeature feature){return feature!=null&&!unlockedFeatures.contains(feature)&&feature.isAvailable(unlockedFeatures)&&(feature.cost==0||inventory.count(feature.resource)>=feature.cost);}
    public boolean unlockFeature(ProgramFeature feature){if(!canUnlockFeature(feature))return false;if(feature.cost>0&&!inventory.remove(feature.resource,feature.cost))return false;unlockedFeatures.add(feature);return true;}
    public Set<ProgramFeature> unlockedFeatures(){return Set.copyOf(unlockedFeatures);}
    public boolean buy(Resource resource,int amount){return shop.buy(resource,amount);}
    public boolean sell(Resource resource){boolean sold=shop.trade(resource);if(sold)statistics.recordSale();return sold;}
    /** Harvest using the currently selected drone and update real-action statistics. */
    public boolean harvestActive(){
        boolean harvested=farm.harvest(fleet.activeId());
        if(harvested)statistics.recordCrops(1);
        return harvested;
    }
    public boolean completeCurrentMissionWithExample(){LearningMission m=progression.currentMission();if(m==null)return false;ProgramResult result=runProgram(m.example,false);return result.success()&&progression.isCompleted(m);}
    public ProgramResult simulate(String code){return runProgram(code,true);}
    public GameSave toSave(){
        GameSave s=new GameSave();s.coins=inventory.coins();s.inventoryCapacity=inventory.capacity();
        Map<Resource,Integer> items=inventory.snapshot();s.itemNames=new String[items.size()];s.itemCounts=new int[items.size()];int i=0;for(Map.Entry<Resource,Integer>e:items.entrySet()){s.itemNames[i]=e.getKey().name();s.itemCounts[i]=e.getValue();i++;}
        s.version=6;s.unlockedFeatures=unlockedFeatures.stream().map(Enum::name).toArray(String[]::new);
        s.width=farm.getWidth();s.height=farm.getHeight();s.droneX=farm.getX();s.droneY=farm.getY();s.direction=farm.getDirection().name();s.ticks=farm.getTicks();
        s.harvestedNodes=farm.harvestedNodesCopy();s.tilled=new boolean[s.height][s.width];s.watered=new boolean[s.height][s.width];s.crops=new String[s.height][s.width];s.growth=new int[s.height][s.width];s.grassReady=new boolean[s.height][s.width];s.grassRecovery=new int[s.height][s.width];
        for(int y=0;y<s.height;y++)for(int x=0;x<s.width;x++){Tile t=farm.tileAt(x,y);s.tilled[y][x]=t.isTilled();s.watered[y][x]=t.isWatered();s.crops[y][x]=t.getCrop()==null?"":t.getCrop().name();s.growth[y][x]=t.getGrowth();s.grassReady[y][x]=t.isGrassReady();s.grassRecovery[y][x]=t.getGrassRecovery();}
        s.unlockedCrops=farm.unlockedCrops().stream().map(Enum::name).toArray(String[]::new);
        s.unlockedTech=techTree.snapshot().stream().map(Enum::name).toArray(String[]::new);
        s.completedMissions=progression.completed().stream().map(Enum::name).toArray(String[]::new);s.xp=progression.xp();s.program=program;
        s.dronePrograms=fleet.all().stream().map(d->d.program).toArray(String[]::new);s.activeDroneId=fleet.activeId();
        s.droneXs=farm.droneXs();s.droneYs=farm.droneYs();s.droneDirections=farm.droneDirections();
        s.mineDepth=mine.depth();s.mineX=mine.x();s.mineY=mine.y();s.drillPower=mine.drillPower();s.mineDepleted=mine.depletedCopy();
        s.programsExecuted=statistics.programsExecuted();s.instructionsExecuted=statistics.instructionsExecuted();
        s.daysAdvanced=statistics.daysAdvanced();s.cropsHarvested=statistics.cropsHarvested();
        s.woodCollected=statistics.woodCollected();s.mineralsMined=statistics.mineralsMined();s.itemsSold=statistics.itemsSold();
        return s;
    }
    public void restore(GameSave s){
        if(s==null||s.version<1||s.version>6)throw new IllegalArgumentException("Save não suportado");
        if(s.version==1){if(s.coins>30)inventory.earn(s.coins-30);else if(s.coins<30)inventory.spend(30-s.coins);if(s.program!=null)program=s.program;if(fleet.active()!=null)fleet.active().program=program;return;}
        if(s.width<2||s.height<2||s.width>32||s.height>32)throw new IllegalArgumentException("Dimensões salvas inválidas");
        Inventory newInventory=new Inventory(Math.max(10,s.inventoryCapacity),0);EnumSet<Resource>seen=EnumSet.noneOf(Resource.class);java.util.EnumMap<Resource,Integer> restored=new java.util.EnumMap<>(Resource.class);
        if(s.itemNames!=null&&s.itemCounts!=null){if(s.itemNames.length!=s.itemCounts.length)throw new IllegalArgumentException("Inventário salvo inválido");for(int i=0;i<s.itemNames.length;i++){Resource r=Resource.valueOf(s.itemNames[i]);if(!seen.add(r)||s.itemCounts[i]<0)throw new IllegalArgumentException("Item salvo inválido");restored.put(r,s.itemCounts[i]);}}
        newInventory.restore(restored,Math.max(0,s.coins));FarmWorld newFarm=new FarmWorld(s.width,s.height,newInventory);
        validateGrid(s.tilled,s.height,s.width);validateGrid(s.watered,s.height,s.width);validateGrid(s.crops,s.height,s.width);validateGrid(s.growth,s.height,s.width);
        for(int y=0;y<s.height;y++)for(int x=0;x<s.width;x++){CropType crop=(s.crops[y][x]==null||s.crops[y][x].isEmpty())?null:CropType.valueOf(s.crops[y][x]);newFarm.tileAt(x,y).restore(s.tilled[y][x],s.watered[y][x],crop,s.growth[y][x]);if(s.version>=6&&s.grassReady!=null&&s.grassRecovery!=null)newFarm.tileAt(x,y).restoreGrassState(s.grassReady[y][x],s.grassRecovery[y][x]);}
        if(s.version>=4&&s.harvestedNodes!=null)newFarm.restoreHarvestedNodes(s.harvestedNodes);
        EnumSet<CropType>unlocked=EnumSet.of(CropType.WHEAT);if(s.unlockedCrops!=null)for(String n:s.unlockedCrops)unlocked.add(CropType.valueOf(n));newFarm.restoreUnlockedCrops(unlocked);
        newFarm.restorePosition(s.droneX,s.droneY,Direction.valueOf(s.direction),Math.max(0,s.ticks));
        if(s.version>=3&&s.droneXs!=null&&s.droneYs!=null&&s.droneDirections!=null)newFarm.restoreDrones(s.droneXs,s.droneYs,s.droneDirections);
        TechTree newTech=new TechTree();EnumSet<Technology>tech=EnumSet.noneOf(Technology.class);if(s.unlockedTech!=null)for(String n:s.unlockedTech)tech.add(Technology.valueOf(n));newTech.restore(tech);
        MineWorld newMine=new MineWorld(8,8,5,newInventory);if(tech.contains(Technology.MINING_DRILL))newMine.unlockDepth(2);if(tech.contains(Technology.DEEP_MINING))newMine.unlockDepth(5);int drill=tech.contains(Technology.DEEP_MINING)?5:tech.contains(Technology.MINING_DRILL)?2:1;newMine.restoreState(s.mineDepth,s.mineX,s.mineY,drill,s.mineDepleted);
        Progression newProgress=new Progression();EnumSet<LearningMission>done=EnumSet.noneOf(LearningMission.class);if(s.completedMissions!=null)for(String n:s.completedMissions)done.add(LearningMission.valueOf(n));newProgress.restore(done,s.xp);
        DroneFleet newFleet=new DroneFleet();if(tech.contains(Technology.AUTOMATION_BAY))newFleet.setMaxDrones(4);newFleet.restorePrograms(s.dronePrograms);
        if(newFleet.size()!=newFarm.getDroneCount())throw new IllegalArgumentException("Save possui quantidade incompatível de drones");
        if(s.version>=3&&!newFleet.select(s.activeDroneId))throw new IllegalArgumentException("Drone ativo no save não existe");
        inventory=newInventory;farm=newFarm;mine=newMine;shop=new Shop(inventory);techTree=newTech;progression=newProgress;fleet=newFleet;
        unlockedFeatures.clear();
        if(s.version<6||s.unlockedFeatures==null) unlockedFeatures.addAll(EnumSet.allOf(ProgramFeature.class));
        else for(String name:s.unlockedFeatures) unlockedFeatures.add(ProgramFeature.valueOf(name));
        unlockedFeatures.add(ProgramFeature.HARVEST);unlockedFeatures.add(ProgramFeature.MOVEMENT);
        statistics=new GameStatistics();if(s.version>=5)statistics.restore(s.programsExecuted,s.instructionsExecuted,s.daysAdvanced,s.cropsHarvested,s.woodCollected,s.mineralsMined,s.itemsSold);
        program=s.program==null?"":s.program;if(fleet.active()!=null)fleet.active().program=program;lastResult=null;
    }
    private int sumCrops(){
        int total=0;
        for(Resource resource:Resource.values())if(resource.isCrop())total+=inventory.count(resource);
        return total;
    }
    private int sumMinerals(){
        return inventory.count(Resource.STONE)+inventory.count(Resource.COPPER)
            +inventory.count(Resource.IRON)+inventory.count(Resource.CRYSTAL);
    }
    private static void validateGrid(boolean[][] grid,int h,int w){if(grid==null||grid.length!=h)throw new IllegalArgumentException("Altura de terreno inválida");for(boolean[] row:grid)if(row==null||row.length!=w)throw new IllegalArgumentException("Largura de terreno inválida");}
    private static void validateGrid(String[][] grid,int h,int w){if(grid==null||grid.length!=h)throw new IllegalArgumentException("Altura de terreno inválida");for(String[] row:grid)if(row==null||row.length!=w)throw new IllegalArgumentException("Largura de terreno inválida");}
    private static void validateGrid(int[][] grid,int h,int w){if(grid==null||grid.length!=h)throw new IllegalArgumentException("Altura de terreno inválida");for(int[] row:grid)if(row==null||row.length!=w)throw new IllegalArgumentException("Largura de terreno inválida");}
    private static Inventory copyInventory(Inventory original){Inventory copy=new Inventory(original.capacity(),0);copy.restore(original.snapshot(),original.coins());return copy;}
    private static DroneFleet copyFleet(DroneFleet original){DroneFleet copy=new DroneFleet();copy.setMaxDrones(original.maxDrones());copy.restorePrograms(original.all().stream().map(d->d.program).toList());copy.select(original.activeId());return copy;}
    public Inventory inventory(){return inventory;}public FarmWorld farm(){return farm;}public MineWorld mine(){return mine;}public Shop shop(){return shop;}public DroneFleet fleet(){return fleet;}
    public Progression progression(){return progression;}public TechTree techTree(){return techTree;}public GameStatistics statistics(){return statistics;}public LearningMission currentMission(){return progression.currentMission();}
    public String program(){return program;}public ProgramResult lastResult(){return lastResult;}public boolean simulationMode(){return simulationMode;}
}
