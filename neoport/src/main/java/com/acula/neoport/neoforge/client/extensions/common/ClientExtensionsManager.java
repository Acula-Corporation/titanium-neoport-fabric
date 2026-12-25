package com.acula.neoport.neoforge.client.extensions.common;

import com.acula.neoport.neoforge.fluids.FluidStack;
import com.acula.neoport.neoforge.fluids.FluidType;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRenderHandler;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

public final class ClientExtensionsManager {
    static final Map<FluidType, IClientFluidTypeExtensions> FLUID_TYPE_EXTENSIONS = new IdentityHashMap<>();

    private ClientExtensionsManager() {}

    public static void register(FluidType type, IClientFluidTypeExtensions extensions) {
        if (FLUID_TYPE_EXTENSIONS.putIfAbsent(type, extensions) != null) {
            throw new IllegalStateException("Duplicate client extensions for fluid type " + type);
        }
    }

    /** Makes Fabric draw the fluids with the textures and colors from their extensions, in the world and in other mods' screens. */
    public static void registerFluidRendering() {
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            IClientFluidTypeExtensions extensions = FLUID_TYPE_EXTENSIONS.get(fluid.getFluidType());
            if (extensions == null || extensions.getStillTexture() == null || extensions.getFlowingTexture() == null) continue;
            FluidRenderHandlerRegistry.INSTANCE.register(fluid, new SimpleFluidRenderHandler(extensions.getStillTexture(), extensions.getFlowingTexture()) {
                @Override
                public int getFluidColor(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos, FluidState state) {
                    return (view == null || pos == null ? extensions.getTintColor() : extensions.getTintColor(state, view, pos)) & 0xFFFFFF;
                }
            });
            FluidVariantRendering.register(fluid, new FluidVariantRenderHandler() {
                @Override
                public int getColor(FluidVariant variant, @Nullable BlockAndTintGetter view, @Nullable BlockPos pos) {
                    return extensions.getTintColor(new FluidStack(variant.getFluid().builtInRegistryHolder(), 1, variant.getComponents()));
                }
            });
        }
    }
}
