package com.platformer.client;

import com.platformer.core.ClientMessage;
import com.platformer.core.Command;
import com.platformer.core.Intent;

import java.util.ArrayList;
import java.util.List;

import java.awt.*;

public class ClientMessageFactory {

    private final SelectionHandler selection;

    private final int TEMP_SLOTS=3;
    private int inventory=1;

    public ClientMessageFactory(SelectionHandler selection){
        this.selection=selection;
    }

    public ClientMessage create(InputFrame frame){

        List<Command> commands=new ArrayList<>();

        for (Action act : frame.events()) {
            switch (act) {
                case SLOT1, SLOT2, SLOT3  -> commands.add(new Command.SelectSlot(act.arg));
                case NEXT_SLOT, PREV_SLOT -> commands.add(new Command.CycleSlot(act.arg));
                default -> { }
            }
        }

        for (Command c : commands) {
            switch (c) {
                case Command.SelectSlot s -> inventory = s.slot() + 1;
                case Command.CycleSlot s  -> inventory = Math.floorMod(inventory - 1 + s.delta(), TEMP_SLOTS) + 1;
            }
        }

        Point selected=selection.getSelectedTile();
        float moveX=(frame.isHeld(Action.RIGHT) ? 1f : 0f) - (frame.isHeld(Action.LEFT) ? 1f : 0f);

        Intent intent=new Intent(
                moveX,
                frame.isHeld(Action.UP),
                inventory,
                frame.isHeld(Action.PRIMARY),
                frame.isHeld(Action.SECONDARY),
                selected.x,
                selected.y
        );

        return new ClientMessage(intent,commands);
    }

}
