package com.platformer.client;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.*;

public class InputMapper {

    private final List<InputDevice> devices;
    private final Map<Device, InputDevice> byDevice = new EnumMap<>(Device.class);
    private final Bindings bindings;

    public InputMapper(List<InputDevice> devices, Bindings bindings) {
        this.devices = List.copyOf(devices);
        this.bindings = bindings;
        for (InputDevice d : devices) byDevice.put(d.device(), d);
    }

    public InputFrame map() {
        Set<Action> held = EnumSet.noneOf(Action.class);
        List<Action> events = new ArrayList<>();

        for (var e : bindings.getAll().entrySet()) {
            Control c = e.getKey();
            Binding b = e.getValue();
            InputDevice d = byDevice.get(c.device());
            if (d == null) continue;
            float v = d.value(c);
            switch (b.action().type) {
                case HELD  -> { if (v > 0.5f) held.add(b.action()); }
                case EVENT -> { }
            }
        }

        for (InputDevice d : devices) {
            for (Control c : d.drainPresses()) {
                Binding b = bindings.get(c);
                if (b != null && b.action().type == Action.Type.EVENT) events.add(b.action());
            }
        }
        return new InputFrame(Set.copyOf(held), List.copyOf(events));
    }

}
