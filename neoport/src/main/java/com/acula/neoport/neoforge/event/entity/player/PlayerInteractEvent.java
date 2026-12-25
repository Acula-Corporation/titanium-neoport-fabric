package com.acula.neoport.neoforge.event.entity.player;

import com.acula.neoport.bus.api.CancellableEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class PlayerInteractEvent {
    private PlayerInteractEvent() {}

    /** Fired when a player uses an entity, before the entity or the held item reacts. */
    public static class EntityInteract extends CancellableEvent {
        private final Player player;
        private final InteractionHand hand;
        private final Entity target;
        private InteractionResult cancellationResult = InteractionResult.PASS;

        public EntityInteract(Player player, InteractionHand hand, Entity target) {
            this.player = player;
            this.hand = hand;
            this.target = target;
        }

        public Player getEntity() {
            return this.player;
        }

        public Level getLevel() {
            return this.player.level();
        }

        public InteractionHand getHand() {
            return this.hand;
        }

        public ItemStack getItemStack() {
            return this.player.getItemInHand(this.hand);
        }

        public Entity getTarget() {
            return this.target;
        }

        public InteractionResult getCancellationResult() {
            return this.cancellationResult;
        }

        public void setCancellationResult(InteractionResult result) {
            this.cancellationResult = result;
        }
    }
}
