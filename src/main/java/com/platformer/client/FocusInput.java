package com.platformer.client;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;

public class FocusInput extends FocusAdapter {

    private final List<InputDevice> devices;

    public FocusInput(List<InputDevice> devices){
        this.devices=devices;
    }

    @Override public void focusLost(FocusEvent e) {
        for(InputDevice device:devices)
            device.reset();
    }
}
