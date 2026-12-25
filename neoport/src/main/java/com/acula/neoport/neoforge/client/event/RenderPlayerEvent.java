package com.acula.neoport.neoforge.client.event;

import com.acula.neoport.bus.api.Event;
import net.minecraft.world.entity.player.Player;

public abstract class RenderPlayerEvent {
    private RenderPlayerEvent() {}

    public static class Pre extends Event {
        private final Player player;

        public Pre(Player player) {
            this.player = player;
        }

        public Player getEntity() {
            return this.player;
        }
    }
}
