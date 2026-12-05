package com.nexorural.gameplay;

import com.nexorural.inventory.Inventory;
import com.nexorural.inventory.Resource;

/** Offline resource exchange. Prices are game data; no remote economy service is used. */
public final class Shop {
    private final Inventory inventory;
    public Shop(Inventory inventory){if(inventory==null)throw new IllegalArgumentException("Inventário obrigatório");this.inventory=inventory;}
    public int getCost(Resource item){return price(item);}
    public int getSaleValue(Resource item){return Math.max(1,price(item));}
    public boolean buy(Resource item,int amount){
        if(item==null||amount<1||amount>99||!item.name().startsWith("SEED_"))return false;
        int total=Math.multiplyExact(price(item),amount);if(inventory.coins()<total)return false;
        if(!inventory.add(item,amount))return false;
        if(!inventory.spend(total)){inventory.remove(item,amount);return false;}
        return true;
    }
    public boolean trade(Resource item){
        if(item==null||item.name().startsWith("SEED_"))return false;
        if(!inventory.remove(item,1))return false;
        inventory.earn(getSaleValue(item));return true;
    }
    private int price(Resource item){
        if(item==null)return 0;
        return switch(item.name()){
            case "SEED_WHEAT" -> 2;
            case "SEED_CARROT" -> 4;
            case "SEED_PUMPKIN","SEED_SUNFLOWER" -> 7;
            case "SEED_CACTUS","SEED_MUSHROOM" -> 9;
            case "WHEAT" -> 7;
            case "CARROT" -> 10;
            case "PUMPKIN" -> 18;
            case "SUNFLOWER" -> 15;
            case "CACTUS","MUSHROOM" -> 22;
            case "WOOD" -> 6;
            case "STONE" -> 3;
            case "COPPER" -> 9;
            case "IRON" -> 15;
            case "CRYSTAL" -> 28;
            default -> 1;
        };
    }
}
