package com.platformer.core.world;

import com.platformer.core.entity.*;
import com.platformer.core.world.terrain.TerrainGen;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class World implements WorldView {

    public static final double EPS = 0.0001;
    public static final int GRAVITY=47;

    private final byte[][] map;
    private final int TILE_WIDTH;
    private final int TILE_HEIGHT;

    private final List<EntityControl> entities=new ArrayList<>();
    private final Queue<WorldChange> worldChangeQueue =new ConcurrentLinkedQueue<>();
    private final AtomicInteger idCounter=new AtomicInteger();

    public World(byte[][] map){
        this.map=map;
        this.TILE_HEIGHT=map.length;
        this.TILE_WIDTH=map[0].length;
    }

    public static World fromSeed(long seed,int width,int height){
        return new World(World.genMap(seed,width,height));
    }
    public static World fromFile(String filePath){
        return new World(World.loadMap(filePath));
    }

    public int nextId(){
        return idCounter.incrementAndGet();
    }

    public Entity spawn(EntityType type, Controller controller, double x){
        Entity entity=new Entity(nextId(),type,x,spawnY(type,x));
        worldChangeQueue.add(new WorldChange.Spawn(new EntityControl(entity,controller)));
        return entity;
    }
    public void despawn(Entity entity){
        worldChangeQueue.add(new WorldChange.Despawn(entity));
    }

    public List<EntityState> getEntityStates(){
        List<EntityState> entityStats=new ArrayList<>();
        for(EntityControl pair:entities) {
            Entity entity=pair.entity();
            entityStats.add(entity.getState());
        }
        return entityStats;
    }

    public double spawnY(EntityType type, double x) {
        int left=(int)Math.floor(x);
        int right=(int)Math.floor(x+type.width()-EPS);
        for(int ty=0;ty<TILE_HEIGHT;ty++)
            for(int tx=left;tx<=right;tx++)
                if(Block.fromID(map[ty][tx]).solid)
                    return ty-type.height();
        return 0;
    }
    public double getWorldWidthMiddle() {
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

    private boolean inBounds(int tx,int ty){
        return tx>=0 && tx<TILE_WIDTH && ty>=0 && ty<TILE_HEIGHT;
    }

    public boolean breakBlock(Entity actor, int tx,int ty){
        if(!inBounds(tx,ty) || !Reach.canReach(actor.getState(),tx,ty)) return false;

        if(map[ty][tx]==Block.AIR.ordinal())return false;
        map[ty][tx]=(byte)Block.AIR.ordinal();
        return true;
    }
    public boolean placeBlock(Entity actor, int tx, int ty, Block block){
        if(block==null)return false;
        var EState=actor.getState();
        if(!inBounds(tx,ty) || !Reach.canReach(EState,tx,ty)) return false;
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
        WorldChange change;
        while ((change= worldChangeQueue.poll())!=null) {
            switch (change){
                case WorldChange.Spawn spawn->entities.add(spawn.entityControl());
                case WorldChange.Despawn despawn->entities.removeIf((pair)->pair.entity()==despawn.entity());
            }
        }
        for(EntityControl pair:entities)
            pair.entity().update(dt,pair.controller().poll(pair.entity()),this);
    }
}
