package com.platformer.client;

import com.platformer.core.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class Pane extends JPanel {

    private final int FPS=60;
    private final long delta=1_000_000_000/FPS;

    private final Color BG_COLOR=Color.white;

    private volatile Snapshot snapshot;

    private final Texture texture=new Texture();
    private final Camera camera=new Camera(700,500);

    private final Game game;
    private final Renderer renderer;
    private final HUD hud;

    public final KeyInput keyboard =new KeyInput();
    public final MouseInput mouse=new MouseInput();
    public final FocusInput focus=new FocusInput(List.of(mouse,keyboard));

    public final SelectionHandler selection=new SelectionHandler(mouse,camera);
    public final ClientMessageFactory messageFactory=new ClientMessageFactory(selection);

    public final Bindings bindings=new Bindings();
    public final InputMapper mapper=new InputMapper(List.of(mouse,keyboard),bindings);

    public Pane(Game game){
        this.game=game;
        this.renderer=new Renderer(camera,texture,game.getWorldView());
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

        InputFrame frame=mapper.map();
        ClientMessage message=messageFactory.create(frame);

        Intent intent=message.intent();

        game.setIntent(intent);

        hud.update(intent);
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

        int T=Renderer.TILE_SIZE;
        Point tile=selection.getSelectedTile();

        if(Reach.canReach(snapshot.playerX(),snapshot.playerY(),tile.x,tile.y))
            g.drawRect(tile.x*T,tile.y*T,T,T);

    }

}
