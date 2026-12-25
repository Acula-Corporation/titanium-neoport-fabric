package com.acula.neoport.neoforge.common.extensions;

import com.acula.neoport.neoforge.fluids.FluidType;
import com.acula.neoport.neoforge.fluids.FluidTypes;
import net.minecraft.world.level.material.Fluid;

public interface IFluidExtension {
    default FluidType getFluidType() {
        return FluidTypes.get((Fluid) this);
    }
}
