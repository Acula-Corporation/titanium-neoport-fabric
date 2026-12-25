package com.acula.neoport;

import com.acula.neoport.neoforge.common.NeoForgeMod;
import com.acula.neoport.neoforge.registries.NeoForgeRegistries;
import net.fabricmc.api.ModInitializer;

public class NeoPort implements ModInitializer {
    @Override
    public void onInitialize() {
        NeoForgeRegistries.init();
        NeoForgeMod.init();
        FabricEvents.init();
    }
}
