package com.platformer.client;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record InputFrame(
        Set<Action> held,
        List<Action> events
){

public static InputFrame empty(){
    return new InputFrame(Set.of(),List.of());
}

public boolean isHeld(Action act){
    return held.contains(act);
}
public boolean isFired(Action act){
    return events.contains(act);
}

}
