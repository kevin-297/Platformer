package com.platformer.client;

import com.platformer.core.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class Pane extends JPanel {

    private final int FPS=60;
    private final long delta=1_000_000_000/FPS;

    private int inventory=1;

    private final Color BG_COLOR=Color.white;

    private volatile Intent input= Intent.empty();
    private volatile Snapshot snapshot;

    private final Texture texture=new Texture();
    private final Camera camera=new Camera(700,500);

    private final Game game;
    private final Renderer renderer;
    private final HUD hud;

    public final KeyInput keyboard =new KeyInput();
    public final MouseInput mouse=new MouseInput();
    public final FocusInput focus=new FocusInput(List.of(mouse,keyboard));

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

        Point selected=getSelectedTile();

        InputFrame frame=mapper.map();

        final int MAX_SLOTS=3;

        for (Action act : frame.events()) {
            if (act.name().startsWith("SLOT") && act.arg + 1 <= MAX_SLOTS) inventory = act.arg + 1;
            else if(act == Action.NEXT_SLOT || act == Action.PREV_SLOT)inventory = Math.floorMod(inventory - 1 + act.arg, MAX_SLOTS) + 1;
        }

        input=new Intent(
                (frame.isHeld(Action.RIGHT) ? 1f : 0f) - (frame.isHeld(Action.LEFT) ? 1f : 0f),
                frame.isHeld(Action.UP),
                inventory,
                frame.isHeld(Action.PRIMARY),
                frame.isHeld(Action.SECONDARY),
                selected.x,
                selected.y
        );

        game.setIntent(input);

        hud.update(input);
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
        Point tile=getSelectedTile();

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
