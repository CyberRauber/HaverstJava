package com.nexorural.save;

/** Plain versioned save DTO. Only game-owned data is serialized. */
public final class GameSave {
    public int version=6;
    public int coins=30;
    public int inventoryCapacity=60;
    public String[] itemNames=new String[0];
    public int[] itemCounts=new int[0];
    public int width=8,height=8;
    public int droneX,droneY;
    public String direction="NORTH";
    public long ticks;
    public boolean[][] harvestedNodes=new boolean[0][0];
    public boolean[][] tilled=new boolean[0][0];
    public boolean[][] watered=new boolean[0][0];
    public String[][] crops=new String[0][0];
    public int[][] growth=new int[0][0];
    public boolean[][] grassReady=new boolean[0][0];
    public int[][] grassRecovery=new int[0][0];
    public String[] unlockedCrops=new String[]{"WHEAT","CARROT"};
    public String[] unlockedTech=new String[0];
    public String[] unlockedFeatures=new String[]{"HARVEST"};
    public String[] completedMissions=new String[0];
    public int xp;
    public String program="// Comece automatizando o primeiro canteiro\ndrone.till();\ndrone.plant(WHEAT);\ndrone.water();";
    public String[] dronePrograms=new String[]{"drone.till();"};
    public int activeDroneId=1;
    public int[] droneXs=new int[]{0};
    public int[] droneYs=new int[]{0};
    public String[] droneDirections=new String[]{"NORTH"};
    public int mineDepth,mineX,mineY,drillPower=1;
    public boolean[][][] mineDepleted=new boolean[0][0][0];
    public long programsExecuted,instructionsExecuted,daysAdvanced,cropsHarvested,woodCollected,mineralsMined,itemsSold;
}
