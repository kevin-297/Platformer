package com.platformer.core.connection;

public record Intent   (
                        float moveX,
                        float moveY,
                        boolean primary,
                        boolean secondary,
                        int targetX, int targetY
                        ) {

    public static Intent empty(){
        return new Intent(
          0,
          0,
          false,false,
          0,0
        );
    }

}
