package com.acula.neoport.neoforge.common.extensions;

import com.acula.neoport.neoforge.fluids.FluidType;
import net.minecraft.world.level.material.FluidState;

public interface IFluidStateExtension {
    default FluidType getFluidType() {
        return ((FluidState) this).getType().getFluidType();
    }
}
