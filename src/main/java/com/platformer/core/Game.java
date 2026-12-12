package com.platformer.core;

import com.platformer.core.connection.ClientController;
import com.platformer.core.connection.Snapshot;
import com.platformer.core.entity.BotController;
import com.platformer.core.entity.Entity;
import com.platformer.core.entity.EntityRegistry;
import com.platformer.core.world.Block;
import com.platformer.core.world.World;
import com.platformer.core.world.WorldView;

import java.util.concurrent.locks.LockSupport;

public class Game {

    private volatile Snapshot snapshot;

    private volatile boolean running;

    private long tick;

    private final EntityRegistry eRegistry=new EntityRegistry();

    private final Thread thread;
    private final World world;
    private final Entity player;

    public Game(ClientController controller,EntityRegistry eRegistry){
        this.world=World.fromSeed(123,700,500);
        this.player=world.spawn(eRegistry.get("vanilla:human"),controller,world.getWorldWidthMiddle());
        player.acquireBlock(Block.DIRT);
        player.acquireBlock(Block.GRASS);
        player.acquireBlock(Block.STONE);

        world.spawn(eRegistry.get("vanilla:slime"),new BotController(123,world),world.getWorldWidthMiddle()+2);
        world.spawn(eRegistry.get("vanilla:slime"),new BotController(123,world),world.getWorldWidthMiddle()-4);

        world.update(0);

        this.thread=new Thread(this::loop);
        this.snapshot=buildSnapshot(0);
    }

    public WorldView getWorldView(){
        return world;
    }
    public Snapshot getSnapshot(){
        return snapshot;
    }

    private Snapshot buildSnapshot(long tick){
        return new Snapshot(tick, player.getId(),world.getEntityStates(), player.getInventory(),player.getSelectedSlot());
    }

    private void loop(){
        final long NANO_STEP=1_000_000_000L/60L;
        final double STEP=1/60D;
        final int MAX_STEPS=5;

        long next=System.nanoTime();
        while(running){
            int steps=0;
            while(System.nanoTime()>=next && steps < MAX_STEPS){

                tick++;

                world.update(STEP);
                snapshot=buildSnapshot(tick);

                next+=NANO_STEP;

                steps++;
            }

            long now=System.nanoTime();
            if(now>=next)
                next=now+NANO_STEP;

            long dt=next-now;
            if(dt>0)
                LockSupport.parkNanos(dt);

        }
    }
    public void stop(){
        running=false;
    }
    public void start(){
        running=true;
        thread.start();
    }

}
