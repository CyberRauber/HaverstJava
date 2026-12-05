package com.nexorural.progression;

import java.util.EnumSet;
import java.util.Set;

public final class Progression {
    private final Set<LearningMission> completed=EnumSet.noneOf(LearningMission.class);
    private int xp;
    public int level(){return 1+xp/100;}
    public int xp(){return xp;}
    public boolean isCompleted(LearningMission m){return completed.contains(m);}
    public LearningMission currentMission(){for(LearningMission m:LearningMission.values())if(!completed.contains(m))return m;return null;}
    public boolean complete(LearningMission m){if(m==null||completed.contains(m)||currentMission()!=m)return false;completed.add(m);xp+=m.reward;return true;}
    public Set<LearningMission> completed(){return Set.copyOf(completed);}
    public void restore(Set<LearningMission> missions,int restoredXp){if(restoredXp<0)throw new IllegalArgumentException("XP inválido");completed.clear();if(missions!=null)completed.addAll(missions);xp=restoredXp;}
}
