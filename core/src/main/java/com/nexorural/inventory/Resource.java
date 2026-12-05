package com.nexorural.inventory;

/** Items understood by farming, mining, commerce and the in-game Java API. */
public enum Resource {
    HAY, WHEAT, CARROT, PUMPKIN, SUNFLOWER, CACTUS, MUSHROOM,
    SEED_WHEAT, SEED_CARROT, SEED_PUMPKIN, SEED_SUNFLOWER, SEED_CACTUS, SEED_MUSHROOM,
    WOOD, STONE, COPPER, IRON, CRYSTAL;

    public boolean isCrop() {
        return this == WHEAT || this == CARROT || this == PUMPKIN || this == SUNFLOWER || this == CACTUS || this == MUSHROOM;
    }
}
