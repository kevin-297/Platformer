package com.platformer.core.world;

import com.platformer.core.entity.EntityStats;
import com.platformer.core.entity.EntityType;

public class Reach {

    public static boolean canReach(EntityStats user, int tx, int ty){
        if(user.type().interaction.reach()<=0)return false;

        double dx=(tx+0.5)-(user.x()+user.type().width /2);
        double dy=(ty+0.5)-(user.y()+user.type().height/2);
        double distance=user.type().interaction.reach();
        return dx*dx+dy*dy<=distance*distance;
    }

}
