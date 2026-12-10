package com.platformer.core.connection;

import com.platformer.core.entity.EntityState;
import com.platformer.core.world.Block;

import java.util.List;

public record Snapshot(long tick, int selfID, List<EntityState> entities, Block[] inventory, int selected) {
    public Snapshot{
        entities=List.copyOf(entities);
    }
    public EntityState self(){
        for(EntityState stat:entities) {
            if(stat.id()==selfID) {
                return stat;
            }
        }
        return null;
    }
}
