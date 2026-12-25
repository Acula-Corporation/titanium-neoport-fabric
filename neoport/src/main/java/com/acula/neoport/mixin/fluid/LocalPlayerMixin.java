package com.acula.neoport.mixin.fluid;

import com.acula.neoport.fluid.ModdedFluidContact;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isInWater()Z"))
    private boolean neoport$swimInFluid(boolean inWater) {
        return inWater || ModdedFluidContact.of((LocalPlayer) (Object) this).neoport$isInSwimmableFluid();
    }

    @ModifyExpressionValue(method = {"aiStep", "hasEnoughImpulseToStartSprinting"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUnderWater()Z"))
    private boolean neoport$diveInFluid(boolean underWater) {
        return underWater || ModdedFluidContact.of((LocalPlayer) (Object) this).neoport$areEyesInSwimmableFluid();
    }
}
