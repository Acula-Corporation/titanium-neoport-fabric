package com.acula.neoport.neoforge.common;

import com.acula.neoport.neoforge.fluids.BaseFlowingFluid;
import com.acula.neoport.neoforge.fluids.FluidType;
import com.acula.neoport.neoforge.fluids.crafting.CompoundFluidIngredient;
import com.acula.neoport.neoforge.fluids.crafting.DataComponentFluidIngredient;
import com.acula.neoport.neoforge.fluids.crafting.DifferenceFluidIngredient;
import com.acula.neoport.neoforge.fluids.crafting.EmptyFluidIngredient;
import com.acula.neoport.neoforge.fluids.crafting.FluidIngredient;
import com.acula.neoport.neoforge.fluids.crafting.FluidIngredientType;
import com.acula.neoport.neoforge.fluids.crafting.IntersectionFluidIngredient;
import com.acula.neoport.neoforge.fluids.crafting.SingleFluidIngredient;
import com.acula.neoport.neoforge.fluids.crafting.TagFluidIngredient;
import com.acula.neoport.neoforge.registries.DeferredHolder;
import com.acula.neoport.neoforge.registries.NeoForgeRegistries;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.FullItemFluidStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;

/** The content that NeoForge itself registers, as far as it is needed here. */
public final class NeoForgeMod {
    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<SingleFluidIngredient>> SINGLE_FLUID_INGREDIENT_TYPE = ingredientType("single");
    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<TagFluidIngredient>> TAG_FLUID_INGREDIENT_TYPE = ingredientType("tag");
    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<EmptyFluidIngredient>> EMPTY_FLUID_INGREDIENT_TYPE = ingredientType("empty");
    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<CompoundFluidIngredient>> COMPOUND_FLUID_INGREDIENT_TYPE = ingredientType("compound");
    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<DataComponentFluidIngredient>> DATA_COMPONENT_FLUID_INGREDIENT_TYPE = ingredientType("components");
    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<DifferenceFluidIngredient>> DIFFERENCE_FLUID_INGREDIENT_TYPE = ingredientType("difference");
    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<IntersectionFluidIngredient>> INTERSECTION_FLUID_INGREDIENT_TYPE = ingredientType("intersection");

    public static final DeferredHolder<FluidType, FluidType> EMPTY_TYPE = fluidType("empty");
    public static final DeferredHolder<FluidType, FluidType> WATER_TYPE = fluidType("water");
    public static final DeferredHolder<FluidType, FluidType> LAVA_TYPE = fluidType("lava");
    public static final DeferredHolder<FluidType, FluidType> MILK_TYPE = fluidType("milk");

    public static final DeferredHolder<SoundEvent, SoundEvent> BUCKET_EMPTY_MILK = DeferredHolder.create(Registries.SOUND_EVENT, ResourceLocation.withDefaultNamespace("item.bucket.empty_milk"));
    public static final DeferredHolder<SoundEvent, SoundEvent> BUCKET_FILL_MILK = DeferredHolder.create(Registries.SOUND_EVENT, ResourceLocation.withDefaultNamespace("item.bucket.fill_milk"));
    public static final DeferredHolder<Fluid, Fluid> MILK = DeferredHolder.create(Registries.FLUID, ResourceLocation.withDefaultNamespace("milk"));
    public static final DeferredHolder<Fluid, Fluid> FLOWING_MILK = DeferredHolder.create(Registries.FLUID, ResourceLocation.withDefaultNamespace("flowing_milk"));

    private static boolean milkRegistered;

    private NeoForgeMod() {}

