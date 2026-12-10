package com.platformer.core.world;

import com.platformer.core.entity.EntityType;

public class Reach {

    public static boolean canReach(EntityType type, double playerX, double playerY, int tx, int ty){
        if(type.interaction.reach()<=0)return false;

        double dx=(tx+0.5)-(playerX+type.width /2);
        double dy=(ty+0.5)-(playerY+type.height/2);
        double distance=type.interaction.reach();
        return dx*dx+dy*dy<=distance*distance;
    }

}
