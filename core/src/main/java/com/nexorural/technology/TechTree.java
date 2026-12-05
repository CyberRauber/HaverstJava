package com.nexorural.technology;

import com.nexorural.inventory.Inventory;
import java.util.EnumSet;
import java.util.Set;

public final class TechTree {
    private final Set<Technology> unlocked=EnumSet.noneOf(Technology.class);
    public boolean isUnlocked(Technology technology){return unlocked.contains(technology);}
    public boolean unlock(Technology technology,Inventory inventory,int level){
        if(technology==null || inventory==null || level<technology.requiredLevel || unlocked.contains(technology) || !inventory.spend(technology.cost)) return false;
        unlocked.add(technology);return true;
    }
    public Set<Technology> snapshot(){return Set.copyOf(unlocked);}
    public Set<Technology> unlocked(){return snapshot();}
    public void restore(Set<Technology> data){unlocked.clear();if(data!=null)unlocked.addAll(data);}
}
