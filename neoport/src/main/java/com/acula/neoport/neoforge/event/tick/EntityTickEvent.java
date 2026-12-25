package com.acula.neoport.neoforge.event.tick;

import com.acula.neoport.bus.api.CancellableEvent;
import net.minecraft.world.entity.Entity;

public abstract class EntityTickEvent {
    private EntityTickEvent() {}

    /** Cancel it to skip the tick of the entity. */
    public static class Pre extends CancellableEvent {
        private final Entity entity;

        public Pre(Entity entity) {
            this.entity = entity;
        }

        public Entity getEntity() {
            return this.entity;
        }
    }
}
