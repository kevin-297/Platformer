package com.platformer.client;

import com.platformer.core.Game;
import com.platformer.core.World;

import javax.swing.*;

public class Main extends JFrame {

    private Game game=new Game(World.fromSeed(123,700,500));
    private Pane pane=new Pane(game);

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
