package com.platformer.core.entity;

import com.platformer.core.connection.ClientMessage;
import com.platformer.core.connection.Intent;
import com.platformer.core.world.WorldView;
import com.platformer.core.world.terrain.Noise;

import java.util.List;

public class BotController implements Controller{

    private static final int DECISIONS=2;

    private long tick=0;
    private long lastTick;
    private float moveX,moveY;

    private final long period=120;

    private final WorldView view;
    private final Entity mob;
    private final int seed;

    public BotController(int seed,WorldView view,Entity mob){
        this.seed=seed+mob.getId();
        this.view=view;
        this.mob=mob;
    }

    @Override public ClientMessage poll() {
        if(mob.isOnGround()) {
            tick++;
            if(tick>lastTick+period) {
                lastTick=tick;
                int choice = (int) Math.floor(DECISIONS * Noise.value1D(seed, tick));
                moveX = (choice%2==0)?-1:1;
                moveY = -1;
            }
            else{
                moveX=0;
                moveY=0;
            }
        }
        return new ClientMessage(new Intent(moveX,moveY,false,false,0,0), List.of());
    }
}
