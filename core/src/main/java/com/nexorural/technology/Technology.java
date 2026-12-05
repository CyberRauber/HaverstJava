package com.nexorural.technology;

public enum Technology {
    BETTER_IRRIGATION("Irrigação eficiente", "Aumenta a eficiência dos ciclos de água.", 40, 1),
    CARROT_SEEDS("Cultivo de cenouras", "Libera o plantio de cenouras.", 55, 1),
    MINING_DRILL("Broca de mineração", "Libera a mineração de cobre.", 90, 2),
    AUTOMATION_BAY("Oficina de automação", "Permite construir drones adicionais.", 140, 3),
    ADVANCED_CROPS("Agricultura avançada", "Libera abóboras e girassóis.", 180, 4),
    CACTUS_GRAFTING("Cultivo xerófilo", "Libera o cultivo de cactos.", 120, 3),
    MUSHROOM_LAB("Laboratório de fungos", "Libera o cultivo de cogumelos.", 140, 3),
    DEEP_MINING("Mineração profunda", "Permite acessar camadas mais profundas.", 250, 5);
    public final String title,description;
    public final int cost,requiredLevel;
    Technology(String title,String description,int cost,int requiredLevel){this.title=title;this.description=description;this.cost=cost;this.requiredLevel=requiredLevel;}
}
