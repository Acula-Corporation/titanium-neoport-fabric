package com.acula.neoport.neoforge.fluids;

import com.acula.neoport.neoforge.common.NeoForgeMod;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Finds the type of fluids that do not name one, which are the vanilla fluids and the fluids of other Fabric mods. */
public final class FluidTypes {
    private static final Map<Fluid, FluidType> FOREIGN = new ConcurrentHashMap<>();

    private FluidTypes() {}

    public static FluidType get(Fluid fluid) {
        if (fluid == Fluids.EMPTY) return NeoForgeMod.EMPTY_TYPE.value();
        if (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER) return NeoForgeMod.WATER_TYPE.value();
        if (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA) return NeoForgeMod.LAVA_TYPE.value();
        Fluid source = fluid instanceof FlowingFluid flowing ? flowing.getSource() : fluid;
        return FOREIGN.computeIfAbsent(source, ForeignFluidType::new);
    }

    /** Describes a fluid by the attributes it has in Fabric's transfer API. */
    private static final class ForeignFluidType extends FluidType {
        private final FluidVariant variant;

        private ForeignFluidType(Fluid fluid) {
            this(FluidVariant.of(fluid));
        }

        private ForeignFluidType(FluidVariant variant) {
            super(Properties.create()
                    .descriptionId(variant.getFluid().defaultFluidState().createLegacyBlock().getBlock().getDescriptionId())
                    .lightLevel(FluidVariantAttributes.getLuminance(variant))
                    .temperature(FluidVariantAttributes.getTemperature(variant))
                    .viscosity(FluidVariantAttributes.getViscosity(variant, null))
                    .density(FluidVariantAttributes.isLighterThanAir(variant) ? -1000 : 1000));
            this.variant = variant;
        }

        @Override
        public Component getDescription() {
            return FluidVariantAttributes.getName(this.variant);
        }

        @Override
        public Component getDescription(FluidStack stack) {
            return FluidVariantAttributes.getName(FluidVariant.of(stack.getFluid(), stack.getComponentsPatch()));
        }
    }
}
