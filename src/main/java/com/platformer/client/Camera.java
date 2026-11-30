package com.platformer.client;

import com.platformer.core.Player;
import com.platformer.core.Snapshot;
import com.platformer.core.WorldView;

import java.awt.*;

public class Camera {

    private double x,y;
    private volatile long drawX,drawY;
    private int viewWidth,viewHeight;

    public Camera(int width,int height){
        viewWidth=width;
        viewHeight=height;
    }

    public void update(Snapshot snapshot, WorldView view) {

        double T=Renderer.TILE_SIZE;

        int px=(int)Math.round(snapshot.playerX()*Renderer.TILE_SIZE);
        int py=(int)Math.round(snapshot.playerY()*Renderer.TILE_SIZE);
        int pw=(int)Math.round(Player.WIDTH*Renderer.TILE_SIZE);
        int ph=(int)Math.round(Player.HEIGHT*Renderer.TILE_SIZE);

        double playerX=px+pw/2;
        double playerY=py+ph/2;

        double width=view.getWorldWidth()*T;
        double height=view.getWorldHeight()*T;

        x=playerX-viewWidth /2;
        y=playerY-viewHeight/2;

        x=x<0?0:x>width -viewWidth ?width -viewWidth :x;
        y=y<0?0:y>height-viewHeight?height-viewHeight:y;

        publish();

    }

    private void publish(){
        drawX=Math.round(x);
        drawY=Math.round(y);
    }

    public Dimension getView(){
        return new Dimension(viewWidth,viewHeight);
    }

    public Rectangle getCamera(){
        return new Rectangle((int)drawX,(int)drawY,viewWidth,viewHeight);
    }

    public void applyCamera(Graphics2D g){
        g.translate(-drawX,-drawY);
    }
}
