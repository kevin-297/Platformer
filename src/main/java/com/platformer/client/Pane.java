package com.platformer.client;

import com.platformer.core.*;

import javax.swing.*;
import java.awt.*;

public class Pane extends JPanel {

    private final int FPS=60;
    private final long delta=1_000_000_000/FPS;
    private final double step=1D/FPS;

    private final Color BG_COLOR=Color.white;

    private volatile PlayerInput input=new PlayerInput(
            false,false,
            false,
            1,
            false,false,
            0,0
    );

    private final Texture texture=new Texture();
    private final Camera camera=new Camera(700,500);

    private final Game game;
    private final Renderer renderer;
    private final HUD hud;

    public static final KeyInput keyboard =new KeyInput();
    public static final MouseInput mouse=new MouseInput();
    public static final FocusInput focus=new FocusInput(keyboard);

    public Pane(Game game){
        this.game=game;
        this.renderer=new Renderer(camera,texture,game);
        this.hud=new HUD(game,texture);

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

        Point selected=getSelectedTile();

        input=new PlayerInput(
                keyboard.isRight(),
                keyboard.isLeft(),
                keyboard.isJump(),
                keyboard.getSelected(),
                mouse.isRight(),
                mouse.isLeft(),
                selected.x,
                selected.y
        );

        game.setInput(input);

        double T=Renderer.TILE_SIZE;

        int px=(int)Math.round(game.getSnapshot().playerX()*Renderer.TILE_SIZE);
        int py=(int)Math.round(game.getSnapshot().playerY()*Renderer.TILE_SIZE);
        int pw=(int)Math.round(game.getWorldView().getPlayerWidth()*Renderer.TILE_SIZE);
        int ph=(int)Math.round(game.getWorldView().getPlayerHeight()*Renderer.TILE_SIZE);

        camera.update(px+pw/2,py+ph/2,game.getWorldView().getWorldWidth()*T,game.getWorldView().getWorldHeight()*T);
        hud.update(input);
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2=(Graphics2D)g.create();

        camera.applyCamera(g2);

        renderer.paint(g2);

        outline(g2);
        
        g2.dispose();

        hud.paint(g);

    }

    private void outline(Graphics2D g) {
        g.setColor(Color.black);

        int T=Renderer.TILE_SIZE;
        Point tile=getSelectedTile();

        Snapshot snapshot=game.getSnapshot();
        if(Reach.canReach(snapshot.playerX(),snapshot.playerY(),tile.x,tile.y))
            g.drawRect(tile.x*T,tile.y*T,T,T);

    }
    private Point getSelectedTile(){
        Rectangle cam=camera.getCamera();
        int tx=Math.floorDiv(mouse.getX()+cam.x,Renderer.TILE_SIZE);
        int ty=Math.floorDiv(mouse.getY()+cam.y,Renderer.TILE_SIZE);

        return new Point(tx,ty);
    }

}
