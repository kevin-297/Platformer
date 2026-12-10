package com.platformer.core.connection;

import com.platformer.core.entity.EntityStats;
import com.platformer.core.world.Block;

import java.util.List;

public record Snapshot(long tick, int selfID, List<EntityStats> entities, Block[] inventory, int selected) {
    public EntityStats self(){
        EntityStats self=null;
        for(EntityStats stat:entities) {
            if(stat.id()==selfID)
                self=stat;
        }
        return self;
    }
}
