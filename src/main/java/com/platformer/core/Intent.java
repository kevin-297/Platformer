package com.platformer.core;

public record Intent   (
                        float moveX,
                        boolean jump,
                        boolean primary,
                        boolean secondary,
                        int targetX, int targetY
                        ) {

    public static Intent empty(){
        return new Intent(
          0,
          false,
          false,false,
          0,0
        );
    }

}
