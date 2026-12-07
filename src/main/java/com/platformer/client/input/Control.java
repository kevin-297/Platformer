package com.platformer.client.input;

public record Control(Device device, int code) {

    public static final int MOUSE_UP=100,MOUSE_DOWN=101;

    public static Control keyboard(int code){
        return new Control(Device.KEYBOARD,code);
    }
    public static Control mouse(int code){
        return new Control(Device.MOUSE,code);
    }
}
