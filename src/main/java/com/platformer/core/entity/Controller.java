package com.platformer.core.entity;

import com.platformer.core.connection.ClientMessage;

public interface Controller {

    ClientMessage poll(Entity entity);

}
