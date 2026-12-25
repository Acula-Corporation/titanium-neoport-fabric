package com.acula.neoport.fml.loading;

import net.fabricmc.loader.api.FabricLoader;

public final class FMLLoader {
    private FMLLoader() {}

    public static boolean isProduction() {
        return !FabricLoader.getInstance().isDevelopmentEnvironment();
    }
}
