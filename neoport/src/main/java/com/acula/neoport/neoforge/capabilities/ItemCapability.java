package com.acula.neoport.neoforge.capabilities;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Something an item stack can offer. Items of other mods are looked up through Fabric's transfer API. */
public final class ItemCapability<T, C> {
    private final ResourceLocation name;
    private final Class<T> typeClass;
    private final Map<Item, List<ICapabilityProvider<ItemStack, C, T>>> providers = new IdentityHashMap<>();
    @Nullable
    private final Function<ItemStack, T> fabricLookup;

    private ItemCapability(ResourceLocation name, Class<T> typeClass, @Nullable Function<ItemStack, T> fabricLookup) {
        this.name = name;
        this.typeClass = typeClass;
        this.fabricLookup = fabricLookup;
    }

    public static <T> ItemCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass) {
        return new ItemCapability<>(name, typeClass, null);
    }

    static <T> ItemCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass, Function<ItemStack, T> fabricLookup) {
        return new ItemCapability<>(name, typeClass, fabricLookup);
    }

    public ResourceLocation name() {
        return this.name;
    }

    public Class<T> typeClass() {
        return this.typeClass;
    }

    void addProvider(Item item, ICapabilityProvider<ItemStack, C, T> provider) {
        this.providers.computeIfAbsent(item, key -> new ArrayList<>()).add(provider);
    }

    /** Asks only the providers that were registered through {@link RegisterCapabilitiesEvent}. */
    @Nullable
    public T getOwn(ItemStack stack, C context) {
        for (ICapabilityProvider<ItemStack, C, T> provider : this.providers.getOrDefault(stack.getItem(), List.of())) {
            T found = provider.getCapability(stack, context);
            if (found != null) return found;
        }
        return null;
    }

    @Nullable
    public T getCapability(ItemStack stack, C context) {
        if (stack.isEmpty()) return null;
        if (this.providers.containsKey(stack.getItem())) return this.getOwn(stack, context);
        return this.fabricLookup == null ? null : this.fabricLookup.apply(stack);
    }
}
