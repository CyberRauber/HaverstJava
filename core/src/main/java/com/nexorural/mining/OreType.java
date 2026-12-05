package com.nexorural.mining;
import com.nexorural.inventory.Resource;
public enum OreType {
    STONE(Resource.STONE,1), COPPER(Resource.COPPER,2), IRON(Resource.IRON,3), CRYSTAL(Resource.CRYSTAL,5);
    public final Resource resource; public final int hardness;
    OreType(Resource resource,int hardness){this.resource=resource;this.hardness=hardness;}
}
