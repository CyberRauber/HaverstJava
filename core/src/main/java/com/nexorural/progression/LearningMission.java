package com.nexorural.progression;

public enum LearningMission {
    COMMANDS("01 · Primeiro voo", "Execute comandos em sequência", "Métodos e sequência", "drone.till();\ndrone.plant(WHEAT);\ndrone.water();", 30),
    VARIABLES("02 · Estoque inteligente", "Use uma variável para guardar uma quantidade", "Variáveis e tipos", "int ciclos = 3;\nwhile (ciclos > 0) {\n    drone.water();\n    ciclos = ciclos - 1;\n}", 45),
    CONDITIONS("03 · Colheita cuidadosa", "Use uma decisão antes de colher", "if, else e boolean", "if (drone.canHarvest()) {\n    drone.harvest();\n} else {\n    console.log(\"Ainda está crescendo\");\n}", 60),
    LOOPS("04 · Trabalho repetitivo", "Repita movimentos com um laço", "while e for", "for (int i = 0; i < 3; i = i + 1) {\n    drone.move(EAST);\n}", 75),
    METHODS("05 · Rotina reutilizável", "Crie seu próprio método", "Métodos e parâmetros", "void prepararLinha(int vezes) {\n    for (int i = 0; i < vezes; i = i + 1) {\n        drone.till();\n        drone.move(EAST);\n    }\n}\nprepararLinha(3);", 100),
    MINING("06 · Abaixo da superfície", "Use comandos para explorar a mina", "API, condições e recursos", "while (mine.canMine()) {\n    mine.dig();\n    drone.move(EAST);\n}", 130);

    public final String title,objective,topic,example;
    public final int reward;
    LearningMission(String title,String objective,String topic,String example,int reward){this.title=title;this.objective=objective;this.topic=topic;this.example=example;this.reward=reward;}
}
