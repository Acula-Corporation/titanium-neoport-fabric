package com.acula.neoport.neoforge.common.extensions;

import com.acula.neoport.neoforge.common.ItemAbility;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;

/** Item methods that depend on the stack. The mixins in this mod call them where NeoForge does. */
public interface IItemExtension {
    private Item self() {
        return (Item) this;
    }

    /** The name of the mod that made the stack, for mods that show it in tooltips. */
    @Nullable
    default String getCreatorModId(ItemStack itemStack) {
        return null;
    }

    /** Called when the entity swings the stack. Returning true skips the vanilla swing. */
    default boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        return false;
    }

    default boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return oldStack != newStack;
    }

    default ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return this.self().getDefaultAttributeModifiers();
    }

    default boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return stack.is(Items.ENCHANTED_BOOK) || enchantment.value().isSupportedItem(stack);
    }

    default boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return true;
    }

    default boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
        return false;
    }
}
