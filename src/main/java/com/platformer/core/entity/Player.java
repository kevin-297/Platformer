package com.platformer.core.entity;

import com.platformer.core.connection.Command;
import com.platformer.core.connection.Intent;
import com.platformer.core.world.Block;
import com.platformer.core.world.World;

import java.util.List;

public class Player extends Entity {

    public Player(double tileX, double tileY) {
        super(EntityType.HUMAN,tileX,tileY);
    }

    @Override protected void handleIntent(Intent intent) {
        moveX=intent.moveX();
        moveY=intent.moveY();
    }
    @Override protected void handleCommands(List<Command> commands) {
        for(Command command:commands) {
            switch (command) {
                case Command.SelectSlot s -> select(s.slot());
                case Command.CycleSlot s -> cycle(s.delta());
            }
        }
    }
    @Override protected void handleActions(Intent intent, World world) {
        if(canAct()){
            int tx=intent.targetX();
            int ty=intent.targetY();

            Block block =getSelectedBlock();
            if(block==null)return;

            if(intent.secondary()&&world.placeBlock(this,tx,ty, block))
                resetCoolDown();
            else if(intent.primary()&&world.breakBlock(this,tx,ty))
                resetCoolDown();

        }
    }
}
