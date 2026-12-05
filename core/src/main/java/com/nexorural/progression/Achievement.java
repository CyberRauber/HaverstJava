package com.nexorural.progression;

import com.nexorural.gameplay.GameSession;

/** Milestones are derived from real, saved player actions. */
public enum Achievement {
    FIRST_PROGRAM("Primeiro programa","Execute seu primeiro programa."),
    FIRST_CROP("Primeira colheita","Colha sua primeira planta."),
    WOODCUTTER("Lenhador","Colete 10 unidades de madeira."),
    MINER("Mineiro iniciante","Colete 10 minérios."),
    RESEARCHER("Pesquisador","Desbloqueie sua primeira tecnologia."),
    TEAMWORK("Trabalho em equipe","Construa um segundo drone."),
    FIELD_MASTER("Mestre do campo","Colha 50 plantas.");
    public final String title,description;
    Achievement(String title,String description){this.title=title;this.description=description;}
    public boolean unlocked(GameSession game){GameStatistics s=game.statistics();return switch(this){
        case FIRST_PROGRAM -> s.programsExecuted()>=1;
        case FIRST_CROP -> s.cropsHarvested()>=1;
        case WOODCUTTER -> s.woodCollected()>=10;
        case MINER -> s.mineralsMined()>=10;
        case RESEARCHER -> game.techTree().unlocked().size()>=1;
        case TEAMWORK -> game.fleet().size()>=2;
        case FIELD_MASTER -> s.cropsHarvested()>=50;
    };}
}
