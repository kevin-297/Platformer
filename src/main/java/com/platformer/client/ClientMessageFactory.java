package com.platformer.client;

import com.platformer.core.ClientMessage;
import com.platformer.core.Command;
import com.platformer.core.Intent;

import java.util.ArrayList;
import java.util.List;

import java.awt.*;

public class ClientMessageFactory {

    private final TileSelector selection;

    public ClientMessageFactory(TileSelector selection){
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

        Point selected=selection.getSelectedTile();
        float moveX=(frame.isHeld(Action.RIGHT) ? 1f : 0f) - (frame.isHeld(Action.LEFT) ? 1f : 0f);

        Intent intent=new Intent(
                moveX,
                frame.isHeld(Action.UP),
                frame.isHeld(Action.PRIMARY),
                frame.isHeld(Action.SECONDARY),
                selected.x,
                selected.y
        );

        return new ClientMessage(intent,commands);
    }

}
