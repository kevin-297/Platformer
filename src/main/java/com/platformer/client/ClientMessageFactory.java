package com.platformer.client;

import com.platformer.client.input.Action;
import com.platformer.client.input.InputFrame;
import com.platformer.core.connection.ClientMessage;
import com.platformer.core.connection.Command;
import com.platformer.core.connection.Intent;

import java.util.ArrayList;
import java.util.List;

import java.awt.Point;

public class ClientMessageFactory {

    private final TileSelector selection;

    public ClientMessageFactory(TileSelector selection){
        this.selection=selection;
    }

    public ClientMessage create(InputFrame frame){

        List<Command> commands=new ArrayList<>();

        for (Action act : frame.events()) {
            switch (act) {
                case SLOT1, SLOT2, SLOT3, SLOT4, SLOT5, SLOT6, SLOT7, SLOT8, SLOT9  -> commands.add(new Command.SelectSlot(act.arg));
                case NEXT_SLOT, PREV_SLOT -> commands.add(new Command.CycleSlot(act.arg));
                default -> { }
            }
        }

        Point selected=selection.getSelectedTile();

        float moveX=(frame.isHeld(Action.RIGHT) ? 1f : 0f) - (frame.isHeld(Action.LEFT) ? 1f : 0f);
        float moveY=(frame.isHeld(Action.DOWN) ? 1f : 0f) - (frame.isHeld(Action.UP) ? 1f : 0f);

        Intent intent=new Intent(
                moveX,
                moveY,
                frame.isHeld(Action.PRIMARY),
                frame.isHeld(Action.SECONDARY),
                selected.x,
                selected.y
        );

        return new ClientMessage(intent,commands);
    }

}
