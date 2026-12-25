package com.acula.neoport.neoforge.event.entity.player;

import com.acula.neoport.bus.api.CancellableEvent;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;

public abstract class PlayerXpEvent {
    private PlayerXpEvent() {}

    /** Fired after the player touched the orb, before its experience is granted. */
    public static class PickupXp extends CancellableEvent {
        private final Player player;
        private final ExperienceOrb orb;

        public PickupXp(Player player, ExperienceOrb orb) {
            this.player = player;
            this.orb = orb;
        }

        public Player getEntity() {
            return this.player;
        }

        public ExperienceOrb getOrb() {
            return this.orb;
        }
    }
}
