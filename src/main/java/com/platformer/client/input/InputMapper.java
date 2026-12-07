package com.platformer.client.input;

import java.util.Map;
import java.util.EnumMap;

import java.util.Set;
import java.util.EnumSet;

import java.util.List;
import java.util.ArrayList;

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
            Action b = e.getValue();
            InputDevice d = byDevice.get(c.device());
            if (d == null) continue;
            if(b.type== Action.Type.HELD) {
                float v = d.value(c);
                if (v > 0.5f)
                    held.add(b);
            }
        }

        for (InputDevice d : devices) {
            for (Control c : d.drainPresses()) {
                Action b = bindings.get(c);
                if (b != null && b.type == Action.Type.EVENT) events.add(b);
            }
        }
        return new InputFrame(Set.copyOf(held), List.copyOf(events));
    }

}
