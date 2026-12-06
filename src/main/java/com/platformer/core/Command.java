package com.platformer.core;

public sealed interface Command {
    record SelectSlot(int slot) implements Command{}
    record CycleSlot(int delta) implements Command{}
}
