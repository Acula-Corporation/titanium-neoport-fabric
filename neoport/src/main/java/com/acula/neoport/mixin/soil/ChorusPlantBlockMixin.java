package com.acula.neoport.mixin.soil;

import com.acula.neoport.neoforge.common.Soil;
import com.acula.neoport.neoforge.common.util.TriState;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.ChorusPlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChorusPlantBlock.class)
public abstract class ChorusPlantBlockMixin {
    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void neoport$askSoil(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        TriState decision = Soil.canSustainPlant(level, pos.below(), Direction.UP, state);
        if (!decision.isDefault()) cir.setReturnValue(decision.isTrue());
    }

    @ModifyReturnValue(method = "getStateWithConnections", at = @At("RETURN"))
    private static BlockState neoport$connectToSoil(BlockState original, BlockGetter level, BlockPos pos, BlockState state) {
        boolean soil = Soil.canSustainPlant(level, pos.below(), Direction.UP, state).isTrue();
        return soil ? original.trySetValue(BlockStateProperties.DOWN, true) : original;
    }

    @ModifyReturnValue(method = "updateShape", at = @At(value = "RETURN", ordinal = 1))
    private BlockState neoport$keepSoilConnection(BlockState original, BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction != Direction.DOWN) return original;
        TriState decision = Soil.canSustainPlant(level, neighborPos, Direction.UP, state);
        return decision.isDefault() ? original : original.setValue(BlockStateProperties.DOWN, decision.isTrue());
    }
}
