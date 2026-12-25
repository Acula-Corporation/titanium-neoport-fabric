package com.acula.neoport;

import com.acula.neoport.fml.FabricModLoading;
import net.fabricmc.api.DedicatedServerModInitializer;

public class NeoPortServer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        FabricModLoading.commonSetup();
    }
}
