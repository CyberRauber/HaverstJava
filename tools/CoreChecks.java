import com.nexorural.automation.ProgramResult;
import com.nexorural.gameplay.GameSession;
import com.nexorural.inventory.Resource;
import com.nexorural.progression.LearningMission;
import com.nexorural.progression.Achievement;
import com.nexorural.technology.Technology;

public final class CoreChecks {
    private static int checks;
    private static void ok(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    public static void main(String[] args){
        GameSession game=new GameSession();
        ProgramResult first=game.runProgram();ok(first.success(),"Java Main wrapper: "+first.error());
        ok(game.currentMission()==LearningMission.VARIABLES,"First lesson should advance");
        ok(game.farm().getGrowingCrops()==1,"First lesson should plant a crop");
        ok(game.inventory().count(Resource.SEED_WHEAT)==11,"Seed should be consumed");
        ok(game.statistics().programsExecuted()==1&&Achievement.FIRST_PROGRAM.unlocked(game),"program statistics and first-program achievement");

        String flow="int ciclos=3; while(ciclos>0){ drone.move(EAST); ciclos=ciclos-1; }\nif(drone.getX()==3){ console.log(\"ok\"); } else { console.log(\"erro\"); }";
        ProgramResult flowResult=game.runProgram(flow,false);ok(flowResult.success(),"variables/while/if: "+flowResult.error());
        ok(flowResult.log().contains("ok"),"boolean expression should choose correct branch");

        String function="void deslocar(int passos){ for(int i=0;i<passos;i++){ drone.move(EAST); } }\ndeslocar(2);";
        ProgramResult functionResult=game.runProgram(function,false);ok(functionResult.success(),"functions/for/postfix: "+functionResult.error());
        ok(game.farm().getX()==5,"user method should move drone");
        ok(game.statistics().programsExecuted()>=3,"program execution counter continues to grow");

        ProgramResult semanticError=game.runProgram("int quantidade=estoque;",false);ok(!semanticError.success(),"unknown variable must fail validation");
        ProgramResult unsafe=game.runProgram("java.lang.Runtime.getRuntime().exec(\"x\");",false);ok(!unsafe.success(),"arbitrary JVM access must be rejected");
        ProgramResult budget=new com.nexorural.automation.DroneProgram(15,500).run("while(true){ drone.move(EAST); }",game.farm());ok(!budget.success()&&budget.error().toLowerCase().contains("limite"),"instruction budget");

        GameSession lessons=new GameSession();
        for(int i=0;i<6;i++){LearningMission m=lessons.currentMission();ok(m!=null,"lesson exists at step "+i);ProgramResult pr=lessons.runProgram(m.example,false);ok(pr.success(),"lesson example "+m+": "+pr.error());ok(lessons.currentMission()!=m,"lesson must advance: "+m);}
        ok(lessons.currentMission()==null,"all learning missions complete");

        GameSession research=new GameSession();research.runProgram();ok(research.unlock(Technology.CARROT_SEEDS),"carrot research");ok(research.farm().isCropUnlocked(com.nexorural.farm.CropType.CARROT),"carrot crop should unlock");
        research.runProgram(LearningMission.VARIABLES.example,false);research.runProgram(LearningMission.CONDITIONS.example,false);research.runProgram(LearningMission.LOOPS.example,false);
        ok(research.unlock(Technology.AUTOMATION_BAY),"automation research");ok(research.fleet().size()==2,"extra drone is created");

        GameSession mining=new GameSession();ProgramResult miningResult=mining.runProgram("while(mine.canMine()){ mine.dig(); }",false);ok(miningResult.success(),"mine API: "+miningResult.error());ok(mining.inventory().count(Resource.STONE)==1,"mine deposits resource into shared inventory");
        GameSession forest=new GameSession();forest.farm().moveToForUi(2,2);ProgramResult chop=forest.runProgram("if(drone.canChop()){drone.chop();}",false);ok(chop.success(),"tree API: "+chop.error());ok(forest.inventory().count(Resource.WOOD)==3,"tree provides wood");
        GameSession simulation=new GameSession();ProgramResult sim=simulation.simulate("drone.till(); drone.plant(WHEAT); drone.water();");ok(sim.success(),"simulation should execute");ok(simulation.farm().getGrowingCrops()==0,"simulation must not alter real farm");
        GameSession manual=new GameSession();manual.farm().moveToForUi(0,0);manual.farm().tileAt(0,0).restore(true,true,com.nexorural.farm.CropType.WHEAT,com.nexorural.farm.CropType.WHEAT.growthTicks);ok(manual.harvestActive(),"manual harvest uses active drone");ok(manual.statistics().cropsHarvested()==1,"manual harvest updates stats");ok(manual.sell(Resource.WHEAT),"manual sale succeeds");ok(manual.statistics().itemsSold()==1,"manual sale updates stats");

        GameSession fleetGame=new GameSession();fleetGame.runProgram();for(int i=0;i<3;i++){LearningMission m=fleetGame.currentMission();fleetGame.runProgram(m.example,false);}ok(fleetGame.unlock(Technology.AUTOMATION_BAY),"automation bay research");ok(fleetGame.fleet().size()==2&&fleetGame.farm().getDroneCount()==2,"second drone exists in fleet and world");fleetGame.selectNextDrone();fleetGame.setProgram("drone.move(SOUTH); drone.move(EAST);");ok(fleetGame.runProgram().success(),"second drone program");ok(fleetGame.farm().getX(1)==3&&fleetGame.farm().getY(1)==0&&fleetGame.farm().getX(2)==3&&fleetGame.farm().getY(2)==1,"drones retain independent coordinates");ok(!fleetGame.farm().move(1,com.nexorural.world.Direction.SOUTH),"collision prevention");

        GameSession saveSource=new GameSession();saveSource.runProgram();saveSource.advanceDay();saveSource.setProgram("drone.move(EAST);");var save=saveSource.toSave();GameSession restored=new GameSession();restored.restore(save);
        ok(restored.program().equals(saveSource.program()),"program save round-trip");ok(restored.farm().getGrowingCrops()==saveSource.farm().getGrowingCrops(),"farm save round-trip");ok(restored.inventory().coins()==saveSource.inventory().coins(),"inventory save round-trip");ok(restored.statistics().programsExecuted()==1&&restored.statistics().daysAdvanced()==1,"statistics save round-trip");
        System.out.println("CORE CHECKS PASSED: "+checks);
    }
}
