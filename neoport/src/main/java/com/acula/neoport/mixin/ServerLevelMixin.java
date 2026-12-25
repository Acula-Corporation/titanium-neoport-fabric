package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.NeoForge;
import com.acula.neoport.neoforge.common.util.DropCapture;
import com.acula.neoport.neoforge.event.tick.EntityTickEvent;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @WrapWithCondition(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
    private boolean neoport$onEntityTick(Entity entity) {
        return !NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity)).isCanceled();
    }

    @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
    private void neoport$captureDrop(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        List<ItemEntity> captured = DropCapture.current();
        if (captured != null && entity instanceof ItemEntity item) {
            captured.add(item);
            cir.setReturnValue(true);
        }
    }
}
