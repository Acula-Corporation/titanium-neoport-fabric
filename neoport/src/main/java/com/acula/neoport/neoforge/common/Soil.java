package com.acula.neoport.neoforge.common;

import com.acula.neoport.neoforge.common.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class Soil {
    private Soil() {}

    /** Asks the block at the position whether the plant may grow on the given side of it. */
    public static TriState canSustainPlant(BlockGetter level, BlockPos soilPos, Direction facing, BlockState plant) {
        BlockState soil = level.getBlockState(soilPos);
        return soil.getBlock().canSustainPlant(soil, level, soilPos, facing, plant);
    }
}
