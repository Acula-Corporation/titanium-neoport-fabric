package com.acula.neoport.neoforge.client.event;

import com.acula.neoport.bus.api.Event;

public abstract class ClientTickEvent extends Event {
    public static class Post extends ClientTickEvent {
    }
}
