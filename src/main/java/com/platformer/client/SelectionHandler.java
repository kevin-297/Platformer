package com.platformer.client;

import java.awt.*;

public class SelectionHandler {

    private final MouseInput mouse;
    private final Camera camera;

    public SelectionHandler(MouseInput mouse, Camera cam){
        this.mouse=mouse;
        this.camera=cam;
    }

    public Point getSelectedTile(){
        Rectangle cam=camera.getCamera();
        int tx=Math.floorDiv(mouse.getX()+cam.x,Renderer.TILE_SIZE);
        int ty=Math.floorDiv(mouse.getY()+cam.y,Renderer.TILE_SIZE);

        return new Point(tx,ty);
    }

}
