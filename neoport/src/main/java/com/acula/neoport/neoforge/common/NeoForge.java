package com.acula.neoport.neoforge.common;

import com.acula.neoport.bus.EventBus;
import com.acula.neoport.bus.api.IEventBus;

public class NeoForge {
    /** The bus for events that happen while the game runs. */
    public static final IEventBus EVENT_BUS = new EventBus();

    private NeoForge() {}
}
