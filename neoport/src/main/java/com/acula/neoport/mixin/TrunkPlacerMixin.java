package com.acula.neoport.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(TrunkPlacer.class)
public abstract class TrunkPlacerMixin {
    /** Lets the block below a growing tree keep itself from being turned into dirt. */
    @Inject(method = "setDirtAt", at = @At("HEAD"), cancellable = true)
    private static void neoport$onTreeGrow(LevelSimulatedReader reader, BiConsumer<BlockPos, BlockState> placer, RandomSource random, BlockPos pos, TreeConfiguration config, CallbackInfo ci) {
        if (reader instanceof LevelReader level) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock().onTreeGrow(state, level, placer, random, pos, config)) ci.cancel();
        }
    }
}
