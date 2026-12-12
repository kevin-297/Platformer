package com.platformer.core.entity;

import java.util.HashMap;

public class EntityRegistry {

    private final HashMap<String,EntityType> registry=new HashMap<>();

    public EntityRegistry(){
        register(new EntityType("vanilla:human",0.6,1.6,9,new MovementStats(7,25,44,88,16,56),new InteractionStats(0.1,5)));
        register(new EntityType("vanilla:slime",0.8,0.8,0,new MovementStats(3,25,20,40,18,30),new InteractionStats(0.5,0)));
    }

    public void register(EntityType type){
        if(registry.putIfAbsent(type.id(),type)!=null)
            throw new IllegalStateException("Duplicate entity type: "+type.id()+" is already registered");
    }
    public EntityType get(String id){
        EntityType type=registry.get(id);
        if(type==null)
            throw new IllegalArgumentException("Invalid id: "+id+" is not registered");
        return type;
    }

}
