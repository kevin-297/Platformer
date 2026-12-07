package com.platformer.client.input;

import java.util.List;

public interface InputDevice {
    Device device();
    float value(Control code);
    List<Control> drainPresses();
    void reset();
}
