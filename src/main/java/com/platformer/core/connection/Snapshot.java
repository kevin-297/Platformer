package com.platformer.core.connection;

import com.platformer.core.world.Block;

public record Snapshot(long tick, double playerX, double playerY, Block[] inventory, int selected) {
}
