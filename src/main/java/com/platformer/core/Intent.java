package com.platformer.core;

public record Intent   (
                        float moveX,
                        boolean jump,
                        int selected,
                        boolean primary,
                        boolean secondary,
                        int targetX, int targetY
                        ) {

    public static Intent empty(){
        return new Intent(
          0,
          false,
          1,
          false,false,
          0,0
        );
    }

}
