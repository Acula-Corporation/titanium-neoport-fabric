package com.acula.neoport.neoforge.client.extensions.common;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;

public interface IClientItemExtensions {
    /** Draws items whose model has the parent {@code builtin/entity}. */
    default BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return Minecraft.getInstance().getItemRenderer().blockEntityRenderer;
    }
}
