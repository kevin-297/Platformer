package com.platformer.client.rendering;

import com.platformer.core.entity.EntityType;
import com.platformer.core.entity.Player;
import com.platformer.core.connection.Snapshot;
import com.platformer.core.world.Block;
import com.platformer.core.world.WorldView;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.Color;


public class HUD {

    private final Texture texture;
    private final WorldView view;

    public HUD(WorldView view, Texture texture){
        this.view=view;
        this.texture=texture;

    }

    public void paint(Graphics g, Snapshot snapshot){
        int BLOCK_SIZE=16;
        Rectangle r =g.getClipBounds();
        Rectangle block=new Rectangle((r.width-BLOCK_SIZE)/2,5,BLOCK_SIZE,BLOCK_SIZE);

        g.setColor(texture.getBlockColor(Block.fromID(snapshot.slot()+1)));
        g.fillRect(block.x,block.y,block.width,block.height);

        g.setColor(Color.black);
        g.drawRect(block.x,block.y,block.width,block.height);

        var playerX=snapshot.playerX()+ EntityType.HUMAN.width/2D;
        var playerY=view.getWorldHeight()-(snapshot.playerY()+EntityType.HUMAN.height);
        g.drawString(String.format("%.2f,%.2f", playerX, playerY), 10, 10);

    }
}
