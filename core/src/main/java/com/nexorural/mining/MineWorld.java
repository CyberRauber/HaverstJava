package com.nexorural.mining;

import com.nexorural.inventory.Inventory;
import com.nexorural.world.Direction;

/** Deterministic offline mine: each layer has a small set of discoverable deposits. */
public final class MineWorld {
    private final int width,height;
    private final OreType[][][] layers;
    private final boolean[][][] depleted;
    private final Inventory inventory;
    private int x,y,depth;
    private int drillPower=1;
    private int unlockedDepth=1;
    public MineWorld(int width,int height,int maxDepth,Inventory inventory){
        if(width<2||height<2||maxDepth<1||maxDepth>10||inventory==null)throw new IllegalArgumentException("Mina inválida");
        this.width=width;this.height=height;this.inventory=inventory;layers=new OreType[maxDepth][height][width];depleted=new boolean[maxDepth][height][width];
        for(int d=0;d<maxDepth;d++)for(int row=0;row<height;row++)for(int col=0;col<width;col++){
            int v=Math.floorMod(col*7+row*11+d*13,19);
            if(v==0||v==4)layers[d][row][col]=OreType.STONE;
            else if(v==8)layers[d][row][col]=d==0?OreType.STONE:OreType.COPPER;
            else if(v==12&&d>=1)layers[d][row][col]=OreType.IRON;
            else if(v==17&&d>=3)layers[d][row][col]=OreType.CRYSTAL;
        }
        layers[0][0][0]=OreType.STONE;
    }
    public boolean move(Direction direction){int nx=x+direction.dx,ny=y+direction.dy;if(nx<0||ny<0||nx>=width||ny>=height)return false;x=nx;y=ny;return true;}
    public void moveToForUi(int px,int py){if(px<0||py<0||px>=width||py>=height)throw new IndexOutOfBoundsException();x=px;y=py;}
    public boolean canMine(){OreType ore=layers[depth][y][x];return ore!=null&&!depleted[depth][y][x]&&ore.hardness<=drillPower;}
    public OreType currentOre(){return depleted[depth][y][x]?null:layers[depth][y][x];}
    public boolean dig(){if(!canMine())return false;OreType ore=layers[depth][y][x];if(!inventory.add(ore.resource,1))return false;depleted[depth][y][x]=true;return true;}
    public boolean descend(){if(depth+1>=layers.length||depth+1>=unlockedDepth)return false;depth++;x=0;y=0;return true;}
    public void unlockDepth(int layers){if(layers<1||layers>this.layers.length)throw new IllegalArgumentException("Camada inválida");unlockedDepth=Math.max(unlockedDepth,layers);}
    public int unlockedDepth(){return unlockedDepth;}
    public int depth(){return depth;}public int x(){return x;}public int y(){return y;}public int width(){return width;}public int height(){return height;}public int maxDepth(){return layers.length;}
    public void setDrillPower(int power){if(power<1||power>5)throw new IllegalArgumentException("Potência inválida");drillPower=power;}
    public int drillPower(){return drillPower;}
    public boolean[][][] depletedCopy(){boolean[][][] copy=new boolean[depleted.length][height][width];for(int d=0;d<depleted.length;d++)for(int r=0;r<height;r++)System.arraycopy(depleted[d][r],0,copy[d][r],0,width);return copy;}
    public void restoreState(int savedDepth,int savedX,int savedY,int power,boolean[][][] saved){
        if(savedDepth<0||savedDepth>=layers.length||savedDepth>=unlockedDepth||savedX<0||savedY<0||savedX>=width||savedY>=height)throw new IllegalArgumentException("Estado da mina inválido ou tecnologia não desbloqueada");
        setDrillPower(power);depth=savedDepth;x=savedX;y=savedY;
        if(saved!=null){if(saved.length!=depleted.length)throw new IllegalArgumentException("Save da mina incompatível");for(int d=0;d<depleted.length;d++){if(saved[d].length!=height)throw new IllegalArgumentException("Save da mina incompatível");for(int r=0;r<height;r++){if(saved[d][r].length!=width)throw new IllegalArgumentException("Save da mina incompatível");System.arraycopy(saved[d][r],0,depleted[d][r],0,width);}}}
    }
    public MineWorld copy(Inventory targetInventory){MineWorld copy=new MineWorld(width,height,layers.length,targetInventory);copy.unlockDepth(unlockedDepth);copy.restoreState(depth,x,y,drillPower,depletedCopy());return copy;}
    public OreType oreAt(int px,int py){if(px<0||py<0||px>=width||py>=height)throw new IndexOutOfBoundsException();return depleted[depth][py][px]?null:layers[depth][py][px];}
}
