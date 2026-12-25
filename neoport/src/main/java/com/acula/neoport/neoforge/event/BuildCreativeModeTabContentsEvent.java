package com.acula.neoport.neoforge.event;

import com.acula.neoport.bus.api.Event;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class BuildCreativeModeTabContentsEvent extends Event implements CreativeModeTab.Output {
    private final ResourceKey<CreativeModeTab> tabKey;
    private final FabricItemGroupEntries entries;

    public BuildCreativeModeTabContentsEvent(ResourceKey<CreativeModeTab> tabKey, FabricItemGroupEntries entries) {
        this.tabKey = tabKey;
        this.entries = entries;
    }

    public ResourceKey<CreativeModeTab> getTabKey() {
        return this.tabKey;
    }

    public CreativeModeTab.ItemDisplayParameters getParameters() {
        return this.entries.getContext();
    }

    @Override
    public void accept(ItemStack stack, CreativeModeTab.TabVisibility visibility) {
        this.entries.accept(stack, visibility);
    }
}
