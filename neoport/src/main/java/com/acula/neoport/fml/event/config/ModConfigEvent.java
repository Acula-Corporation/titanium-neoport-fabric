package com.acula.neoport.fml.event.config;

import com.acula.neoport.bus.api.Event;
import net.neoforged.fml.config.ModConfig;

public abstract class ModConfigEvent extends Event {
    private final ModConfig config;

    protected ModConfigEvent(ModConfig config) {
        this.config = config;
    }

    public ModConfig getConfig() {
        return this.config;
    }

    public static class Loading extends ModConfigEvent {
        public Loading(ModConfig config) {
            super(config);
        }
    }

    public static class Reloading extends ModConfigEvent {
        public Reloading(ModConfig config) {
            super(config);
        }
    }
}
