/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.util;

import net.minecraft.world.item.ItemStack;
import com.acula.neoport.neoforge.fluids.FluidActionResult;
import com.acula.neoport.neoforge.fluids.FluidUtil;
import com.acula.neoport.neoforge.fluids.capability.IFluidHandler;

import javax.annotation.Nonnull;

/**
 * This class exists because @{@link FluidUtil}'s tryEmptyContainer doesn't work properly
 */
public class TitaniumFluidUtil {

    @Nonnull
    public static FluidActionResult tryEmptyContainer(@Nonnull ItemStack container, IFluidHandler fluidDestination, int maxAmount, boolean doDrain) {
        ItemStack containerCopy = container.copyWithCount(1);
        return FluidUtil.tryEmptyContainer(containerCopy, fluidDestination, maxAmount, null, doDrain);
    }

}
