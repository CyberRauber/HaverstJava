package com.nexorural.world;

import com.nexorural.farm.CropType;
import com.nexorural.farm.Tile;
import com.nexorural.farm.WorldNodeType;
import com.nexorural.inventory.Resource;
import com.nexorural.inventory.Inventory;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/** Shared farm grid with up to four independently positioned drones. */
public final class FarmWorld {
    private final int width, height;
    private final Tile[][] tiles;
    private final WorldNodeType[][] nodes;
    private final boolean[][] harvestedNodes;
    private final Inventory inventory;
    private final int[] droneX = new int[4];
    private final int[] droneY = new int[4];
    private final Direction[] droneDirection = new Direction[]{Direction.NORTH,Direction.NORTH,Direction.NORTH,Direction.NORTH};
    private int droneCount=1;
    private long ticks;
    private final Set<CropType> unlockedCrops = EnumSet.of(CropType.WHEAT);

    public FarmWorld(int width,int height,Inventory inventory){
        if(width<2||height<2||width>64||height>64||inventory==null)throw new IllegalArgumentException("Dimensões inválidas");
        this.width=width;this.height=height;this.inventory=inventory;
        tiles=new Tile[height][width];nodes=new WorldNodeType[height][width];harvestedNodes=new boolean[height][width];
        for(int row=0;row<height;row++)for(int col=0;col<width;col++)tiles[row][col]=new Tile();
        placeNode(2,2,WorldNodeType.TREE);placeNode(6,5,WorldNodeType.TREE);placeNode(1,5,WorldNodeType.TREE);
        placeNode(5,3,WorldNodeType.SHRUB);placeNode(3,6,WorldNodeType.SHRUB);
    }
    private void placeNode(int x,int y,WorldNodeType type){if(inside(x,y))nodes[y][x]=type;}
    public WorldNodeType nodeAt(int x,int y){if(!inside(x,y)||harvestedNodes[y][x])return null;return nodes[y][x];}
    public WorldNodeType nodeAtDrone(int droneId){int i=index(droneId);return nodeAt(droneX[i],droneY[i]);}
    public boolean canChop(int droneId){return nodeAtDrone(droneId)==WorldNodeType.TREE;}
    public boolean chop(int droneId){if(!canChop(droneId))return false;int i=index(droneId),x=droneX[i],y=droneY[i];if(!inventory.add(Resource.WOOD,3))return false;harvestedNodes[y][x]=true;return true;}
    public boolean canGather(int droneId){return nodeAtDrone(droneId)==WorldNodeType.SHRUB;}
    public boolean gather(int droneId){if(!canGather(droneId))return false;int i=index(droneId),x=droneX[i],y=droneY[i];if(!inventory.add(Resource.WOOD,1))return false;harvestedNodes[y][x]=true;return true;}
    public boolean[][] harvestedNodesCopy(){boolean[][]copy=new boolean[height][width];for(int y=0;y<height;y++)System.arraycopy(harvestedNodes[y],0,copy[y],0,width);return copy;}
    public void restoreHarvestedNodes(boolean[][] data){if(data==null||data.length==0)return;if(data.length!=height)throw new IllegalArgumentException("Estado de árvores incompatível");for(int y=0;y<height;y++){if(data[y]==null||data[y].length!=width)throw new IllegalArgumentException("Estado de árvores incompatível");System.arraycopy(data[y],0,harvestedNodes[y],0,width);}}

