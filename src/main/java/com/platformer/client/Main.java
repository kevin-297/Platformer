package com.platformer.client;

import com.platformer.core.connection.ClientController;
import com.platformer.core.Game;
import com.platformer.core.entity.EntityLoader;
import com.platformer.core.entity.EntityRegistry;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main extends JFrame {

    private final EntityRegistry eRegistry=loadTypes();
    private final ClientController controller=new ClientController();
    private final Game game=new Game(controller,eRegistry);
    private final Pane pane=new Pane(game,controller,eRegistry);

    public Main(){
        game.start();

        initClient();

    }

    private EntityRegistry loadTypes(){
        EntityRegistry registry=new EntityRegistry();
        new EntityLoader(registry).loadVanilla();
        return registry;
    }
    private void initClient(){
        add(pane);
        setResizable(false);
        pack();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            Main m = new Main();
            m.setVisible(true);
            m.pane.requestFocusInWindow();
        });
    }

}
