package com.acula.neoport.fml;

import com.acula.neoport.bus.api.Event;
import com.acula.neoport.fml.event.lifecycle.FMLCommonSetupEvent;
import com.acula.neoport.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.acula.neoport.neoforge.registries.DeferredRegister;
import com.acula.neoport.neoforge.registries.NewRegistryEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Runs the NeoForge mod lifecycle on Fabric. Mods call {@link #construct} from their main entrypoint;
 * the setup phase follows once the main entrypoints of all mods are done.
 */
public final class FabricModLoading {
    private static boolean setupDone;

    private FabricModLoading() {}

    /** Creates the mod and registers its content right away. */
    public static void construct(String modId, Consumer<ModContainer> constructor) {
        ModContainer container = new ModContainer(modId);
        ModList.get().add(container);
        runAs(container, () -> {
            constructor.accept(container);
            container.getEventBus().post(new NewRegistryEvent());
            registerContent(container);
            container.openConfigs();
        });
    }

    /** Same order as on NeoForge: a few registries that others depend on, then the vanilla registries in the order they are created. */
    private static void registerContent(ModContainer container) {
        List<DeferredRegister<?>> remaining = new ArrayList<>(container.getRegisters());
        List<ResourceLocation> order = new ArrayList<>();
        order.add(Registries.ATTRIBUTE.location());
        order.add(Registries.DATA_COMPONENT_TYPE.location());
        order.add(Registries.ARMOR_MATERIAL.location());
        order.add(com.acula.neoport.neoforge.registries.NeoForgeRegistries.Keys.FLUID_TYPES.location());
        BuiltInRegistries.REGISTRY.forEach(registry -> {
            ResourceLocation id = registry.key().location();
            if (!order.contains(id)) order.add(id);
        });
        for (ResourceLocation id : order) {
            remaining.removeIf(register -> {
                if (!register.getRegistryKey().location().equals(id)) return false;
                register.registerAll();
                return true;
            });
        }
        if (!remaining.isEmpty()) {
            throw new IllegalStateException("Unknown registries: " + remaining.stream().map(DeferredRegister::getRegistryKey).map(ResourceKey::location).toList());
        }
    }

    /** Called once from the client or server entrypoint, which Fabric runs after all main entrypoints. */
    public static void commonSetup() {
        if (setupDone) return;
        setupDone = true;
        postToMods(new RegisterCapabilitiesEvent());
        postToMods(new FMLCommonSetupEvent());
    }

    public static <T extends Event> T postToMods(T event) {
        for (ModContainer container : new ArrayList<>(ModList.get().getContainers())) {
            runAs(container, () -> container.getEventBus().post(event));
        }
        return event;
    }

    public static void runAs(ModContainer container, Runnable action) {
        ModContainer previous = null;
        try {
            previous = ModLoadingContext.get().getActiveContainer();
        } catch (IllegalStateException ignored) {
            // nothing is active
        }
        ModLoadingContext.get().setActiveContainer(container);
        try {
            action.run();
        } finally {
            ModLoadingContext.get().setActiveContainer(previous);
        }
    }
}
