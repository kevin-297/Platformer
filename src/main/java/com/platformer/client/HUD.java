package com.platformer.client;

import com.platformer.core.*;

import java.awt.*;
import java.awt.geom.Point2D;

public class HUD {

    private final Texture texture;
    private final Game game;
    private PlayerInput input;

    public HUD(Game game, Texture texture){
        this.game=game;
        this.texture=texture;
        this.input=new PlayerInput(
                false,false,
                false,
                1,
                false,false,
                0,0
        );
    }

    public void update(PlayerInput input){
        this.input=input;
    }

    public void paint(Graphics g){
        int BLOCK_SIZE=16;
        Rectangle r =g.getClipBounds();
        Rectangle block=new Rectangle((r.width-BLOCK_SIZE)/2,5,BLOCK_SIZE,BLOCK_SIZE);

        g.setColor(texture.getBlockColor(Block.fromID(input.selected())));
        g.fillRect(block.x,block.y,block.width,block.height);

        g.setColor(Color.black);
        g.drawRect(block.x,block.y,block.width,block.height);

        WorldView view=game.getWorldView();
        Snapshot snap=game.getSnapshot();

        var playerX=snap.playerX()+view.getPlayerWidth()/2D;
        var playerY=view.getWorldHeight()-(snap.playerY()+view.getPlayerHeight());
        g.drawString(String.format("%.2f,%.2f", playerX, playerY), 10, 10);

    }
}
