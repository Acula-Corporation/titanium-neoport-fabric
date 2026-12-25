package com.acula.neoport.neoforge.client.extensions.common;

import com.acula.neoport.neoforge.fluids.FluidStack;
import com.acula.neoport.neoforge.fluids.FluidType;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

/** How a fluid type looks. Fluids of other mods are described by what they registered in Fabric's rendering API. */
public interface IClientFluidTypeExtensions {
    static IClientFluidTypeExtensions of(FluidState state) {
        return of(state.getType());
    }

    static IClientFluidTypeExtensions of(Fluid fluid) {
        IClientFluidTypeExtensions extensions = ClientExtensionsManager.FLUID_TYPE_EXTENSIONS.get(fluid.getFluidType());
        return extensions != null ? extensions : new FabricFluidExtensions(fluid);
    }

    /** The color that is multiplied with the texture, as ARGB. */
    default int getTintColor() {
        return 0xFFFFFFFF;
    }

    default int getTintColor(FluidState state, BlockAndTintGetter getter, BlockPos pos) {
        return this.getTintColor();
    }

    default int getTintColor(FluidStack stack) {
        return this.getTintColor();
    }

    @Nullable
    default ResourceLocation getStillTexture() {
        return null;
    }

    @Nullable
    default ResourceLocation getStillTexture(FluidStack stack) {
        return this.getStillTexture();
    }

    @Nullable
    default ResourceLocation getFlowingTexture() {
        return null;
    }

    @Nullable
    default ResourceLocation getFlowingTexture(FluidStack stack) {
        return this.getFlowingTexture();
    }

    record FabricFluidExtensions(Fluid fluid) implements IClientFluidTypeExtensions {
        @Override
        public int getTintColor() {
            return 0xFF000000 | FluidVariantRendering.getColor(FluidVariant.of(this.fluid));
        }

        @Override
        public int getTintColor(FluidStack stack) {
            return 0xFF000000 | FluidVariantRendering.getColor(FluidVariant.of(stack.getFluid(), stack.getComponentsPatch()));
        }

        @Override
        public int getTintColor(FluidState state, BlockAndTintGetter getter, BlockPos pos) {
            FluidRenderHandler handler = FluidRenderHandlerRegistry.INSTANCE.get(this.fluid);
            return handler == null ? 0xFFFFFFFF : 0xFF000000 | handler.getFluidColor(getter, pos, state);
        }

        @Nullable
        @Override
        public ResourceLocation getStillTexture() {
            return this.texture(0);
        }

        @Nullable
        @Override
        public ResourceLocation getFlowingTexture() {
            return this.texture(1);
        }

        @Nullable
        private ResourceLocation texture(int index) {
            TextureAtlasSprite[] sprites = FluidVariantRendering.getSprites(FluidVariant.of(this.fluid));
            return sprites == null || sprites[index] == null ? null : sprites[index].contents().name();
        }
    }
}
