package com.acula.neoport.mixin.client;

import com.acula.neoport.neoforge.common.NeoForge;
import com.acula.neoport.neoforge.event.tick.EntityTickEvent;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @WrapWithCondition(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
    private boolean neoport$onEntityTick(Entity entity) {
        return !NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity)).isCanceled();
    }
}
