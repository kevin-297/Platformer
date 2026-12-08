package com.platformer.core.world;

import com.platformer.core.entity.EntityType;

public class Reach {

    public static final int DISTANCE=5;

    public static boolean canReach(double playerX,double playerY,int tx,int ty){
        double dx=(tx+0.5)-(playerX+ EntityType.HUMAN.width /2);
        double dy=(ty+0.5)-(playerY+EntityType.HUMAN.height/2);
        return dx*dx+dy*dy<=DISTANCE*DISTANCE;
    }

}
