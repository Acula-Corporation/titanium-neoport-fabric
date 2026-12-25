package com.acula.neoport.mixin.fluid;

import com.acula.neoport.fluid.ModdedFluidContact;
import com.acula.neoport.neoforge.fluids.FluidType;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
    private LivingEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @ModifyExpressionValue(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInWater()Z", ordinal = 0))
    private boolean neoport$travelInFluid(boolean inWater) {
        return inWater || ModdedFluidContact.of(this).neoport$getFluid() != null && ModdedFluidContact.typeOf(this.level().getFluidState(this.blockPosition())) != null;
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInWater()Z"), slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=jump"), to = @At(value = "CONSTANT", args = "stringValue=travel")))
    private boolean neoport$jumpInFluid(boolean inWater) {
        return inWater || !this.isInLava() && ModdedFluidContact.of(this).neoport$getFluid() != null;
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getFluidHeight(Lnet/minecraft/tags/TagKey;)D", ordinal = 1))
    private double neoport$jumpFluidHeight(double height) {
        return Math.max(height, ModdedFluidContact.of(this).neoport$getFluidHeight());
    }

    @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean neoport$drownInFluid(boolean inWater) {
        return inWater || this.neoport$isDrowning();
    }

    /** Only water can be breathed by water mobs, just like on NeoForge. */
    @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;canBreatheUnderwater()Z"))
    private boolean neoport$breatheUnderFluid(boolean canBreathe) {
        return canBreathe && !this.neoport$isDrowning();
    }

    @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;dismountsUnderwater()Z"))
    private boolean neoport$keepRidingUnderFluid(boolean dismounts) {
        return dismounts && !this.neoport$isDrowning();
    }

    @Unique
    private boolean neoport$isDrowning() {
        FluidType type = ModdedFluidContact.of(this).neoport$getEyeFluid();
        return type != null && type.canDrownIn((LivingEntity) (Object) this);
    }
}
