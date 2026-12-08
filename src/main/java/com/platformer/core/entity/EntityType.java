package com.platformer.core.entity;

public enum EntityType{

    HUMAN(0.6,1.6,new MovementStats(7,25,44,88,16,56,0.1));

    public final double width;
    public final double height;
    public final MovementStats movement;

    EntityType(double width, double height, MovementStats movement){
        this.width=width;
        this.height=height;
        this.movement=movement;
    }
}
