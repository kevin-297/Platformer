package com.platformer.client;

import java.util.List;

public interface InputDevice {
    Device device();
    float value(Control code);
    List<Control> drainPresses();
    void reset();
}
