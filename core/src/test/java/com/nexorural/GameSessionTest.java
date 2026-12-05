package com.nexorural;

import com.nexorural.gameplay.GameSession;
import com.nexorural.inventory.Resource;
import com.nexorural.progression.LearningMission;
import com.nexorural.progression.ProgramFeature;
import com.nexorural.technology.Technology;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameSessionTest {
    private static void unlockAllFeatures(GameSession game){
        for(ProgramFeature feature:ProgramFeature.values()){
            if(feature==ProgramFeature.HARVEST||feature==ProgramFeature.MOVEMENT)continue;
            assertTrue(game.inventory().add(feature.resource,feature.cost));
            assertTrue(game.unlockFeature(feature),"Could not unlock "+feature);
        }
    }
    @Test void initialProgramCollectsHayAndResourceUnlocksGateTheLanguage(){
        GameSession game=new GameSession();
        String starter=game.program();
        var blocked=game.runProgram("int value = 1;",false);
        assertFalse(blocked.success());assertTrue(blocked.error().contains("bloqueado"));
        game.setProgram(starter);
        assertTrue(game.isFeatureUnlocked(ProgramFeature.HARVEST));
        assertTrue(game.isFeatureUnlocked(ProgramFeature.MOVEMENT));
        assertFalse(game.isFeatureUnlocked(ProgramFeature.LOOPS));
        var result=game.runProgram();
        assertTrue(result.success(),result.error());
        assertEquals(8,game.inventory().count(Resource.HAY));
        assertTrue(game.unlockFeature(ProgramFeature.VARIABLES));
        assertTrue(game.unlockFeature(ProgramFeature.OPERATORS));
        assertTrue(game.unlockFeature(ProgramFeature.LOOPS));
        assertTrue(game.runProgram("for (int i=0; i<2; i=i+1) { drone.move(WEST); }",false).success());
        var save=game.toSave();GameSession restored=new GameSession();restored.restore(save);
        assertTrue(restored.isFeatureUnlocked(ProgramFeature.LOOPS));
        assertEquals(game.inventory().count(Resource.HAY),restored.inventory().count(Resource.HAY));
    }
    @Test void firstJavaMissionRewardsAndProgresses(){GameSession game=new GameSession();assertEquals(LearningMission.COMMANDS,game.currentMission());assertTrue(game.runProgram().success());assertEquals(8,game.inventory().count(Resource.HAY));assertEquals(LearningMission.VARIABLES,game.currentMission());assertTrue(game.inventory().coins()>30);}
    @Test void allLessonsCanBeCompletedWithTheirExamples(){GameSession game=new GameSession();unlockAllFeatures(game);for(int i=0;i<6;i++){LearningMission mission=game.currentMission();assertNotNull(mission);assertTrue(game.runProgram(mission.example,false).success());assertNotEquals(mission,game.currentMission());}assertNull(game.currentMission());}
    @Test void simulationDoesNotChangeRealFarm(){GameSession game=new GameSession();assertTrue(game.runProgram().success());unlockAllFeatures(game);int before=game.inventory().count(Resource.WHEAT);var result=game.simulate("drone.till(); drone.plant(WHEAT); drone.water();");assertTrue(result.success(),result.error());assertEquals(before,game.inventory().count(Resource.WHEAT));assertEquals(0,game.farm().getGrowingCrops());}
    @Test void technologyUnlocksSeedsAndAdditionalDrones(){GameSession game=new GameSession();game.runProgram();unlockAllFeatures(game);assertTrue(game.unlock(Technology.CARROT_SEEDS));assertTrue(game.farm().isCropUnlocked(com.nexorural.farm.CropType.CARROT));for(int i=0;i<3;i++){var m=game.currentMission();assertNotNull(m);game.runProgram(m.example,false);}assertTrue(game.unlock(Technology.AUTOMATION_BAY));assertTrue(game.fleet().size()>=2);}
    @Test void saveRestoresFarmInventoryAndProgram(){GameSession original=new GameSession();original.runProgram();original.setProgram("drone.move(EAST);");var save=original.toSave();GameSession restored=new GameSession();restored.restore(save);assertEquals(original.program(),restored.program());assertEquals(original.inventory().coins(),restored.inventory().coins());assertEquals(original.farm().getGrowingCrops(),restored.farm().getGrowingCrops());assertEquals(original.farm().getX(),restored.farm().getX());}
    @Test void dronesHaveIndividualProgramsAndSaveTheirActiveSelection(){
        GameSession game=new GameSession();game.runProgram();unlockAllFeatures(game);
        for(int i=0;i<3;i++){LearningMission m=game.currentMission();game.runProgram(m.example,false);}
        assertTrue(game.unlock(Technology.AUTOMATION_BAY));assertEquals(2,game.fleet().size());
        int active=game.selectNextDrone();assertEquals(2,active);game.setProgram("drone.move(WEST);");
        assertTrue(game.runProgram().success());assertEquals(7,game.farm().getX(1));assertEquals(5,game.farm().getX(2));
        GameSession restored=new GameSession();restored.restore(game.toSave());assertEquals(2,restored.activeDroneId());assertEquals(2,restored.fleet().size());assertEquals("drone.move(WEST);",restored.program());assertEquals(5,restored.farm().getX(2));assertEquals(7,restored.farm().getX(1));
    }

}
