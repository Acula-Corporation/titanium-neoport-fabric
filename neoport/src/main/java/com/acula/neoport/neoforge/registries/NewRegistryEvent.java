package com.acula.neoport.neoforge.registries;

import com.acula.neoport.bus.api.Event;
import net.minecraft.core.Registry;

public class NewRegistryEvent extends Event {
    public <T> Registry<T> create(RegistryBuilder<T> builder) {
        return builder.create();
    }
}
