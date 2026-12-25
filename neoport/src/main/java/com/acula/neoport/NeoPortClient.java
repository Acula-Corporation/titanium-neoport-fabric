package com.acula.neoport;

import com.acula.neoport.neoforge.server.ServerLifecycleHooks;
import com.acula.neoport.fml.FabricModLoading;
import com.acula.neoport.fml.event.lifecycle.FMLClientSetupEvent;
import com.acula.neoport.neoforge.client.event.ClientTickEvent;
import com.acula.neoport.neoforge.client.event.EntityRenderersEvent;
import com.acula.neoport.neoforge.client.event.RegisterKeyMappingsEvent;
import com.acula.neoport.neoforge.client.event.RegisterMenuScreensEvent;
import com.acula.neoport.neoforge.client.event.RenderHighlightEvent;
import com.acula.neoport.neoforge.client.extensions.common.ClientExtensionsManager;
import com.acula.neoport.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import com.acula.neoport.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import com.acula.neoport.neoforge.common.NeoForge;
import com.acula.neoport.neoforge.common.util.LogicalSidedProvider;
import com.acula.neoport.neoforge.common.NeoForgeMod;
import com.acula.neoport.neoforge.event.entity.player.ItemTooltipEvent;
import com.acula.neoport.neoforge.event.tick.LevelTickEvent;
import com.acula.neoport.neoforge.registries.NeoForgeRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class NeoPortClient implements ClientModInitializer {
    private static final BlockEntityLoadQueue LOADED_BLOCK_ENTITIES = new BlockEntityLoadQueue();

    @Override
    public void onInitializeClient() {
        LogicalSidedProvider.setClient(Minecraft::getInstance);
        LogicalSidedProvider.setServer(ServerLifecycleHooks::getCurrentServer);
        FabricModLoading.commonSetup();

        FabricModLoading.postToMods(new FMLClientSetupEvent());
        FabricModLoading.postToMods(new RegisterMenuScreensEvent());
        FabricModLoading.postToMods(new EntityRenderersEvent.RegisterLayerDefinitions());
        FabricModLoading.postToMods(new EntityRenderersEvent.RegisterRenderers());
        FabricModLoading.postToMods(new RegisterKeyMappingsEvent());

        NeoForgeRegistries.FLUID_TYPES.forEach(type -> type.initializeClient(extensions -> ClientExtensionsManager.register(type, extensions)));
        if (NeoForgeMod.MILK_TYPE.isBound()) ClientExtensionsManager.register(NeoForgeMod.MILK_TYPE.value(), new MilkExtensions());
        FabricModLoading.postToMods(new RegisterClientExtensionsEvent());
        ClientExtensionsManager.registerFluidRendering();

        registerEvents();
    }

    private static void registerEvents() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> NeoForge.EVENT_BUS.post(new ClientTickEvent.Post()));
        ClientTickEvents.END_WORLD_TICK.register(level -> NeoForge.EVENT_BUS.post(new LevelTickEvent.Post(level)));

        ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> LOADED_BLOCK_ENTITIES.add(blockEntity));
        ClientTickEvents.START_WORLD_TICK.register(LOADED_BLOCK_ENTITIES::load);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(LOADED_BLOCK_ENTITIES::clear));

        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> NeoForge.EVENT_BUS.post(new ItemTooltipEvent(stack, lines)));

        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, hitResult) -> {
            if (!(hitResult instanceof BlockHitResult target) || target.getType() != HitResult.Type.BLOCK || context.consumers() == null) return true;
            return !NeoForge.EVENT_BUS.post(new RenderHighlightEvent.Block(context.camera(), target, context.tickCounter(), context.consumers())).isCanceled();
        });
    }

    private static final class MilkExtensions implements IClientFluidTypeExtensions {
        private static final ResourceLocation STILL = ResourceLocation.fromNamespaceAndPath("neoport", "block/milk_still");
        private static final ResourceLocation FLOWING = ResourceLocation.fromNamespaceAndPath("neoport", "block/milk_flowing");

        @Override
        public ResourceLocation getStillTexture() {
            return STILL;
        }

        @Override
        public ResourceLocation getFlowingTexture() {
            return FLOWING;
        }
    }
}