    private int index(int id){if(id<1||id>droneCount)throw new IllegalArgumentException("Drone não encontrado: "+id);return id-1;}
    private boolean inside(int x,int y){return x>=0&&y>=0&&x<width&&y<height;}
    private boolean occupied(int x,int y,int except){for(int i=0;i<droneCount;i++)if(i!=except&&droneX[i]==x&&droneY[i]==y)return true;return false;}
    public synchronized boolean move(Direction direction){return move(1,direction);}
    public synchronized boolean move(int droneId,Direction direction){int i=index(droneId);if(direction==null)return false;droneDirection[i]=direction;int nx=droneX[i]+direction.dx,ny=droneY[i]+direction.dy;if(!inside(nx,ny)||occupied(nx,ny,i))return false;droneX[i]=nx;droneY[i]=ny;return true;}
    public boolean moveToForUi(int x,int y){return moveToForUi(1,x,y);}
    public synchronized boolean moveToForUi(int droneId,int x,int y){int i=index(droneId);if(!inside(x,y)||occupied(x,y,i))return false;droneX[i]=x;droneY[i]=y;return true;}
    public int spawnDrone(){if(droneCount>=4)return -1;int primaryX=droneX[0],primaryY=droneY[0];
        for(int radius=1;radius<Math.max(width,height);radius++)for(int y=0;y<height;y++)for(int x=0;x<width;x++){
            if(Math.abs(x-primaryX)+Math.abs(y-primaryY)!=radius||occupied(x,y,-1))continue;
            int index=droneCount++;droneX[index]=x;droneY[index]=y;droneDirection[index]=Direction.NORTH;return index+1;
        }
        return -1;
    }
    public boolean till(){return till(1);}public boolean till(int droneId){return nodeAtDrone(droneId)==null&&tile(droneId).till();}
    public boolean plant(CropType crop){return plant(1,crop);}
    public boolean plant(int droneId,CropType crop){if(crop==null||!unlockedCrops.contains(crop)||nodeAtDrone(droneId)!=null)return false;if(!inventory.remove(crop.seed,1))return false;if(tile(droneId).plant(crop))return true;inventory.add(crop.seed,1);return false;}
    public boolean plant(String cropName){return plant(1,cropName);}public boolean plant(int droneId,String cropName){try{return plant(droneId,CropType.valueOf(cropName.trim().toUpperCase()));}catch(RuntimeException ex){throw new IllegalArgumentException("Planta desconhecida: "+cropName);}}
    public boolean water(){return water(1);}public boolean water(int droneId){return nodeAtDrone(droneId)==null&&tile(droneId).water();}
    public boolean canHarvest(){return canHarvest(1);}public boolean canHarvest(int droneId){return tile(droneId).canHarvest();}
    public boolean harvest(){return harvest(1);}
    public synchronized boolean harvest(int droneId){
        Tile target=tile(droneId);
        CropType crop=target.harvest();
        if(crop!=null){
            if(!inventory.add(crop.harvest,1)){target.restore(true,false,crop,crop.growthTicks);return false;}
            return true;
        }
        if(nodeAtDrone(droneId)==null&&target.harvestGrass()){
            if(!inventory.add(Resource.HAY,1)){target.restoreGrassState(true,0);return false;}
            return true;
        }
        return false;
    }
    private Tile tile(int droneId){int i=index(droneId);return tiles[droneY[i]][droneX[i]];}
    public synchronized void advanceTick(){ticks++;for(Tile[] row:tiles)for(Tile t:row)t.tick();}
    public void advanceTicks(int amount){if(amount<0||amount>10000)throw new IllegalArgumentException("Ciclo inválido");for(int i=0;i<amount;i++)advanceTick();}
    public synchronized Tile tileAt(int x,int y){if(!inside(x,y))throw new IndexOutOfBoundsException("Terreno fora do mapa");return tiles[y][x];}
    public void unlockCrop(CropType crop){if(crop!=null)unlockedCrops.add(crop);}
    public boolean isCropUnlocked(CropType crop){return unlockedCrops.contains(crop);}
    public Set<CropType> unlockedCrops(){return Set.copyOf(unlockedCrops);}
    public void restoreUnlockedCrops(Set<CropType> crops){unlockedCrops.clear();unlockedCrops.add(CropType.WHEAT);if(crops!=null)unlockedCrops.addAll(crops);}
    public int getX(){return getX(1);}public int getY(){return getY(1);}public Direction getDirection(){return getDirection(1);}
    public synchronized int getX(int id){return droneX[index(id)];}public synchronized int getY(int id){return droneY[index(id)];}public synchronized Direction getDirection(int id){return droneDirection[index(id)];}
    public int getWidth(){return width;}public int getHeight(){return height;}public long getTicks(){return ticks;}public Inventory getInventory(){return inventory;}
    public int getDroneCount(){return droneCount;}
    public int getWateredTiles(){int n=0;for(Tile[] row:tiles)for(Tile t:row)if(t.isWatered())n++;return n;}
    public int getGrowingCrops(){int n=0;for(Tile[] row:tiles)for(Tile t:row)if(t.getCrop()!=null)n++;return n;}
    public Tile[][] tilesCopy(){Tile[][]copy=new Tile[height][width];for(int r=0;r<height;r++)copy[r]=Arrays.copyOf(tiles[r],width);return copy;}
    public FarmWorld copy(Inventory targetInventory){FarmWorld copy=new FarmWorld(width,height,targetInventory);for(int r=0;r<height;r++)for(int c=0;c<width;c++){Tile t=tiles[r][c];copy.tiles[r][c].restore(t.isTilled(),t.isWatered(),t.getCrop(),t.getGrowth());copy.tiles[r][c].restoreGrassState(t.isGrassReady(),t.getGrassRecovery());}copy.restorePosition(droneX[0],droneY[0],droneDirection[0],ticks);copy.restoreUnlockedCrops(unlockedCrops);copy.restoreHarvestedNodes(harvestedNodesCopy());copy.restoreDrones(Arrays.copyOf(droneX,droneCount),Arrays.copyOf(droneY,droneCount),Arrays.stream(Arrays.copyOf(droneDirection,droneCount)).map(Direction::name).toArray(String[]::new));return copy;}
    public void restorePosition(int x,int y,Direction direction,long savedTicks){if(!inside(x,y)||direction==null||savedTicks<0)throw new IllegalArgumentException("Posição salva inválida");droneX[0]=x;droneY[0]=y;droneDirection[0]=direction;ticks=savedTicks;}
    public int[] droneXs(){return Arrays.copyOf(droneX,droneCount);}public int[] droneYs(){return Arrays.copyOf(droneY,droneCount);}public String[] droneDirections(){String[]s=new String[droneCount];for(int i=0;i<droneCount;i++)s[i]=droneDirection[i].name();return s;}
    public void restoreDrones(int[] xs,int[] ys,String[] directions){if(xs==null||ys==null||directions==null||xs.length<1||xs.length>4||xs.length!=ys.length||xs.length!=directions.length)throw new IllegalArgumentException("Lista de drones salva inválida");droneCount=xs.length;for(int i=0;i<droneCount;i++){if(!inside(xs[i],ys[i]))throw new IllegalArgumentException("Posição de drone inválida");Direction d=Direction.valueOf(directions[i]);for(int j=0;j<i;j++)if(xs[i]==xs[j]&&ys[i]==ys[j])throw new IllegalArgumentException("Drones não podem ocupar o mesmo terreno");droneX[i]=xs[i];droneY[i]=ys[i];droneDirection[i]=d;}}
}
