package com.nexorural.farm;

public final class Tile {
    private volatile boolean tilled;
    private volatile boolean watered;
    private volatile CropType crop;
    private volatile int growth;
    private volatile boolean grassReady = true;
    private volatile int grassRecovery;

    public boolean isGrassReady() { return grassReady; }
    public int getGrassRecovery() { return grassRecovery; }
    public boolean harvestGrass() {
        if (tilled || crop != null || !grassReady) return false;
        grassReady=false; grassRecovery=0; return true;
    }
    public void restoreGrassState(boolean ready, int recovery) {
        if (recovery < 0 || recovery > 1 || (ready && recovery != 0)) throw new IllegalArgumentException("Estado da grama inválido");
        grassReady=ready; grassRecovery=recovery;
    }

    public boolean isTilled() { return tilled; }
    public boolean isWatered() { return watered; }
    public CropType getCrop() { return crop; }
    public int getGrowth() { return growth; }
    public int growthRequired() { return crop == null ? 0 : crop.growthTicks; }
    public boolean canHarvest() { return crop != null && growth >= crop.growthTicks; }
    public boolean till() { if (tilled) return false; tilled = true; return true; }
    public boolean plant(CropType type) { if (!tilled || crop != null || type == null) return false; crop = type; growth = 0; watered = false; return true; }
    public boolean water() { if (!tilled || crop == null || watered || canHarvest()) return false; watered = true; return true; }
    public CropType harvest() {
        if (!canHarvest()) return null;
        CropType result = crop; crop = null; growth = 0; watered = false; return result;
    }
    public void tick() {
        if (crop != null && watered && !canHarvest()) { growth++; watered = false; }
        else if (crop == null && !tilled && !grassReady) {
            grassRecovery++;
            if (grassRecovery >= 2) { grassReady=true; grassRecovery=0; }
        }
    }
    public void restore(boolean soil, boolean wet, CropType cropType, int growthStage) {
        if (growthStage < 0 || (cropType == null && growthStage != 0) || (cropType != null && growthStage > cropType.growthTicks))
            throw new IllegalArgumentException("Estado de terreno inválido");
        if (cropType != null && !soil) throw new IllegalArgumentException("Plantação sem solo preparado");
        this.tilled = soil; this.watered = wet; this.crop = cropType; this.growth = growthStage;
    }
}
