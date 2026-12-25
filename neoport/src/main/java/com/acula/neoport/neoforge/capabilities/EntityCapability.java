package com.acula.neoport.neoforge.capabilities;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/** Something an entity can offer. */
public final class EntityCapability<T, C> {
    private final ResourceLocation name;
    private final Class<T> typeClass;
    private final ICapabilityProvider<Entity, C, T> provider;

    EntityCapability(ResourceLocation name, Class<T> typeClass, ICapabilityProvider<Entity, C, T> provider) {
        this.name = name;
        this.typeClass = typeClass;
        this.provider = provider;
    }

    public ResourceLocation name() {
        return this.name;
    }

    public Class<T> typeClass() {
        return this.typeClass;
    }

    @Nullable
    public T getCapability(Entity entity, C context) {
        return this.provider.getCapability(entity, context);
    }
}