    /** Has to run before any mod registers its fluids. */
    public static synchronized void init() {
        if (EMPTY_TYPE.isBound()) return;
        register(SINGLE_FLUID_INGREDIENT_TYPE, SingleFluidIngredient.CODEC);
        register(TAG_FLUID_INGREDIENT_TYPE, TagFluidIngredient.CODEC);
        register(EMPTY_FLUID_INGREDIENT_TYPE, EmptyFluidIngredient.CODEC);
        register(COMPOUND_FLUID_INGREDIENT_TYPE, CompoundFluidIngredient.CODEC);
        register(DATA_COMPONENT_FLUID_INGREDIENT_TYPE, DataComponentFluidIngredient.CODEC);
        register(DIFFERENCE_FLUID_INGREDIENT_TYPE, DifferenceFluidIngredient.CODEC);
        register(INTERSECTION_FLUID_INGREDIENT_TYPE, IntersectionFluidIngredient.CODEC);

        register(EMPTY_TYPE, FluidType.Properties.create()
                .descriptionId("block.minecraft.air")
                .motionScale(1D)
                .canPushEntity(false)
                .canSwim(false)
                .canDrown(false)
                .fallDistanceModifier(1F)
                .density(0)
                .temperature(0)
                .viscosity(0));
        register(WATER_TYPE, FluidType.Properties.create()
                .descriptionId("block.minecraft.water")
                .fallDistanceModifier(0F)
                .canExtinguish(true)
                .canConvertToSource(true)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH));
        register(LAVA_TYPE, FluidType.Properties.create()
                .descriptionId("block.minecraft.lava")
                .canSwim(false)
                .canDrown(false)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
                .lightLevel(15)
                .density(3000)
                .viscosity(6000)
                .temperature(1300));
    }

    /** Registers the milk fluid and makes the vanilla milk bucket contain it. Call it from a mod constructor. */
    public static synchronized void enableMilkFluid() {
        if (milkRegistered) return;
        milkRegistered = true;
        Registry.register(BuiltInRegistries.SOUND_EVENT, BUCKET_EMPTY_MILK.getId(), SoundEvent.createVariableRangeEvent(BUCKET_EMPTY_MILK.getId()));
        Registry.register(BuiltInRegistries.SOUND_EVENT, BUCKET_FILL_MILK.getId(), SoundEvent.createVariableRangeEvent(BUCKET_FILL_MILK.getId()));
        register(MILK_TYPE, FluidType.Properties.create()
                .density(1024)
                .viscosity(1024)
                .sound(SoundActions.BUCKET_FILL, BUCKET_FILL_MILK.value())
                .sound(SoundActions.BUCKET_EMPTY, BUCKET_EMPTY_MILK.value()));
        BaseFlowingFluid.Properties properties = new BaseFlowingFluid.Properties(MILK_TYPE::value, MILK::value, FLOWING_MILK::value).bucket(() -> Items.MILK_BUCKET);
        Registry.register(BuiltInRegistries.FLUID, MILK.getId(), new BaseFlowingFluid.Source(properties));
        Registry.register(BuiltInRegistries.FLUID, FLOWING_MILK.getId(), new BaseFlowingFluid.Flowing(properties));
        FluidStorage.combinedItemApiProvider(Items.MILK_BUCKET).register(context -> new FullItemFluidStorage(context, Items.BUCKET, FluidVariant.of(MILK.value()), FluidConstants.BUCKET));
    }

    // Recipes name these types, so they keep the ids they have on NeoForge.
    private static <T extends FluidIngredient> DeferredHolder<FluidIngredientType<?>, FluidIngredientType<T>> ingredientType(String name) {
        return DeferredHolder.create(NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES, ResourceLocation.fromNamespaceAndPath("neoforge", name));
    }

    private static DeferredHolder<FluidType, FluidType> fluidType(String name) {
        return DeferredHolder.create(NeoForgeRegistries.Keys.FLUID_TYPES, ResourceLocation.withDefaultNamespace(name));
    }

    private static <T extends FluidIngredient> void register(DeferredHolder<FluidIngredientType<?>, FluidIngredientType<T>> holder, MapCodec<T> codec) {
        Registry.register(NeoForgeRegistries.FLUID_INGREDIENT_TYPES, holder.getId(), new FluidIngredientType<>(codec));
    }

    private static void register(DeferredHolder<FluidType, FluidType> holder, FluidType.Properties properties) {
        Registry.register(NeoForgeRegistries.FLUID_TYPES, holder.getId(), new FluidType(properties));
    }
}
