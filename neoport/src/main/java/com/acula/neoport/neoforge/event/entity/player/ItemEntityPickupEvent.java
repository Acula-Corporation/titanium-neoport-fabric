package com.acula.neoport.neoforge.event.entity.player;

import com.acula.neoport.bus.api.Event;
import com.acula.neoport.neoforge.common.util.TriState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

public abstract class ItemEntityPickupEvent {
    private ItemEntityPickupEvent() {}

    /** Fired whenever a player touches an item entity, even while its pickup delay is running. */
    public static class Pre extends Event {
        private final Player player;
        private final ItemEntity itemEntity;
        private TriState canPickup = TriState.DEFAULT;

        public Pre(Player player, ItemEntity itemEntity) {
            this.player = player;
            this.itemEntity = itemEntity;
        }

        public Player getPlayer() {
            return this.player;
        }

        public ItemEntity getItemEntity() {
            return this.itemEntity;
        }

        /** TRUE ignores the pickup delay and the target of the item, FALSE denies the pickup. */
        public void setCanPickup(TriState state) {
            this.canPickup = state;
        }

        public TriState canPickup() {
            return this.canPickup;
        }
    }
}
