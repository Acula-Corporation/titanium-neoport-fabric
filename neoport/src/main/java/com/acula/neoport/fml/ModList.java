package com.acula.neoport.fml;

import net.fabricmc.loader.api.FabricLoader;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class ModList {
    private static final ModList INSTANCE = new ModList();

    private final Map<String, ModContainer> containers = new LinkedHashMap<>();

    public static ModList get() {
        return INSTANCE;
    }

    void add(ModContainer container) {
        this.containers.put(container.getModId(), container);
    }

    /** Whether any mod with this id is installed, no matter how it is loaded. */
    public boolean isLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    /** Finds a mod that was loaded through {@link FabricModLoading}. */
    public Optional<? extends ModContainer> getModContainerById(String modId) {
        return Optional.ofNullable(this.containers.get(modId));
    }

    public Collection<ModContainer> getContainers() {
        return this.containers.values();
    }
}
