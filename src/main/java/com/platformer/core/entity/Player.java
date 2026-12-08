package com.platformer.core.entity;

import com.platformer.core.connection.Command;
import com.platformer.core.connection.Intent;
import com.platformer.core.world.World;
import com.platformer.core.world.Block;

import java.util.List;

public class Player extends Entity {

    private int selectedSlot = 0;
    private static final int SLOT_COUNT=3;

    public Player(double tileX, double tileY) {
        super(EntityType.HUMAN,tileX,tileY);
    }

    public double getX() {
        return x;
    }
    public double getY() {
        return y;
    }
    public double getWidth() {
        return type.width;
    }
    public double getHeight() {
        return type.height;
    }

    public void selectSlot(int slot){
        if(0<=slot && slot<SLOT_COUNT)
            this.selectedSlot=slot;
    }
    public void cycleSlot(int delta){
        this.selectedSlot = Math.floorMod(selectedSlot + delta, SLOT_COUNT);
    }
    public Block getSelectedBlock(){
        return Block.fromID(selectedSlot+1);
    }
    public int getSelectedSlot(){
        return selectedSlot;
    }

    public boolean overlapsTile(int tx, int ty) {

        double x0 = getX();
        double y0 = getY();
        return (tx + 1 > x0 &&
                ty + 1 > y0 &&
                tx < x0 + getWidth() &&
                ty < y0 + getHeight());

    }
    public boolean canAct() {
        return cooldown <= 0;
    }
    public void resetCoolDown() {
        cooldown = type.movement.actionDelay();
    }

    @Override
    protected void handleIntent(Intent intent) {
        moveX=intent.moveX();
        moveY=intent.moveY();
    }

    @Override
    protected void handleCommands(List<Command> commands) {
        for(Command command:commands) {
            switch (command) {
                case Command.SelectSlot s -> selectSlot(s.slot());
                case Command.CycleSlot s -> cycleSlot(s.delta());
            }
        }
    }

    @Override
    protected void handleActions(Intent intent, World world) {
        if(canAct()){
            int tx=intent.targetX();
            int ty=intent.targetY();

            if(intent.secondary()&&world.placeBlock(tx,ty, getSelectedBlock()))
                resetCoolDown();
            else if(intent.primary()&&world.breakBlock(tx,ty))
                resetCoolDown();

        }
    }
}
