package com.platformer.core.entity;

import com.platformer.core.connection.ClientMessage;
import com.platformer.core.connection.Intent;
import com.platformer.core.world.Block;
import com.platformer.core.world.World;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EntityPhysicsTest {

    private final int UPS=60;
    private final double step =1D/UPS;

    private static final EntityType TYPE = new EntityType("test:box", 0.6, 1.6, 0,
            new MovementStats(7, 25, 44, 88, 16, 56),
            new InteractionStats(0.1, 5));

    @Test
    void fallsAndLandsOnFloor() {
        byte[][] map = new byte[10][10];
        Arrays.fill(map[5], (byte) Block.DIRT.ordinal());
        World world = new World(map);
        Entity entity = new Entity(1, TYPE, 2, 1);

        run(world,entity,2);

        assertEquals(5 - 1.6, entity.getY(), 1e-9);
        assertTrue(entity.isOnGround());
    }

    private void run(World world,Entity entity,double seconds){
        ClientMessage idle = new ClientMessage(Intent.empty(), List.of());
        int ticks=(int)Math.round(seconds*60);
        for (int i = 0; i <ticks; i++)
            entity.update(step, idle, world);
    }
}