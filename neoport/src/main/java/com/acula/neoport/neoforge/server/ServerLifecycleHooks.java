package com.acula.neoport.neoforge.server;

import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

public class ServerLifecycleHooks {
    @Nullable
    private static volatile MinecraftServer currentServer;

    private ServerLifecycleHooks() {}

    /** The server that runs in this game, if any. */
    @Nullable
    public static MinecraftServer getCurrentServer() {
        return currentServer;
    }

    public static void setCurrentServer(@Nullable MinecraftServer server) {
        currentServer = server;
    }
}
