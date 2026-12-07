package com.platformer.core.world.terrain;

import com.platformer.core.world.Block;

public interface WorldView {
    boolean isSolid(int x,int y);

    int getWorldWidth();
    int getWorldHeight();
    Block getBlockAt(int x, int y);
}
