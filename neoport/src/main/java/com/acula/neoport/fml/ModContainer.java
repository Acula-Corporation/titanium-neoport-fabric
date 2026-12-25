package com.acula.neoport.fml;

import com.acula.neoport.bus.EventBus;
import com.acula.neoport.bus.api.IEventBus;
import com.acula.neoport.neoforge.registries.DeferredRegister;
import com.acula.neoport.fml.event.config.ModConfigEvent;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeModConfigEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;

/** The state of one mod that is loaded through {@link FabricModLoading}. */
public class ModContainer {
    private final String modId;
    private final net.fabricmc.loader.api.ModContainer fabricContainer;
    private final IEventBus eventBus = new EventBus();
    private final List<DeferredRegister<?>> registers = new ArrayList<>();
    private final List<Runnable> pendingConfigs = new ArrayList<>();

    ModContainer(String modId) {
        this.modId = modId;
        this.fabricContainer = FabricLoader.getInstance().getModContainer(modId).orElseThrow();
        NeoForgeModConfigEvents.loading(modId).register(config -> this.eventBus.post(new ModConfigEvent.Loading(config)));
        NeoForgeModConfigEvents.reloading(modId).register(config -> this.eventBus.post(new ModConfigEvent.Reloading(config)));
    }

    public String getModId() {
        return this.modId;
    }

    public net.fabricmc.loader.api.ModContainer getFabricContainer() {
        return this.fabricContainer;
    }

    public IEventBus getEventBus() {
        return this.eventBus;
    }

    /** The config is opened once the mod is constructed, so that listeners added later in its constructor are not missed. */
    public void registerConfig(ModConfig.Type type, ModConfigSpec spec, String fileName) {
        this.pendingConfigs.add(() -> NeoForgeConfigRegistry.INSTANCE.register(this.modId, type, spec, fileName));
    }

    public void addRegister(DeferredRegister<?> register) {
        this.registers.add(register);
    }

    List<DeferredRegister<?>> getRegisters() {
        return this.registers;
    }

    void openConfigs() {
        this.pendingConfigs.forEach(Runnable::run);
        this.pendingConfigs.clear();
    }
}
