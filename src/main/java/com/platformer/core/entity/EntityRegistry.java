package com.platformer.core.entity;

import java.util.HashMap;

public class EntityRegistry {

    private final HashMap<String,EntityType> registry=new HashMap<>();

    public EntityRegistry(){}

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
