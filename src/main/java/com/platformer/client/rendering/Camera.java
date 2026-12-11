package com.platformer.client.rendering;

import com.platformer.core.entity.EntityType;
import com.platformer.core.connection.Snapshot;
import com.platformer.core.world.WorldView;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Graphics2D;


public class Camera {

    public record Position(long drawX,long drawY){}

    private double x,y;
    private volatile Position position=new Position(0,0);
    private final int viewWidth;
    private final int viewHeight;

    public Camera(int width,int height){
        viewWidth=width;
        viewHeight=height;
    }

    public void update(Snapshot snapshot, WorldView view) {
        var player=snapshot.self();

        if(player==null)return;

        double T=Renderer.TILE_SIZE;
        int px=(int)Math.round(player.x()*Renderer.TILE_SIZE);
        int py=(int)Math.round(player.y()*Renderer.TILE_SIZE);
        int pw=(int)Math.round(player.type().width*Renderer.TILE_SIZE);
        int ph=(int)Math.round(player.type().height*Renderer.TILE_SIZE);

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
        position=new Position(Math.round(x),Math.round(y));
    }

    public Dimension getView(){
        return new Dimension(viewWidth,viewHeight);
    }

    public Rectangle getCamera(){
        return new Rectangle((int)position.drawX(),(int)position.drawY(),viewWidth,viewHeight);
    }

    public void applyCamera(Graphics2D g){
        g.translate(-position.drawX(),-position.drawY());
    }
}
