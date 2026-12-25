package com.acula.neoport.neoforge.event.tick;

import com.acula.neoport.bus.api.Event;
import net.minecraft.world.entity.player.Player;

public abstract class PlayerTickEvent extends Event {
    private final Player player;

    protected PlayerTickEvent(Player player) {
        this.player = player;
    }

    public Player getEntity() {
        return this.player;
    }

    public static class Post extends PlayerTickEvent {
        public Post(Player player) {
            super(player);
        }
    }
}
