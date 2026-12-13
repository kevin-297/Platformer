package com.platformer.core.entity;

import java.util.Objects;

public record EntityType(String id, double width, double height, int storage, MovementStats movement, InteractionStats interaction) {
    public EntityType {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(movement, "movement");
        Objects.requireNonNull(interaction, "interaction");
        if (width <= 0 || height <= 0)
            throw new IllegalArgumentException(id + ": size must be positive");
        if (storage < 0)
            throw new IllegalArgumentException(id + ": storage can't be negative");
    }
}
