package com.acula.neoport.neoforge.event;

import com.acula.neoport.bus.api.Event;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/** Fired when data packs are sent to a joining player, or once without a player when they are reloaded for everyone. */
public class OnDatapackSyncEvent extends Event {
    @Nullable
    private final ServerPlayer player;

    public OnDatapackSyncEvent(@Nullable ServerPlayer player) {
        this.player = player;
    }

    @Nullable
    public ServerPlayer getPlayer() {
        return this.player;
    }
}
