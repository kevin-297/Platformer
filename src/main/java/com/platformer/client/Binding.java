package com.platformer.client;

public record Binding(Action action) {
    public static Binding of(Action act){
        return new Binding(act);
    }
}
