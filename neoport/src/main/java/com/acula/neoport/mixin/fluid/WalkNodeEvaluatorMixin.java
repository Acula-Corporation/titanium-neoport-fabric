package com.acula.neoport.mixin.fluid;

import com.acula.neoport.fluid.ModdedFluidContact;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin {
    /** Mobs treat modded fluids as water when they look for a path. */
    @ModifyReturnValue(method = "getPathTypeFromState", at = @At("RETURN"))
    private static PathType neoport$fluidPathType(PathType type, @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos) {
        if (type != PathType.OPEN && type != PathType.BLOCKED) return type;
        return ModdedFluidContact.typeOf(level.getFluidState(pos)) != null ? PathType.WATER : type;
    }
}
