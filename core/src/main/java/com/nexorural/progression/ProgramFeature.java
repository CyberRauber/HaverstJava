package com.nexorural.progression;
import com.nexorural.inventory.Resource;
import java.util.Set;
public enum ProgramFeature {
 HARVEST("Colheita",null,0),
 MOVEMENT("Movimento do drone",null,0,"HARVEST"),
 VARIABLES("Variáveis",Resource.HAY,2,"HARVEST"),
 OPERATORS("Operadores",Resource.HAY,2,"VARIABLES"),
 LOOPS("Laços de repetição",Resource.HAY,4,"VARIABLES","OPERATORS"),
 CONDITIONS("Decisões (if/else)",Resource.HAY,4,"OPERATORS"),
 SENSORS("Sensores e leitura do campo",Resource.HAY,4,"MOVEMENT"),
 TILLING("Preparação do solo",Resource.HAY,4,"MOVEMENT"),
 PLANTING("Plantio",Resource.HAY,4,"TILLING"),
 WATERING("Irrigação",Resource.HAY,4,"PLANTING"),
 FUNCTIONS("Funções próprias",Resource.WOOD,3,"VARIABLES","LOOPS"),
 MINING("Comandos de mineração",Resource.WOOD,6,"SENSORS");
 public final String title; public final Resource resource; public final int cost;
 private final String[] prerequisites;
 ProgramFeature(String title,Resource resource,int cost,String... prerequisites){this.title=title;this.resource=resource;this.cost=cost;this.prerequisites=prerequisites==null?new String[0]:prerequisites;}
 public boolean isAvailable(Set<ProgramFeature> unlocked){for(String prerequisite:prerequisites){boolean found=false;for(ProgramFeature f:unlocked)if(f.name().equals(prerequisite)){found=true;break;}if(!found)return false;}return true;}
 public String costLabel(){return cost==0?"Inicial":cost+" "+resource.name();}
}
