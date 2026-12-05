package com.nexorural;

import com.nexorural.gameplay.GameSession;
import com.nexorural.inventory.Resource;
import com.nexorural.progression.LearningMission;
import com.nexorural.technology.Technology;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameSessionTest {
    @Test void firstJavaMissionRewardsAndProgresses(){GameSession game=new GameSession();assertEquals(LearningMission.COMMANDS,game.currentMission());assertTrue(game.runProgram().success());assertEquals(LearningMission.VARIABLES,game.currentMission());assertTrue(game.inventory().coins()>30);}
    @Test void allLessonsCanBeCompletedWithTheirExamples(){GameSession game=new GameSession();for(int i=0;i<6;i++){LearningMission mission=game.currentMission();assertNotNull(mission);assertTrue(game.runProgram(mission.example,false).success());assertNotEquals(mission,game.currentMission());}assertNull(game.currentMission());}
    @Test void simulationDoesNotChangeRealFarm(){GameSession game=new GameSession();int before=game.inventory().count(Resource.WHEAT);game.simulate("drone.till(); drone.plant(WHEAT); drone.water();");assertEquals(before,game.inventory().count(Resource.WHEAT));assertEquals(0,game.farm().getGrowingCrops());}
    @Test void technologyUnlocksSeedsAndAdditionalDrones(){GameSession game=new GameSession();game.runProgram();assertTrue(game.unlock(Technology.CARROT_SEEDS));assertTrue(game.farm().isCropUnlocked(com.nexorural.farm.CropType.CARROT));for(int i=0;i<3;i++){var m=game.currentMission();assertNotNull(m);game.runProgram(m.example,false);}assertTrue(game.unlock(Technology.AUTOMATION_BAY));assertTrue(game.fleet().size()>=2);}
    @Test void saveRestoresFarmInventoryAndProgram(){GameSession original=new GameSession();original.runProgram();original.setProgram("drone.move(EAST);");var save=original.toSave();GameSession restored=new GameSession();restored.restore(save);assertEquals(original.program(),restored.program());assertEquals(original.inventory().coins(),restored.inventory().coins());assertEquals(original.farm().getGrowingCrops(),restored.farm().getGrowingCrops());assertEquals(original.farm().getX(),restored.farm().getX());}
    @Test void dronesHaveIndividualProgramsAndSaveTheirActiveSelection(){
        GameSession game=new GameSession();game.runProgram();
        for(int i=0;i<3;i++){LearningMission m=game.currentMission();game.runProgram(m.example,false);}
        assertTrue(game.unlock(Technology.AUTOMATION_BAY));assertEquals(2,game.fleet().size());
        int active=game.selectNextDrone();assertEquals(2,active);game.setProgram("drone.move(WEST);");
        assertTrue(game.runProgram().success());assertEquals(3,game.farm().getX(1));assertEquals(1,game.farm().getX(2));
        GameSession restored=new GameSession();restored.restore(game.toSave());assertEquals(2,restored.activeDroneId());assertEquals(2,restored.fleet().size());assertEquals("drone.move(WEST);",restored.program());assertEquals(1,restored.farm().getX(2));assertEquals(3,restored.farm().getX(1));
    }

}
