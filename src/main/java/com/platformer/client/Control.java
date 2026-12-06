package com.platformer.client;

public record Control(Device device, int code) {
    public static Control keyboard(int code){
        return new Control(Device.KEYBOARD,code);
    }
    public static Control mouse(int code){
        return new Control(Device.MOUSE,code);
    }
}
