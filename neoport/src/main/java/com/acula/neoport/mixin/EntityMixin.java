package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.NeoForge;
import com.acula.neoport.neoforge.common.extensions.IEntityExtension;
import com.acula.neoport.neoforge.event.entity.EntityMountEvent;
import com.acula.neoport.neoforge.event.tick.EntityTickEvent;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin implements IEntityExtension {
    @Unique
    private static final String neoport$DATA_KEY = "NeoForgeData";

    @Unique
    private CompoundTag neoport$persistentData;

    @Override
    public CompoundTag getPersistentData() {
        if (this.neoport$persistentData == null) this.neoport$persistentData = new CompoundTag();
        return this.neoport$persistentData;
    }

    @Inject(method = "saveWithoutId", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"))
    private void neoport$saveData(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (this.neoport$persistentData != null && !this.neoport$persistentData.isEmpty()) {
            tag.put(neoport$DATA_KEY, this.neoport$persistentData.copy());
        }
    }

    @Inject(method = "load", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"))
    private void neoport$loadData(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains(neoport$DATA_KEY, Tag.TAG_COMPOUND)) this.neoport$persistentData = tag.getCompound(neoport$DATA_KEY);
    }

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/Entity;vehicle:Lnet/minecraft/world/entity/Entity;", ordinal = 0), cancellable = true)
    private void neoport$onMount(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> cir) {
        if (NeoForge.EVENT_BUS.post(new EntityMountEvent((Entity) (Object) this, vehicle)).isCanceled()) cir.setReturnValue(false);
    }

    @WrapWithCondition(method = "rideTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
    private boolean neoport$onPassengerTick(Entity entity) {
        return !NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity)).isCanceled();
    }
}
