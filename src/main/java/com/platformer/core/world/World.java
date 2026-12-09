package com.platformer.core.world;

import com.platformer.core.connection.*;
import com.platformer.core.entity.Entity;
import com.platformer.core.entity.EntityControl;
import com.platformer.core.entity.EntityType;
import com.platformer.core.entity.Player;
import com.platformer.core.world.terrain.TerrainGen;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

public class World implements WorldView {

    public static final int GRAVITY=47;

    private final byte[][] map;
    private final int TILE_WIDTH;
    private final int TILE_HEIGHT;

    private final Player player;
    private final List<EntityControl> entities=new ArrayList<>();

    public World(byte[][] map, ClientController controller){
        this.map=map;
        this.TILE_HEIGHT=map.length;
        this.TILE_WIDTH=map[0].length;

        player=new Player(spawnX(),spawnY(EntityType.HUMAN));
        player.acquireBlock(Block.DIRT);
        player.acquireBlock(Block.GRASS);
        player.acquireBlock(Block.STONE);

        spawn(player,controller);
    }

    private void spawn(Entity entity, Controller controller){
        entities.add(new EntityControl(entity,controller));
    }

    private double spawnY(EntityType type) {
        int x=(int)Math.floor(spawnX());
        for(int ty=0;ty<TILE_HEIGHT;ty++)
            if(Block.fromID(map[ty][x]).solid)return ty-type.height;
        return 0;
    }
    private double spawnX() {
        return TILE_WIDTH/2D;
    }

    public int getWorldWidth(){
        return TILE_WIDTH;
    }
    public int getWorldHeight(){
        return TILE_HEIGHT;
    }
    public Block getBlockAt(int x,int y){
        return Block.fromID(map[y][x]);
    }
    public double getPlayerX() {
        return player.getX();
    }
    public double getPlayerY(){
        return player.getY();
    }
    public int getSelectedSlot(){
        return player.getSelectedSlot();
    }

    private boolean inBounds(int tx,int ty){
        return tx>=0 && tx<TILE_WIDTH && ty>=0 && ty<TILE_HEIGHT;
    }

    public boolean breakBlock(Entity actor, int tx,int ty){
        if(!inBounds(tx,ty) || !Reach.canReach(actor.getX(),actor.getY(),tx,ty)) return false;

        if(map[ty][tx]==Block.AIR.ordinal())return false;
        map[ty][tx]=(byte)Block.AIR.ordinal();
        return true;
    }
    public boolean placeBlock(Entity actor, int tx, int ty, Block block){
        if(block==null)return false;
        if(!inBounds(tx,ty) || !Reach.canReach(actor.getX(),actor.getY(),tx,ty)) return false;
        if(map[ty][tx]!=Block.AIR.ordinal())return false;
        if(actor.overlapsTile(tx,ty))return false;
        map[ty][tx]=(byte)block.ordinal();
        return true;
    }

    public static byte[][] loadMap(String filePath) {

        byte[][] grid;

        try(InputStream inputStream= ClassLoader.getSystemResourceAsStream(filePath)){
            if(inputStream==null)
                throw new IllegalStateException(filePath+" not found");

            List<String> rows=new BufferedReader(new InputStreamReader(inputStream)).lines().map(String::trim).filter(l -> !l.isEmpty()).toList();

            if(rows.isEmpty())
                throw new IllegalStateException(filePath+" is Empty");

            grid=new byte[rows.size()][rows.getFirst().length()];

            int x=0,y=0;
            for(String row:rows){
                if(row.length()!=grid[0].length)
                    throw new IllegalStateException("Expected row size of : "+grid[0].length+" but found : "+row.length());
                for(char c:row.toCharArray()){
                    if(c<'0' || c-'0'>=Block.values().length)
                        throw new IllegalStateException("Unknown block id "+c);
                    byte value=(byte) (c-'0');
                    grid[y][x]=value;
                    x++;
                }
                x=0;
                y++;
            }
            return grid;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read "+filePath,e);
        }
    }
    public static byte[][] genMap(long seed,int width,int height){
        System.out.println(seed);
        return TerrainGen.generate(seed,width,height);
    }

    public boolean isSolid(int x,int y){
        return y >= map.length || y < 0 || x >= map[0].length || x < 0 || Block.fromID(map[y][x]).solid;
    }

    public void update(double dt) {
        for(EntityControl pair:entities)
            pair.entity().update(dt,pair.controller().poll(),this);
    }

    public Block[] getPlayerInventory() {
        return player.getInventory();
    }
}
