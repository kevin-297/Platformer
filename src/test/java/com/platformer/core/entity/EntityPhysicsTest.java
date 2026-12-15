package com.platformer.core.entity;

import com.platformer.core.connection.ClientMessage;
import com.platformer.core.connection.Command;
import com.platformer.core.connection.Intent;
import com.platformer.core.world.Block;
import com.platformer.core.world.World;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EntityPhysicsTest {

    private final int UPS=60;
    private final double step =1D/UPS;

    private static final EntityType TYPE = new EntityType("test:box", 0.6, 1.6, 0,
            new MovementStats(7, 25, 44, 88, 16, 56),
            new InteractionStats(0.1, 5));

    @Test
    void fallsAndLandsOnFloor() {
        byte[][] map = new byte[10][10];
        Arrays.fill(map[5], (byte) Block.DIRT.ordinal());
        World world = new World(map);
        Entity player = new Entity(1, TYPE, 2, 1);

        run(world, player,2);

        assertEquals(5 - player.getHeight(), player.getY(), 1e-9);
        assertTrue(player.isOnGround());
    }
    @Test
    void wallBlocksHorizontalMovement(){
        byte[][] map=new byte[10][10];
        for(int x:List.of(1,9))
            for (int y = 0; y < 10; y++)
                map[y][x] = (byte) Block.STONE.ordinal();
        Arrays.fill(map[5], (byte) Block.STONE.ordinal());
        World world=new World(map);
        Entity player=new Entity(1,TYPE,5,1);
        run(world,player,3);
        Intent right=new Intent(
                1,
                0,
                false,
                false,
                0,
                0
        );
        runWithMessage(world,player,right,List.of(),3);
        assertEquals(9-player.getWidth(),player.getX(),1e-9);
        Intent left=new Intent(
                -1,
                0,
                false,
                false,
                0,
                0
        );
        runWithMessage(world,player,left,List.of(),3);
        assertEquals(2,player.getX(),1e-9);
    }

    @Test
    void ceilBlocksVerticalMovement(){
        byte[][] map=new byte[10][10];
        Arrays.fill(map[5], (byte) Block.STONE.ordinal());
        World world=new World(map);
        Entity player=new Entity(1,TYPE,5,1);
        run(world,player,3);
        Arrays.fill(map[2],(byte) Block.STONE.ordinal());
        int seconds=2;
        Intent jump=new Intent(
                0,
                -1,
                false,
                false,
                0,
                0
        );
        double minY=player.getY();
        ClientMessage message = new ClientMessage(jump,List.of());
        for (int i = 0; i <seconds*60; i++) {
            player.update(step, message, world);
            minY= Math.min(player.getY(), minY);
        }
        assertEquals(3,minY,1e-9);
    }
    @Test
    void midAirJump(){
        byte[][] map=new byte[10][1];
        World world=new World(map);
        Entity player=new Entity(1,TYPE,0,0);
        Intent jump=new Intent(
                0,
                -1,
                false,
                false,
                0,
                0
        );
        double lastY=player.getY();
        ClientMessage message = new ClientMessage(jump,List.of());
        while(!player.isOnGround()){
            player.update(step, message, world);
            assertTrue(player.getY()>lastY);
            lastY=player.getY();
        }
    }
    @Test
    void walkOffLedgeFall(){
        byte[][] map=new byte[10][10];
        World world=new World(map);
        Entity player=new Entity(1,TYPE,0,0);
        map[2][0]=(byte) Block.STONE.ordinal();

        ClientMessage empty = new ClientMessage(Intent.empty(),List.of());
        Intent right=new Intent(
                1,
                0,
                false,
                false,
                0,
                0
        );
        ClientMessage goRight = new ClientMessage(right,List.of());

        while(!player.isOnGround()) //Waiting until the player steps on the stone
            player.update(step, empty, world);
        while(player.isOnGround())  //Waiting until the player passes  the edge
            player.update(step, goRight, world);

        double lastY=player.getY();
        while(!player.isOnGround()){ //Testing if it falls
            player.update(step, empty, world);
            assertTrue(player.getY()>lastY);
            lastY=player.getY();
        }
    }
    @Test
    void longFallWontTunnel(){
        byte[][] map=new byte[100][1];
        World world=new World(map);
        Entity player=new Entity(1,TYPE,0,0);
        map[90][0]=(byte) Block.STONE.ordinal();

        ClientMessage empty = new ClientMessage(Intent.empty(),List.of());
        while(!player.isOnGround()) //Waiting until the player stops falling
            player.update(step, empty, world);
        assertEquals(90-player.getHeight(),player.getY(),1e-9);
    }
    @Test
    void releaseBringsPlayerToStop(){
        byte[][] map=new byte[3][100];
        World world=new World(map);
        Entity player=new Entity(1,TYPE,0,0);
        Arrays.fill(map[2],(byte) Block.STONE.ordinal());

        ClientMessage empty = new ClientMessage(Intent.empty(),List.of());
        while(!player.isOnGround()) //Waiting until the player lands on the stone floor
            player.update(step, empty, world);

        Intent right=new Intent(
                1,
                0,
                false,
                false,
                0,
                0
        );
        runWithMessage(world,player,right,List.of(),1);//go right
        run(world,player,1);//release
        double lastX=player.getX();
        run(world,player,step);
        assertEquals(player.getX(),lastX,1e-9);
    }

    private void run(World world,Entity entity,double seconds){
        runWithMessage(world,entity,Intent.empty(),List.of(),seconds);
    }
    private void runWithMessage(World world, Entity entity, Intent intent, List<Command> commands, double seconds){
        ClientMessage message = new ClientMessage(intent,commands);
        int ticks=(int)Math.round(seconds*60);
        for (int i = 0; i <ticks; i++)
            entity.update(step, message, world);
    }
}