package com.platformer.core.world;

import com.platformer.core.entity.Entity;
import com.platformer.core.entity.EntityControl;

public sealed interface WorldChange {
    record Spawn(EntityControl entityControl) implements WorldChange{}
    record Despawn(Entity entity) implements WorldChange{}
}
