package com.nexorural;

import com.nexorural.gameplay.Shop;
import com.nexorural.inventory.Inventory;
import com.nexorural.inventory.Resource;
import com.nexorural.mining.MineWorld;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MiningShopTest {
    @Test void mineCollectsResourcesIntoSharedInventory(){Inventory inventory=new Inventory();MineWorld mine=new MineWorld(8,8,5,inventory);assertTrue(mine.canMine());assertTrue(mine.dig());assertEquals(1,inventory.count(Resource.STONE));assertFalse(mine.canMine());}
    @Test void shopUsesCoinsAndInventorySafely(){Inventory inventory=new Inventory();Shop shop=new Shop(inventory);assertTrue(shop.buy(Resource.SEED_WHEAT,2));assertEquals(14,inventory.count(Resource.SEED_WHEAT));assertTrue(inventory.remove(Resource.WHEAT,0));assertFalse(shop.trade(Resource.WHEAT));assertTrue(inventory.spend(0));}
}
