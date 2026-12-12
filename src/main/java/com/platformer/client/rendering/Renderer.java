package com.platformer.client.rendering;

import com.platformer.core.entity.EntityRegistry;
import com.platformer.core.entity.EntityState;
import com.platformer.core.connection.Snapshot;
import com.platformer.core.world.Block;
import com.platformer.core.world.WorldView;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class Renderer {

    public static final int TILE_SIZE=32;

    private final EntityRegistry eRegistry;
    private final Camera camera;
    private final Texture texture;
    private final WorldView view;

    public Renderer(EntityRegistry eRegistry, Camera camera, Texture texture, WorldView view){
        this.eRegistry=eRegistry;
        this.camera=camera;
        this.texture=texture;
        this.view=view;
    }

    public void paint(Graphics2D g, Snapshot snapshot){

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
        List<EntityState> entities = new ArrayList<>(snapshot.entities().stream().filter(ES -> ES.id() != snapshot.selfID()).toList());
        EntityState self=snapshot.self();
        if(self!=null)
            entities.addLast(self);
        for(EntityState entity:entities){
            var x=(int)Math.round(entity.x()*TILE_SIZE);
            var y=(int)Math.round(entity.y()*TILE_SIZE);
            var width=(int)Math.round(entity.type().width()*TILE_SIZE);
            var height=(int)Math.round(entity.type().height()*TILE_SIZE);

            g.setColor(texture.getEntityColor(entity.type()));
            g.fillRect(x,y,width,height);
        }


    }

}
