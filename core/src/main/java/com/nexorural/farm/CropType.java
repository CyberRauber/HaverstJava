package com.nexorural.farm;

import com.nexorural.inventory.Resource;

/** Crops have distinct growth times, sale values and seed requirements. */
public enum CropType {
    WHEAT(2, 3, Resource.SEED_WHEAT, Resource.WHEAT, 1),
    CARROT(3, 5, Resource.SEED_CARROT, Resource.CARROT, 2),
    PUMPKIN(4, 8, Resource.SEED_PUMPKIN, Resource.PUMPKIN, 3),
    SUNFLOWER(3, 7, Resource.SEED_SUNFLOWER, Resource.SUNFLOWER, 2),
    CACTUS(5, 10, Resource.SEED_CACTUS, Resource.CACTUS, 4),
    MUSHROOM(2, 6, Resource.SEED_MUSHROOM, Resource.MUSHROOM, 2);

    public final int growthTicks;
    public final int sellPrice;
    public final Resource seed;
    public final Resource harvest;
    public final int unlockLevel;

    CropType(int growthTicks, int sellPrice, Resource seed, Resource harvest, int unlockLevel) {
        this.growthTicks = growthTicks;
        this.sellPrice = sellPrice;
        this.seed = seed;
        this.harvest = harvest;
        this.unlockLevel = unlockLevel;
    }
}
