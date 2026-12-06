package com.platformer.core;

import java.util.List;

public record ClientMessage(Intent intent, List<Command> commands ) {
}
