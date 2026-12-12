package com.platformer.core.entity;

public record EntityType(String id,double width,double height,int storage,MovementStats movement,InteractionStats interaction) {
}
