package com.platformer.core;

import com.platformer.core.connection.ClientController;
import com.platformer.core.connection.ClientMessage;
import com.platformer.core.connection.Snapshot;
import com.platformer.core.world.World;
import com.platformer.core.world.WorldView;

import java.util.concurrent.locks.LockSupport;

public class Game {

    private volatile Snapshot snapshot;

    private volatile boolean running;

    private long tick;

    private final Thread thread;
    private final World world;
    private final ClientController controller;

    public Game(World world,ClientController controller){
        this.world=world;
        this.thread=new Thread(this::loop);

        this.controller=controller;
        this.snapshot=new Snapshot(0,world.getPlayerX(),world.getPlayerY(),world.getPlayerInventory(),world.getSelectedSlot());
    }

    public WorldView getWorldView(){
        return world;
    }
    public Snapshot getSnapshot(){
        return snapshot;
    }

    private Snapshot buildSnapshot(long tick){
        return new Snapshot(tick, world.getPlayerX(),world.getPlayerY(),world.getPlayerInventory(),world.getSelectedSlot());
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

                world.update(STEP,new ClientMessage(controller.poll(),controller.drainCommands()));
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
