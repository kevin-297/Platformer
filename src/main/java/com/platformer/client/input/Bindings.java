package com.platformer.client.input;

import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Bindings {

    private final Map<Control,Action> map=new ConcurrentHashMap<>();

    public Bindings(){
        initDefaultBindings();
    }
    private void initDefaultBindings() {
        bind(new Control(Device.MOUSE,MouseEvent.BUTTON1),Action.PRIMARY);
        bind(new Control(Device.MOUSE,MouseEvent.BUTTON3),Action.SECONDARY);

        bind(new Control(Device.KEYBOARD,KeyEvent.VK_D),Action.RIGHT);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_RIGHT),Action.RIGHT);

        bind(new Control(Device.KEYBOARD,KeyEvent.VK_A),Action.LEFT);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_LEFT),Action.LEFT);

        bind(new Control(Device.KEYBOARD,KeyEvent.VK_SPACE),Action.UP);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_W),Action.UP);

        bind(new Control(Device.KEYBOARD,KeyEvent.VK_SHIFT),Action.DOWN);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_S),Action.DOWN);


        bind(new Control(Device.MOUSE,Control.MOUSE_UP),Action.NEXT_SLOT);
        bind(new Control(Device.MOUSE,Control.MOUSE_DOWN),Action.PREV_SLOT);

        bind(new Control(Device.KEYBOARD,KeyEvent.VK_1),Action.SLOT1);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_2),Action.SLOT2);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_3),Action.SLOT3);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_4),Action.SLOT4);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_5),Action.SLOT5);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_6),Action.SLOT6);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_7),Action.SLOT7);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_8),Action.SLOT8);
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_9),Action.SLOT9);

    }

    public Action get(Control control){
        return map.get(control);
    }
    public Map<Control,Action> getAll(){
        return Collections.unmodifiableMap(map);
    }
    public List<Control> ofAction(Action act){
        List<Control> out=new ArrayList<>();
        for(var e:map.entrySet()){
            if(e.getValue().equals(act)){
                out.add(e.getKey());
            }
        }
        return out;
    }

    public Action bind(Control c,Action a){
        return map.put(c, a);
    }
    public Action unbind(Control c){
        return map.remove(c);
    }

}
