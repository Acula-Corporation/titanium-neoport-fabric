package com.acula.neoport.neoforge.common.extensions;

import com.acula.neoport.neoforge.capabilities.BlockCapability;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public interface ILevelExtension {
    @Nullable
    default <T, C> T getCapability(BlockCapability<T, C> cap, BlockPos pos, C context) {
        return cap.getCapability((Level) this, pos, context);
    }

    @Nullable
    default <T, C> T getCapability(BlockCapability<T, C> cap, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity, C context) {
        return cap.getCapability((Level) this, pos, context);
    }

    @Nullable
    default <T> T getCapability(BlockCapability<T, Void> cap, BlockPos pos) {
        return cap.getCapability((Level) this, pos, null);
    }

    /** Capabilities are looked up again every time, so nothing has to be invalidated. */
    default void invalidateCapabilities(BlockPos pos) {}
}
