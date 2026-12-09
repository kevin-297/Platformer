package com.platformer.core.entity;

public enum EntityType{

    HUMAN(0.6,1.6,9,new MovementStats(7,25,44,88,16,56,0.1));

    public final double width;
    public final double height;
    public final int storage;
    public final MovementStats movement;

    EntityType(double width, double height,int storage, MovementStats movement){
        this.width=width;
        this.height=height;
        this.storage=storage;
        this.movement=movement;
    }
}
