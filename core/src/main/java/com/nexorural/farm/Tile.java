package com.nexorural.farm;

public final class Tile {
    private boolean tilled;
    private boolean watered;
    private CropType crop;
    private int growth;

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
    public void tick() { if (crop != null && watered && !canHarvest()) { growth++; watered = false; } }
    public void restore(boolean soil, boolean wet, CropType cropType, int growthStage) {
        if (growthStage < 0 || (cropType == null && growthStage != 0) || (cropType != null && growthStage > cropType.growthTicks))
            throw new IllegalArgumentException("Estado de terreno inválido");
        if (cropType != null && !soil) throw new IllegalArgumentException("Plantação sem solo preparado");
        this.tilled = soil; this.watered = wet; this.crop = cropType; this.growth = growthStage;
    }
}
