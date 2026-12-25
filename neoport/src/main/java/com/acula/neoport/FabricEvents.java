package com.acula.neoport;

import com.acula.neoport.fml.FabricModLoading;
import com.acula.neoport.neoforge.common.NeoForge;
import com.acula.neoport.neoforge.event.BuildCreativeModeTabContentsEvent;
import com.acula.neoport.neoforge.event.OnDatapackSyncEvent;
import com.acula.neoport.neoforge.event.entity.player.PlayerEvent;
import com.acula.neoport.neoforge.event.level.BreakEvents;
import com.acula.neoport.neoforge.event.server.ServerStartingEvent;
import com.acula.neoport.neoforge.event.tick.LevelTickEvent;
import com.acula.neoport.neoforge.event.tick.ServerTickEvent;
import com.acula.neoport.neoforge.server.ServerLifecycleHooks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

/** Posts the NeoForge style events whose Fabric counterpart is an event as well. The others are posted from mixins. */
final class FabricEvents {
    private static final BlockEntityLoadQueue LOADED_BLOCK_ENTITIES = new BlockEntityLoadQueue();

    private FabricEvents() {}

    static void init() {
        BreakEvents.init();

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            ServerLifecycleHooks.setCurrentServer(server);
            NeoForge.EVENT_BUS.post(new ServerStartingEvent(server));
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            ServerLifecycleHooks.setCurrentServer(null);
            LOADED_BLOCK_ENTITIES.clear();
        });
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
            if (joined) NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(player));
        });
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            if (success) NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(null));
        });

        ServerTickEvents.START_SERVER_TICK.register(server -> NeoForge.EVENT_BUS.post(new ServerTickEvent.Pre(server)));
        ServerTickEvents.END_SERVER_TICK.register(server -> NeoForge.EVENT_BUS.post(new ServerTickEvent.Post(server)));
        ServerTickEvents.END_WORLD_TICK.register(level -> NeoForge.EVENT_BUS.post(new LevelTickEvent.Post(level)));

        ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> LOADED_BLOCK_ENTITIES.add(blockEntity));
        ServerTickEvents.START_WORLD_TICK.register(LOADED_BLOCK_ENTITIES::load);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(handler.getPlayer())));

        ItemGroupEvents.MODIFY_ENTRIES_ALL.register((tab, entries) ->
                BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).ifPresent(key ->
                        FabricModLoading.postToMods(new BuildCreativeModeTabContentsEvent(key, entries))));

        EnchantmentEvents.ALLOW_ENCHANTING.register(FabricEvents::allowEnchanting);
    }

    /** Lets items decide for themselves which enchantments they support. */
    private static TriState allowEnchanting(Holder<Enchantment> enchantment, ItemStack stack, EnchantingContext context) {
        if (stack.is(Items.ENCHANTED_BOOK)) return TriState.DEFAULT;
        boolean supports = stack.getItem().supportsEnchantment(stack, enchantment);
        if (supports == enchantment.value().isSupportedItem(stack)) return TriState.DEFAULT;
        if (context == EnchantingContext.PRIMARY && supports) {
            return TriState.of(enchantment.value().definition().primaryItems().map(stack::is).orElse(true));
        }
        return TriState.of(supports);
    }
}
