package com.acula.neoport.neoforge.network.handling;

import net.minecraft.world.entity.player.Player;

/** Messages are already handled on the main thread, so enqueued work runs immediately. */
public record IPayloadContext(Player player) {
    public void enqueueWork(Runnable work) {
        work.run();
    }
}
