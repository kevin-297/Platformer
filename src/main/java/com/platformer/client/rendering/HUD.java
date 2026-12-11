package com.platformer.client.rendering;

import com.platformer.core.entity.EntityType;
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
        Rectangle selected =new Rectangle((r.width-BLOCK_SIZE)/2,5,BLOCK_SIZE,BLOCK_SIZE);

        Block[] inventory=snapshot.inventory();
        int index=snapshot.selected();
        Block block=(inventory.length>index)?inventory[index]:null;
        if(block!=null) {
            g.setColor(texture.getBlockColor(block));
            g.fillRect(selected.x, selected.y, selected.width, selected.height);
        }

        g.setColor(Color.black);
        g.drawRect(selected.x, selected.y, selected.width, selected.height);

        var player=snapshot.self();

        if(player==null)return;

        var playerX=player.x()+ player.type().width/2D;
        var playerY=view.getWorldHeight()-(player.y()+player.type().height);

        g.drawString(String.format("%.2f,%.2f", playerX, playerY), 10, 10);

    }
}
