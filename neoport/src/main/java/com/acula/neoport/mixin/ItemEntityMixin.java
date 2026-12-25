package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.NeoForge;
import com.acula.neoport.neoforge.common.util.TriState;
import com.acula.neoport.neoforge.event.entity.player.ItemEntityPickupEvent;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Inject(method = "playerTouch", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/item/ItemEntity;pickupDelay:I", opcode = Opcodes.GETFIELD), cancellable = true)
    private void neoport$onPickup(Player player, CallbackInfo ci, @Share("forced") LocalBooleanRef forced) {
        TriState result = NeoForge.EVENT_BUS.post(new ItemEntityPickupEvent.Pre(player, (ItemEntity) (Object) this)).canPickup();
        if (result.isFalse()) ci.cancel();
        forced.set(result.isTrue());
    }

    @ModifyExpressionValue(method = "playerTouch", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/item/ItemEntity;pickupDelay:I", opcode = Opcodes.GETFIELD))
    private int neoport$ignoreDelay(int delay, @Share("forced") LocalBooleanRef forced) {
        return forced.get() ? 0 : delay;
    }
}
