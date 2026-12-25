package com.acula.neoport.mixin.soil;

import com.acula.neoport.neoforge.common.Soil;
import com.acula.neoport.neoforge.common.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PitcherCropBlock.class)
public abstract class PitcherCropBlockMixin {
    /** Soil that takes the plant also makes up for missing light. */
    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void neoport$askSoil(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        TriState decision = Soil.canSustainPlant(level, pos.below(), Direction.UP, state);
        if (decision.isTrue() && state.getValue(PitcherCropBlock.HALF) == DoubleBlockHalf.LOWER) cir.setReturnValue(true);
    }
}
