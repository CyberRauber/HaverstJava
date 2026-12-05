package com.nexorural;
import com.nexorural.farm.CropType;import com.nexorural.inventory.Inventory;import com.nexorural.inventory.Resource;import com.nexorural.world.Direction;import com.nexorural.world.FarmWorld;import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class FarmWorldTest {
 @Test void movementCannotLeaveMap(){FarmWorld w=new FarmWorld(2,2,new Inventory());assertFalse(w.move(Direction.NORTH));assertEquals(0,w.getY());assertTrue(w.move(Direction.EAST));assertEquals(1,w.getX());}
 @Test void cropNeedsPreparedSoilSeedsAndWater(){Inventory i=new Inventory();FarmWorld w=new FarmWorld(2,2,i);assertFalse(w.plant(CropType.WHEAT));assertTrue(w.till());assertTrue(w.plant(CropType.WHEAT));assertTrue(w.water());w.advanceTick();assertEquals(1,w.tileAt(0,0).getGrowth());assertFalse(w.canHarvest());w.water();w.advanceTick();w.water();w.advanceTick();assertTrue(w.canHarvest());assertTrue(w.harvest());assertEquals(1,i.count(CropType.WHEAT.harvest));}
 @Test void grassProducesHayAndRegrowsAfterTwoDays(){
  Inventory i=new Inventory();FarmWorld w=new FarmWorld(2,2,i);
  assertTrue(w.harvest());assertEquals(1,i.count(Resource.HAY));assertFalse(w.harvest());
  w.advanceTick();assertFalse(w.harvest());w.advanceTick();assertTrue(w.harvest());assertEquals(2,i.count(Resource.HAY));
 }
 @Test void cropsStayLockedUntilResearch(){Inventory i=new Inventory();FarmWorld w=new FarmWorld(2,2,i);w.till();assertTrue(i.add(Resource.SEED_PUMPKIN,1));assertFalse(w.plant(CropType.PUMPKIN));assertEquals(1,i.count(Resource.SEED_PUMPKIN));w.unlockCrop(CropType.PUMPKIN);assertTrue(w.plant(CropType.PUMPKIN));assertEquals(0,i.count(Resource.SEED_PUMPKIN));}
}

class MultiDroneFarmTest {
 @org.junit.jupiter.api.Test void dronesHaveSeparatePositionsAndCannotCollide(){
  FarmWorld w=new FarmWorld(4,4,new Inventory());int second=w.spawnDrone();assertEquals(2,second);
  assertFalse(w.move(1,Direction.EAST),"a drone must not enter a tile occupied by another drone");
  assertTrue(w.move(2,Direction.EAST));assertEquals(0,w.getX(1));assertEquals(2,w.getX(2));
 }
}
