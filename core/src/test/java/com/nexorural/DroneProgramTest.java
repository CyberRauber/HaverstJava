package com.nexorural;

import com.nexorural.automation.DroneProgram;
import com.nexorural.automation.ProgramResult;
import com.nexorural.farm.CropType;
import com.nexorural.inventory.Inventory;
import com.nexorural.world.FarmWorld;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DroneProgramTest {
    @Test void executesJavaMainWrapperAndSafeDroneCommands() {
        Inventory inventory=new Inventory(); FarmWorld world=new FarmWorld(4,3,inventory);
        String code="public class Main { public static void main(String[] args) { drone.till(); drone.plant(WHEAT); drone.water(); } }";
        ProgramResult result=new DroneProgram().run(code,world);
        assertTrue(result.success(),result.error()); assertTrue(world.tileAt(0,0).isWatered());
        assertEquals(1,world.getGrowingCrops());
    }
    @Test void supportsVariablesConditionsLoopsAndMethods() {
        FarmWorld world=new FarmWorld(8,3,new Inventory());
        String code="void caminhar(int passos) { for (int i=0; i<passos; i++) { drone.move(EAST); } }\nint n=3;\nif (n == 3 && true) { caminhar(n); } else { drone.move(WEST); }";
        ProgramResult result=new DroneProgram().run(code,world);
        assertTrue(result.success(),result.error()); assertEquals(3,world.getX());
    }
    @Test void rejectsArbitraryRuntimeAndUnknownApi() {
        ProgramResult result=new DroneProgram().run("java.lang.Runtime.getRuntime().exec(\"calc\");",new FarmWorld(2,2,new Inventory()));
        assertFalse(result.success()); assertNotNull(result.error());
    }
    @Test void enforcesInstructionBudget() {
        ProgramResult result=new DroneProgram(12,500).run("while (true) { drone.move(EAST); }",new FarmWorld(2,2,new Inventory()));
        assertFalse(result.success()); assertTrue(result.error().toLowerCase().contains("limite"));
    }
    @Test void reportsSyntaxLocation() {
        ProgramResult result=new DroneProgram().run("int valor = ;",new FarmWorld(2,2,new Inventory()));
        assertFalse(result.success()); assertEquals(1,result.line()); assertTrue(result.column()>0);
    }
    @Test void supportsPlantTypesAndHarvest() {
        Inventory inv=new Inventory();FarmWorld world=new FarmWorld(2,2,inv);world.till();world.plant(CropType.WHEAT);
        for(int i=0;i<3;i++){world.water();world.advanceTick();}
        assertTrue(world.canHarvest());assertTrue(world.harvest());assertEquals(1,inv.count(CropType.WHEAT.harvest));
    }
    @Test void harvestsTreesAndShrubsIntoTheSharedInventory() {
        Inventory inventory=new Inventory();FarmWorld world=new FarmWorld(8,8,inventory);
        world.moveToForUi(2,2);ProgramResult tree=new DroneProgram().run("if (drone.canChop()) { drone.chop(); }",world);
        assertTrue(tree.success(),tree.error());assertEquals(3,inventory.count(com.nexorural.inventory.Resource.WOOD));assertEquals("NONE",world.nodeAtDrone(1)==null?"NONE":world.nodeAtDrone(1).name());
        world.moveToForUi(5,1);ProgramResult shrub=new DroneProgram().run("if (drone.canGather()) { drone.gather(); }",world);
        assertTrue(shrub.success(),shrub.error());assertEquals(4,inventory.count(com.nexorural.inventory.Resource.WOOD));
    }

}
