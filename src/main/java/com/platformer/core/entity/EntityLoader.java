package com.platformer.core.entity;

public class EntityLoader {

    private final EntityRegistry registry;

    public EntityLoader(EntityRegistry registry){
        this.registry=registry;
    }

    public void loadVanilla(){
        registry.register(new EntityType("vanilla:human",0.6,1.6,9,new MovementStats(7,25,44,88,16,56),new InteractionStats(0.1,5)));
        registry.register(new EntityType("vanilla:slime",0.8,0.8,0,new MovementStats(3,25,20,40,18,30),new InteractionStats(0.5,0)));
    }

}
