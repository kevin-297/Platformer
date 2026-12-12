package com.platformer.core.entity;

import com.platformer.core.connection.ClientMessage;
import com.platformer.core.connection.Command;
import com.platformer.core.connection.Intent;

import com.platformer.core.world.Block;
import com.platformer.core.world.World;
import com.platformer.core.world.WorldView;

import java.util.List;

public class Entity {

    private static final double EPS = 0.0001;

    private double moveX,moveY;

    private double x,y;
    private double vx,vy;

    private boolean onGround;
    private double cooldown;

    private final int id;
    private final Inventory inventory;
    private final EntityType type;

    public Entity(int id, EntityType type, double x, double y){
        this.type=type;
        this.id =id;
        this.inventory=new Inventory(type.storage());
        this.x=x;
        this.y=y;
    }

    private boolean select(int slot){
        return inventory.select(slot);
    }
    private void cycle(int delta){
        inventory.cycle(delta);
    }

    public Block getSelectedBlock(){
        return inventory.get(inventory.getSelected());
    }
    public int getSelectedSlot(){
        return inventory.getSelected();
    }
    public boolean acquireBlock(Block block){
        return inventory.add(block);
    }

    private void handleIntent(Intent intent){
        moveX=intent.moveX();
        moveY=intent.moveY();
    }
    private void handleCommands(List<Command> commands) {
        for(Command command:commands) {
            switch (command) {
                case Command.SelectSlot s -> select(s.slot());
                case Command.CycleSlot s -> cycle(s.delta());
            }
        }
    }
    private void handleActions(Intent intent, World world){
        if(canAct()){
            int tx=intent.targetX();
            int ty=intent.targetY();

            Block block =getSelectedBlock();

            if(intent.secondary()&&block!=null&&world.placeBlock(this,tx,ty, block))
                resetCoolDown();
            else if(intent.primary()&&world.breakBlock(this,tx,ty))
                resetCoolDown();

        }
    }
    private void physics(double dt, WorldView view){
        cooldown = Math.max(0, cooldown - dt);

        double tileAY = World.GRAVITY;
        vy += tileAY * dt;

        if (moveY<0 && onGround)
            vy = -type.movement().jumpSpeed();

        vy = Math.min(vy, type.movement().maxFallSpeed());

        onGround = false;
        y += vy * dt;

        int topTile = (int) Math.floor(y);
        int downTile = (int) Math.floor(y + type.height() - EPS);
        int leftTile = (int) Math.floor(x);
        int rightTile = (int) Math.floor(x + type.width() - EPS);

        if (vy != 0) {
            for (int tx = leftTile; tx <= rightTile; tx++) {
                int ty = (vy > 0) ? downTile : topTile;
                if (view.isSolid(tx, ty)) {
                    if (vy > 0) {
                        y = ty - type.height();
                        onGround = true;
                    } else
                        y = ty + 1;
                    vy = 0;
                    break;
                }
            }
        }

        int dir = (int) Math.signum(moveX);

        double tileAX;

        if (dir != 0) {
            if (vx != 0 && dir != Math.signum(vx))
                tileAX = dir * type.movement().turnAcceleration();
            else
                tileAX = dir * type.movement().hAcceleration();
            vx += tileAX * dt;
        } else {
            double drop = type.movement().friction() * dt;
            if (Math.abs(vx) <= drop)
                vx = 0;
            else
                vx -= Math.signum(vx) * drop;
        }

        if (Math.abs(vx) > type.movement().maxHSpeed())
            vx = Math.signum(vx) * type.movement().maxHSpeed();

        x += vx * dt;

        topTile = (int) Math.floor(y);
        downTile = (int) Math.floor(y + type.height() - EPS);
        leftTile = (int) Math.floor(x);
        rightTile = (int) Math.floor(x + type.width() - EPS);

        if (vx != 0) {
            for (int ty = topTile; ty <= downTile; ty++) {
                int tx = (vx > 0) ? rightTile : leftTile;
                if (view.isSolid(tx, ty)) {
                    if (vx > 0)
                        x = tx - type.width();
                    else
                        x = tx + 1;
                    vx = 0;
                    break;
                }
            }
        }
    }

    public final void update(double dt, ClientMessage input, World world){
        Intent intent=input.intent();
        List<Command> commands= input.commands();

        handleCommands(commands);
        handleIntent(intent);

        physics(dt,world);

        handleActions(intent,world);
    }

    public int getId(){
        return id;
    }
    public EntityType getType(){
        return type;
    }
    public EntityState getState(){
        return new EntityState(getId(),getType(),x,y);
    }
    public double getX() {
        return x;
    }
    public double getY() {
        return y;
    }
    public boolean isOnGround(){
        return onGround;
    }
    public double getwidth() {
        return type.width();
    }
    public double getheight() {
        return type.height();
    }

    public boolean overlapsTile(int tx, int ty) {
        double x0 = getX();
        double y0 = getY();
        return (tx + 1 > x0 &&
                ty + 1 > y0 &&
                tx < x0 + getwidth() &&
                ty < y0 + getheight());

    }

    public boolean canAct() {
        return cooldown <= 0;
    }
    public void resetCoolDown() {
        cooldown = type.interaction().actionDelay();
    }

    public Block[] getInventory() {

        Block[] out=new Block[inventory.getCapacity()];
        for(int i=0;i<out.length;i++)
            out[i]=inventory.get(i);
        return out;
    }
}
