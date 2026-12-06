package com.platformer.client;

import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class MouseInput extends MouseAdapter implements InputDevice  {

    public static final int MOUSE_UP=100,MOUSE_DOWN=101;

    private final Set<Integer> down= ConcurrentHashMap.newKeySet();
    private final Queue<Control> pressed=new ConcurrentLinkedQueue<>();

    private volatile int x,y;

    public int getX() {return x;}
    public int getY() {return y;}

    @Override public void mouseMoved(MouseEvent e) {x=e.getX();y=e.getY();}
    @Override public void mouseDragged(MouseEvent e) {mouseMoved(e);}

    @Override public void mousePressed(MouseEvent e) {
        mouseMoved(e);
        if(down.add(e.getButton()))
            pressed.add(Control.mouse(e.getButton()));
    }
    @Override public void mouseReleased(MouseEvent e) {
        mouseMoved(e);
        down.remove(e.getButton());
    }

    @Override public void mouseWheelMoved(MouseWheelEvent e) {
        int n = e.getWheelRotation();
        if (n == 0) return;
        int code = n < 0 ? MOUSE_UP : MOUSE_DOWN;

        for (int i = 0; i < Math.abs(n); i++)
            pressed.add(Control.mouse(code));
    }

    @Override
    public Device device() {
        return Device.MOUSE;
    }
    @Override public float value(Control control) {
        if(control.device().equals(Device.MOUSE))
            return down.contains(control.code())?1f:0f;
        else
            return 0f;
    }
    @Override public List<Control> drainPresses() {
        List<Control> out=new ArrayList<>();

        Control control;
        while((control=pressed.poll())!=null)
            out.add(control);

        return out;
    }
    @Override public void reset() {
        pressed.clear();
        down.clear();
    }
}
