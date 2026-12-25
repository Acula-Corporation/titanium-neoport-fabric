package com.acula.neoport.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    private ItemStack mainHandItem;
    @Shadow
    private ItemStack offHandItem;

    @Unique
    private int neoport$mainHandSlot;

    /** Items whose components change all the time can opt out of the animation that plays for a new item. */
    @Inject(method = "tick", at = @At("HEAD"))
    private void neoport$skipReequipAnimation(CallbackInfo ci) {
        LocalPlayer player = this.minecraft.player;
        int slot = player.getInventory().selected;
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();
        if (neoport$isSameItem(this.mainHandItem, mainHand, slot != this.neoport$mainHandSlot)) this.mainHandItem = mainHand;
        if (neoport$isSameItem(this.offHandItem, offHand, false)) this.offHandItem = offHand;
        this.neoport$mainHandSlot = slot;
    }

    @Unique
    private static boolean neoport$isSameItem(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return oldStack != newStack && !oldStack.isEmpty() && !newStack.isEmpty()
                && !oldStack.getItem().shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
    }
}
