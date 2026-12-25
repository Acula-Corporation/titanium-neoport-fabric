package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.extensions.IFluidStateExtension;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FluidState.class)
public abstract class FluidStateMixin implements IFluidStateExtension {
}
