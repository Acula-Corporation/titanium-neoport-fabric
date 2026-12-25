package com.acula.neoport.fluid;

import com.acula.neoport.neoforge.fluids.FluidType;
import com.acula.neoport.neoforge.registries.NeoForgeRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

/**
 * What an entity knows about the fluids with a registered {@link FluidType} it touches. Vanilla only moves entities in
 * fluids tagged as water or lava, NeoForge does it for every fluid type.
 */
public interface ModdedFluidContact {
    /** Returns the type of the deepest modded fluid the entity is in, or {@code null}. */
    @Nullable
    FluidType neoport$getFluid();

    /** Returns how deep the entity is in {@link #neoport$getFluid()}. */
    double neoport$getFluidHeight();

    /** Returns the type of the modded fluid at the entity's eyes, or {@code null}. */
    @Nullable
    FluidType neoport$getEyeFluid();

    /** Returns whether the entity is in a modded fluid it can swim in. */
    default boolean neoport$isInSwimmableFluid() {
        FluidType type = this.neoport$getFluid();
        return type != null && type.canSwim((Entity) this);
    }

    /** Returns whether the entity's eyes are in a modded fluid it can swim in. */
    default boolean neoport$areEyesInSwimmableFluid() {
        FluidType type = this.neoport$getEyeFluid();
        return type != null && type.canSwim((Entity) this);
    }

    static ModdedFluidContact of(Entity entity) {
        return (ModdedFluidContact) entity;
    }

    /** Returns the type of a fluid whose physics vanilla does not handle, or {@code null} for all other fluids. */
    @Nullable
    static FluidType typeOf(FluidState state) {
        if (state.isEmpty() || state.is(FluidTags.WATER) || state.is(FluidTags.LAVA)) return null;
        FluidType type = state.getType().getFluidType();
        return NeoForgeRegistries.FLUID_TYPES.getKey(type) == null ? null : type;
    }
}
