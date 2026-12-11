package com.platformer.core;

import com.platformer.core.connection.ClientController;
import com.platformer.core.connection.Snapshot;
import com.platformer.core.entity.BotController;
import com.platformer.core.entity.Entity;
import com.platformer.core.entity.EntityState;
import com.platformer.core.entity.EntityType;

import com.platformer.core.world.Block;
import com.platformer.core.world.World;
import com.platformer.core.world.WorldView;

import java.util.List;
import java.util.concurrent.locks.LockSupport;

public class Game {

    private volatile Snapshot snapshot;

    private volatile boolean running;

    private long tick;

    private final Thread thread;
    private final World world;
    private final Entity player;

    public Game(ClientController controller){
        this.world=World.fromSeed(123,700,500);
        this.player=new Entity(world.nextId(),EntityType.HUMAN,world.playerSpawnX(),world.playerSpawnY(EntityType.HUMAN));
        this.thread=new Thread(this::loop);

        player.acquireBlock(Block.DIRT);
        player.acquireBlock(Block.GRASS);
        player.acquireBlock(Block.STONE);

        Entity slime1=new Entity(world.nextId(),EntityType.SLIME,world.playerSpawnX(),world.playerSpawnY(EntityType.SLIME));
        Entity slime2=new Entity(world.nextId(),EntityType.SLIME,world.playerSpawnX(),world.playerSpawnY(EntityType.SLIME));


        world.spawn(player,controller);
        world.spawn(
                slime1,
                new BotController(123,world,slime1)
        );
        world.spawn(
                slime2,
                new BotController(123,world,slime2)
        );

        this.snapshot=new Snapshot(0,
                player.getId(),
                List.of
                        (
                                new EntityState(player.getId(),player.getType(),player.getX(),player.getY()),
                                new EntityState(slime1.getId(),slime1.getType(),slime1.getX(),slime1.getY()),
                                new EntityState(slime2.getId(),slime2.getType(),slime2.getX(),slime2.getY())
                        ),
                player.getInventory(),
                player.getSelectedSlot()
        );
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
