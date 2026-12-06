package com.platformer.client;

import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Bindings {

    private final Map<Control,Binding> map=new ConcurrentHashMap<>();

    public Bindings(){
        initDefaultBindings();
    }
    public void initDefaultBindings() {
        bind(new Control(Device.MOUSE,MouseEvent.BUTTON1),new Binding(Action.PRIMARY));
        bind(new Control(Device.MOUSE,MouseEvent.BUTTON3),new Binding(Action.SECONDARY));

        bind(new Control(Device.KEYBOARD,KeyEvent.VK_D),new Binding(Action.RIGHT));
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_RIGHT),new Binding(Action.RIGHT));

        bind(new Control(Device.KEYBOARD,KeyEvent.VK_A),new Binding(Action.LEFT));
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_LEFT),new Binding(Action.LEFT));

        bind(new Control(Device.KEYBOARD,KeyEvent.VK_SPACE),new Binding(Action.UP));

        bind(new Control(Device.MOUSE,MouseInput.MOUSE_UP),new Binding(Action.NEXT_SLOT));
        bind(new Control(Device.MOUSE,MouseInput.MOUSE_DOWN),new Binding(Action.PREV_SLOT));

        bind(new Control(Device.KEYBOARD,KeyEvent.VK_1),new Binding(Action.SLOT1));
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_2),new Binding(Action.SLOT2));
        bind(new Control(Device.KEYBOARD,KeyEvent.VK_3),new Binding(Action.SLOT3));
    }

    public Binding get(Control control){
        return map.get(control);
    }
    public Map<Control,Binding> getAll(){
        return Collections.unmodifiableMap(map);
    }
    public List<Control> ofAction(Action act){
        List<Control> out=new ArrayList<>();
        for(var e:map.entrySet()){
            if(e.getValue().action().equals(act)){
                out.add(e.getKey());
            }
        }
        return out;
    }

    public Binding bind(Control c,Binding b){
        return map.put(c, b);
    }
    public Binding unbind(Control c){
        return map.remove(c);
    }

}
