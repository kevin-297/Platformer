package com.platformer.client;

import com.platformer.client.input.MouseInput;
import com.platformer.client.rendering.Camera;
import com.platformer.client.rendering.Renderer;

import java.awt.Rectangle;
import java.awt.Point;

public class TileSelector {

    private final MouseInput mouse;
    private final Camera camera;

    public TileSelector(MouseInput mouse, Camera cam){
        this.mouse=mouse;
        this.camera=cam;
    }

    public Point getSelectedTile(){
        Rectangle cam=camera.getCamera();
        int tx=Math.floorDiv(mouse.getX()+cam.x, Renderer.TILE_SIZE);
        int ty=Math.floorDiv(mouse.getY()+cam.y,Renderer.TILE_SIZE);

        return new Point(tx,ty);
    }

}
