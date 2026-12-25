package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.extensions.IFluidExtension;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Fluid.class)
public abstract class FluidMixin implements IFluidExtension {
}
