package com.acula.neoport.neoforge.common.extensions;

import com.acula.neoport.neoforge.common.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.phys.HitResult;

import java.util.function.BiConsumer;

/** Block methods that NeoForge adds. The mixins in this mod call them where NeoForge does. */
public interface IBlockExtension {
    /** The stack that the pick block key gives, which can depend on the part of the block that is looked at. */
    default ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        return ((Block) this).getCloneItemStack(level, pos, state);
    }

    /** Whether a plant can stay on this block. {@link TriState#DEFAULT} leaves it to the plant. */
    default TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) {
        return TriState.DEFAULT;
    }

    /** Called when a tree grows on this block. Returning true keeps the block instead of turning it into dirt. */
    default boolean onTreeGrow(BlockState state, LevelReader level, BiConsumer<BlockPos, BlockState> placeFunction, RandomSource randomSource, BlockPos pos, TreeConfiguration config) {
        return false;
    }
}
