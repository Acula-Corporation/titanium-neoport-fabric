package com.acula.neoport.neoforge.event.entity;

import com.acula.neoport.bus.api.CancellableEvent;
import net.minecraft.world.entity.Entity;

/** Fired when an entity starts riding another one. */
public class EntityMountEvent extends CancellableEvent {
    private final Entity mounting;
    private final Entity beingMounted;

    public EntityMountEvent(Entity mounting, Entity beingMounted) {
        this.mounting = mounting;
        this.beingMounted = beingMounted;
    }

    public Entity getEntityMounting() {
        return this.mounting;
    }

    public Entity getEntityBeingMounted() {
        return this.beingMounted;
    }
}
