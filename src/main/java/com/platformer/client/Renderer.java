package com.platformer.client;

import com.platformer.core.Block;
import com.platformer.core.Game;
import com.platformer.core.World;
import com.platformer.core.WorldView;

import java.awt.*;

public class Renderer {

    public static final int TILE_SIZE=32;

    private final Color PLAYER_COLOR=Color.black;
    private final Camera camera;
    private final Texture texture;
    private final Game game;

    public Renderer(Camera camera,Texture texture,Game game){
        this.camera=camera;
        this.texture=texture;
        this.game=game;
    }

    public void paint(Graphics2D g){

        var view=game.getWorldView();

        var TILE_HEIGHT=view.getWorldHeight();
        var TILE_WIDTH=view.getWorldWidth();

        var cam=camera.getCamera();

        int firstCol = Math.max(0, Math.floorDiv(cam.x, TILE_SIZE));
        int lastCol  = Math.min(TILE_WIDTH  - 1, Math.floorDiv(cam.x + cam.width  - 1, TILE_SIZE));
        int firstRow = Math.max(0, Math.floorDiv(cam.y, TILE_SIZE));
        int lastRow  = Math.min(TILE_HEIGHT - 1, Math.floorDiv(cam.y + cam.height - 1, TILE_SIZE));

        for(int i=firstRow;i<=lastRow;i++){
            for(int j=firstCol;j<=lastCol;j++){
                Block block=view.getBlockAt(j,i);
                if(texture.getBlockColor(block)==null)continue;
                g.setColor(texture.getBlockColor(block));
                g.fillRect(j*TILE_SIZE,i*TILE_SIZE,TILE_SIZE,TILE_SIZE);
            }
        }

        var snap=game.getSnapshot();

        var x=(int)Math.round(snap.playerX()*TILE_SIZE);
        var y=(int)Math.round(snap.playerY()*TILE_SIZE);
        var width=(int)Math.round(view.getPlayerWidth()*TILE_SIZE);
        var height=(int)Math.round(view.getPlayerHeight()*TILE_SIZE);

        g.setColor(PLAYER_COLOR);
        g.fillRect(x,y,width,height);

    }

}
