package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.extensions.IItemStackExtension;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements IItemStackExtension {
    @WrapOperation(method = {
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V",
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;getDefaultAttributeModifiers()Lnet/minecraft/world/item/component/ItemAttributeModifiers;"))
    private ItemAttributeModifiers neoport$modifiersOfStack(Item item, Operation<ItemAttributeModifiers> original) {
        return item.getDefaultAttributeModifiers((ItemStack) (Object) this);
    }

    /** Vanilla compares the holder itself, which never matches a {@link com.acula.neoport.neoforge.registries.DeferredHolder}. */
    @ModifyReturnValue(method = "is(Lnet/minecraft/core/Holder;)Z", at = @At("RETURN"))
    private boolean neoport$isHeldItem(boolean original, Holder<Item> holder) {
        return original || ((ItemStack) (Object) this).getItem() == holder.value();
    }
}
