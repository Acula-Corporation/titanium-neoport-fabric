package com.acula.neoport.neoforge.client.extensions.common;

import com.acula.neoport.bus.api.Event;
import com.acula.neoport.neoforge.fluids.FluidType;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.world.item.Item;

public class RegisterClientExtensionsEvent extends Event {
    public void registerItem(IClientItemExtensions extensions, Item... items) {
        for (Item item : items) {
            BuiltinItemRendererRegistry.INSTANCE.register(item, (stack, mode, poseStack, buffers, light, overlay) ->
                    extensions.getCustomRenderer().renderByItem(stack, mode, poseStack, buffers, light, overlay));
        }
    }

    public void registerFluidType(IClientFluidTypeExtensions extensions, FluidType... fluidTypes) {
        for (FluidType fluidType : fluidTypes) {
            ClientExtensionsManager.register(fluidType, extensions);
        }
    }
}
