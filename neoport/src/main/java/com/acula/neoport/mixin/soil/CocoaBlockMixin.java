package com.acula.neoport.mixin.soil;

import com.acula.neoport.neoforge.common.Soil;
import com.acula.neoport.neoforge.common.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CocoaBlock.class)
public abstract class CocoaBlockMixin {
    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void neoport$askSoil(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        Direction facing = state.getValue(CocoaBlock.FACING);
        BlockPos log = pos.relative(facing);
        TriState decision = Soil.canSustainPlant(level, log, facing.getOpposite(), state);
        if (!decision.isDefault()) cir.setReturnValue(decision.isTrue());
    }
}
