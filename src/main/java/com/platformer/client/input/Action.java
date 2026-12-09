package com.platformer.client.input;

public enum Action {
    PRIMARY(Type.HELD,Scope.GLOBAL),SECONDARY(Type.HELD,Scope.GLOBAL),
    UP(Type.HELD,Scope.GLOBAL),DOWN(Type.HELD,Scope.GLOBAL),
    RIGHT(Type.HELD,Scope.GLOBAL),
    LEFT(Type.HELD,Scope.GLOBAL),
    NEXT_SLOT(Type.EVENT,Scope.GLOBAL,+1),PREV_SLOT(Type.EVENT,Scope.GLOBAL,-1),
    SLOT1(Type.EVENT,Scope.GLOBAL,0),SLOT2(Type.EVENT,Scope.GLOBAL,1),SLOT3(Type.EVENT,Scope.GLOBAL,2),
    SLOT4(Type.EVENT,Scope.GLOBAL,3),SLOT5(Type.EVENT,Scope.GLOBAL,4),SLOT6(Type.EVENT,Scope.GLOBAL,5),
    SLOT7(Type.EVENT,Scope.GLOBAL,6),SLOT8(Type.EVENT,Scope.GLOBAL,7),SLOT9(Type.EVENT,Scope.GLOBAL,8);

    public enum Type {
        HELD, EVENT
    }
    public enum Scope {
        GLOBAL
    }

    public final Type type;
    public final Scope scope;
    public final int arg;

    Action(Type type,Scope scope){
        this(type,scope,0);
    }
    Action(Type type,Scope scope,int arg){
        this.type=type;
        this.scope=scope;
        this.arg=arg;
    }
}