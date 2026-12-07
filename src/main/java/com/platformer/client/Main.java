package com.platformer.client;

import com.platformer.core.connection.ClientController;
import com.platformer.core.Game;
import com.platformer.core.world.World;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main extends JFrame {

    private final ClientController controller=new ClientController();
    private final Game game=new Game(World.fromSeed(123,700,500),controller);
    private final Pane pane=new Pane(game,controller);

    public Main(){
        game.start();

        initClient();

    }
    private void initClient(){
        add(pane);
        setResizable(false);
        pack();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            Main m = new Main();
            m.setVisible(true);
            m.pane.requestFocusInWindow();
        });
    }

}
