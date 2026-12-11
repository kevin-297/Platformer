package com.platformer.client;

import com.platformer.client.input.*;
import com.platformer.client.rendering.Camera;
import com.platformer.client.rendering.HUD;
import com.platformer.client.rendering.Renderer;
import com.platformer.client.rendering.Texture;
import com.platformer.core.Game;
import com.platformer.core.connection.ClientController;
import com.platformer.core.connection.Snapshot;
import com.platformer.core.entity.EntityType;
import com.platformer.core.world.Reach;

import javax.swing.JPanel;

import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;

import java.util.List;

public class Pane extends JPanel {

    private final int FPS=60;
    private final long delta=1_000_000_000/FPS;

    private final Color BG_COLOR=Color.white;

    private volatile Snapshot snapshot;

    private final Texture texture=new Texture();
    private final Camera camera=new Camera(700,500);

    private final Game game;
    private final ClientController controller;
    private final com.platformer.client.rendering.Renderer renderer;
    private final HUD hud;

    private final KeyInput keyboard =new KeyInput();
    private final MouseInput mouse=new MouseInput();
    private final FocusInput focus=new FocusInput(List.of(mouse,keyboard));

    private final TileSelector selection=new TileSelector(mouse,camera);
    private final ClientMessageFactory messageFactory=new ClientMessageFactory(selection);

    private final Bindings bindings=new Bindings();
    private final InputMapper mapper=new InputMapper(List.of(mouse,keyboard),bindings);

    public Pane(Game game,ClientController controller){
        this.game=game;
        this.controller=controller;
        
        this.renderer=new com.platformer.client.rendering.Renderer(camera,texture,game.getWorldView());
        this.hud=new HUD(game.getWorldView(),texture);

        init();
        loop();
    }

    private void init(){
        Dimension screen=camera.getView();
        setPreferredSize(new Dimension(screen.width,screen.height));
        setBackground(BG_COLOR);
        setOpaque(true);
        setFocusable(true);

        addFocusListener(focus);
        addKeyListener(keyboard);
        addMouseListener(mouse);
        addMouseWheelListener(mouse);
        addMouseMotionListener(mouse);

    }
    private void loop(){
        Thread gameLoop=new Thread(()->{
            long now=System.nanoTime();
            long next=now+delta;
            long elapsed;
            while(!Thread.interrupted()){
                now=System.nanoTime();
                elapsed=next-now;
                if(elapsed<=0){
                    this.snapshot=game.getSnapshot();
                    update();
                    repaint();

                    next+=delta;
                }
                else{
                    try {
                        Thread.sleep((long)(elapsed/1_000_000),(int)(elapsed%1_000_000));
                    } catch (InterruptedException e) {
                        return;
                    }
                }

            }
        });
        gameLoop.setDaemon(true);
        gameLoop.start();
    }

    private void update(){
        controller.submit(messageFactory.create(mapper.map()));
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Snapshot snap=snapshot;

        if(snap==null)return;

        Graphics2D g2=(Graphics2D)g.create();

        camera.update(snap,game.getWorldView());
        camera.applyCamera(g2);

        renderer.paint(g2,snap);

        outline(g2,snap);
        
        g2.dispose();

        hud.paint(g,snap);

    }

    private void outline(Graphics2D g,Snapshot snapshot) {
        g.setColor(Color.black);

        int T= Renderer.TILE_SIZE;
        Point tile=selection.getSelectedTile();

        var player=snapshot.self();

        if(player==null)return;

        if(Reach.canReach(player,tile.x,tile.y))
            g.drawRect(tile.x*T,tile.y*T,T,T);

    }

}
