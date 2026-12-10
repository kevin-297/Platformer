package com.platformer.core.entity;

public enum EntityType{

    HUMAN(0.6,1.6,9,new MovementStats(7,25,44,88,16,56),new InteractionStates(0.1,5));

    public final double width;
    public final double height;
    public final int storage;
    public final MovementStats movement;
    public final InteractionStates interaction;

    EntityType(double width, double height,int storage, MovementStats movement,InteractionStates interaction){
        this.width=width;
        this.height=height;
        this.storage=storage;
        this.movement=movement;
        this.interaction=interaction;
    }
}
