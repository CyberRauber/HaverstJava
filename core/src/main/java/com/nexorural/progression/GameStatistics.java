package com.nexorural.progression;

/** Persistent counters used by the statistics page and achievements. */
public final class GameStatistics {
    private long programsExecuted;
    private long instructionsExecuted;
    private long daysAdvanced;
    private long cropsHarvested;
    private long woodCollected;
    private long mineralsMined;
    private long itemsSold;

    public void recordProgram(long instructions){programsExecuted++;instructionsExecuted+=Math.max(0,instructions);}
    public void recordDay(){daysAdvanced++;}
    public void recordCrops(long amount){cropsHarvested+=Math.max(0,amount);}
    public void recordWood(long amount){woodCollected+=Math.max(0,amount);}
    public void recordMinerals(long amount){mineralsMined+=Math.max(0,amount);}
    public void recordSale(){itemsSold++;}
    public long programsExecuted(){return programsExecuted;}
    public long instructionsExecuted(){return instructionsExecuted;}
    public long daysAdvanced(){return daysAdvanced;}
    public long cropsHarvested(){return cropsHarvested;}
    public long woodCollected(){return woodCollected;}
    public long mineralsMined(){return mineralsMined;}
    public long itemsSold(){return itemsSold;}
    public void restore(long programs,long instructions,long days,long crops,long wood,long minerals,long sales){
        if(programs<0||instructions<0||days<0||crops<0||wood<0||minerals<0||sales<0)throw new IllegalArgumentException("Estatísticas inválidas");
        programsExecuted=programs;instructionsExecuted=instructions;daysAdvanced=days;cropsHarvested=crops;woodCollected=wood;mineralsMined=minerals;itemsSold=sales;
    }
}
