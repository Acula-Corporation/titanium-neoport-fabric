package com.acula.neoport.neoforge.registries;

import com.acula.neoport.fml.ModContainer;
import com.acula.neoport.fml.ModList;
import com.acula.neoport.bus.api.IEventBus;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Collects the objects of one mod for one registry; they are registered when the mod is constructed. */
public class DeferredRegister<T> {
    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String namespace;
    private final Map<DeferredHolder<T, ? extends T>, Supplier<? extends T>> entries = new LinkedHashMap<>();
    private boolean registered;

    private DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        this.registryKey = registryKey;
        this.namespace = namespace;
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
        return new DeferredRegister<>(key, namespace);
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
        if (this.registered) throw new IllegalStateException("Cannot register " + name + ", " + this.registryKey.location() + " of " + this.namespace + " is already done");
        DeferredHolder<T, I> holder = DeferredHolder.create(this.registryKey, ResourceLocation.fromNamespaceAndPath(this.namespace, name));
        if (this.entries.putIfAbsent(holder, supplier) != null) {
            throw new IllegalArgumentException("Duplicate registration " + name);
        }
        return holder;
    }

    public void register(IEventBus bus) {
        ModContainer owner = ModList.get().getContainers().stream().filter(container -> container.getEventBus() == bus).findFirst().orElseThrow();
        owner.addRegister(this);
    }

    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return this.registryKey;
    }

    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return Collections.unmodifiableCollection(this.entries.keySet());
    }

    @SuppressWarnings("unchecked")
    public void registerAll() {
        this.registered = true;
        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.get(this.registryKey.location());
        this.entries.forEach((holder, supplier) -> Registry.register(registry, holder.getId(), supplier.get()));
    }
}
