package com.platformer.core.world;

public interface WorldView {
    boolean isSolid(int x,int y);

    int getWorldWidth();
    int getWorldHeight();
    Block getBlockAt(int x, int y);
}
