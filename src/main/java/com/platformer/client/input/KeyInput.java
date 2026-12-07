package com.platformer.client.input;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class KeyInput implements KeyListener,InputDevice {

    private final Set<Integer> down= ConcurrentHashMap.newKeySet();
    private final Queue<Control> pressed=new ConcurrentLinkedQueue<>();

    @Override public void keyPressed(KeyEvent e) {
        if(down.add(e.getKeyCode())){
            pressed.add(Control.keyboard(e.getKeyCode()));
        }
    }
    @Override public void keyReleased(KeyEvent e) {
        down.remove(e.getKeyCode());
    }

    //Unused
    public void keyTyped(KeyEvent e) {}

    @Override public Device device() {
        return Device.KEYBOARD;
    }
    @Override public float value(Control control) {
        if(control.device().equals(Device.KEYBOARD))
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
        down.clear();
        pressed.clear();
    }
}
