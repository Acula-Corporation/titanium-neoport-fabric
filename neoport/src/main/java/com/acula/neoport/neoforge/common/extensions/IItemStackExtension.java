package com.acula.neoport.neoforge.common.extensions;

import com.acula.neoport.neoforge.common.ItemAbility;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import com.acula.neoport.neoforge.capabilities.ItemCapability;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public interface IItemStackExtension {
    private ItemStack self() {
        return (ItemStack) (Object) this;
    }

    @Nullable
    default <T, C> T getCapability(ItemCapability<T, C> capability, C context) {
        return capability.getCapability(this.self(), context);
    }

    @Nullable
    default <T> T getCapability(ItemCapability<T, Void> capability) {
        return capability.getCapability(this.self(), null);
    }

    @Nullable
    default <T> T get(Supplier<? extends DataComponentType<? extends T>> type) {
        return this.self().get(type.get());
    }

    default <T> T getOrDefault(Supplier<? extends DataComponentType<? extends T>> type, T defaultValue) {
        return this.self().getOrDefault(type.get(), defaultValue);
    }

    default boolean has(Supplier<? extends DataComponentType<?>> type) {
        return this.self().has(type.get());
    }

    @Nullable
    default <T> T set(Supplier<? extends DataComponentType<? super T>> type, @Nullable T value) {
        return this.self().set(type.get(), value);
    }

    @Nullable
    default <T> T remove(Supplier<? extends DataComponentType<? extends T>> type) {
        return this.self().remove(type.get());
    }

    /** The burn time of the stack in a furnace. Fabric has one burn time for all recipe types. */
    default int getBurnTime(@Nullable RecipeType<?> recipeType) {
        Integer time = this.self().isEmpty() ? null : FuelRegistry.INSTANCE.get(this.self().getItem());
        return time == null ? 0 : time;
    }

    default boolean hasCraftingRemainingItem() {
        return !this.self().getRecipeRemainder().isEmpty();
    }

    default ItemStack getCraftingRemainingItem() {
        return this.self().getRecipeRemainder();
    }

    @Nullable
    default FoodProperties getFoodProperties(@Nullable LivingEntity entity) {
        return this.self().get(DataComponents.FOOD);
    }

    default boolean supportsEnchantment(Holder<Enchantment> enchantment) {
        return this.self().canBeEnchantedWith(enchantment, EnchantingContext.ACCEPTABLE);
    }

    default boolean isBookEnchantable(ItemStack book) {
        return this.self().getItem().isBookEnchantable(this.self(), book);
    }

    default boolean canPerformAction(ItemAbility itemAbility) {
        return this.self().getItem().canPerformAction(this.self(), itemAbility);
    }
}
