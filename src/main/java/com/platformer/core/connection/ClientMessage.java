package com.platformer.core.connection;

import java.util.List;

public record ClientMessage(Intent intent, List<Command> commands ) {
    public ClientMessage{
        commands=List.copyOf(commands);
    }
}
