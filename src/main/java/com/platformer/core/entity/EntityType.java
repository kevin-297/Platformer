package com.platformer.core.entity;

public enum EntityType{

    HUMAN(0.6,1.6,9,new MovementStats(7,25,44,88,16,56),new InteractionStats(0.1,5)),
    SLIME(0.8,0.8,0,new MovementStats(3,25,20,40,18,30),new InteractionStats(0.5,0));

    public final double width;
    public final double height;
    public final int storage;
    public final MovementStats movement;
    public final InteractionStats interaction;

    EntityType(double width, double height, int storage, MovementStats movement, InteractionStats interaction){
        this.width=width;
        this.height=height;
        this.storage=storage;
        this.movement=movement;
        this.interaction=interaction;
    }
}
