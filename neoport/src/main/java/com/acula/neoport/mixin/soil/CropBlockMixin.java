package com.acula.neoport.mixin.soil;

import com.acula.neoport.neoforge.common.Soil;
import com.acula.neoport.neoforge.common.util.TriState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CropBlock.class)
public abstract class CropBlockMixin {
    /** Soil that takes the plant also makes up for missing light. */
    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void neoport$askSoil(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        TriState decision = Soil.canSustainPlant(level, pos.below(), Direction.UP, state);
        if (!decision.isDefault()) cir.setReturnValue(decision.isTrue());
    }

    @WrapOperation(method = "getGrowthSpeed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z", ordinal = 0))
    private static boolean neoport$growOnSoil(BlockState soil, Block farmland, Operation<Boolean> original, Block crop, BlockGetter level, BlockPos pos, @Local(ordinal = 0) int x, @Local(ordinal = 1) int z) {
        TriState decision = Soil.canSustainPlant(level, pos.offset(x, -1, z), Direction.UP, crop.defaultBlockState());
        return decision.isDefault() ? original.call(soil, farmland) : decision.isTrue();
    }

    @WrapOperation(method = "getGrowthSpeed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
    private static Comparable<?> neoport$moistureOfSoil(BlockState soil, Property<?> moisture, Operation<Comparable<?>> original) {
        return soil.hasProperty(moisture) ? original.call(soil, moisture) : Integer.valueOf(0);
    }
}
