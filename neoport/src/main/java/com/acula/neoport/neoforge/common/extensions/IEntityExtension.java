package com.acula.neoport.neoforge.common.extensions;

import com.acula.neoport.neoforge.capabilities.EntityCapability;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public interface IEntityExtension {
    @Nullable
    default <T, C> T getCapability(EntityCapability<T, C> capability, C context) {
        return capability.getCapability((Entity) this, context);
    }

    @Nullable
    default <T> T getCapability(EntityCapability<T, Void> capability) {
        return capability.getCapability((Entity) this, null);
    }

    /** Data that is saved with the entity. */
    default CompoundTag getPersistentData() {
        throw new AssertionError("Implemented by a mixin");
    }
}
