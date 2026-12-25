package com.acula.neoport.neoforge.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Something a block entity can offer to its neighbours. Blocks of other mods are looked up through Fabric's transfer API. */
public final class BlockCapability<T, C> {
    @FunctionalInterface
    public interface FabricLookup<T, C> {
        @Nullable
        T find(Level level, BlockPos pos, @Nullable BlockEntity blockEntity, C context);
    }

    private final ResourceLocation name;
    private final Class<T> typeClass;
    private final Map<BlockEntityType<?>, List<ICapabilityProvider<BlockEntity, C, T>>> providers = new IdentityHashMap<>();
    @Nullable
    private final FabricLookup<T, C> fabricLookup;

    private BlockCapability(ResourceLocation name, Class<T> typeClass, @Nullable FabricLookup<T, C> fabricLookup) {
        this.name = name;
        this.typeClass = typeClass;
        this.fabricLookup = fabricLookup;
    }

    public static <T> BlockCapability<T, Direction> createSided(ResourceLocation name, Class<T> typeClass) {
        return new BlockCapability<>(name, typeClass, null);
    }

    static <T> BlockCapability<T, Direction> createSided(ResourceLocation name, Class<T> typeClass, FabricLookup<T, Direction> fabricLookup) {
        return new BlockCapability<>(name, typeClass, fabricLookup);
    }

    public ResourceLocation name() {
        return this.name;
    }

    public Class<T> typeClass() {
        return this.typeClass;
    }

    @SuppressWarnings("unchecked")
    <BE extends BlockEntity> void addProvider(BlockEntityType<BE> type, ICapabilityProvider<? super BE, C, T> provider) {
        this.providers.computeIfAbsent(type, key -> new ArrayList<>()).add((ICapabilityProvider<BlockEntity, C, T>) (ICapabilityProvider<?, C, T>) provider);
    }

    /** Asks only the providers that were registered through {@link RegisterCapabilitiesEvent}. */
    @Nullable
    public T getOwn(BlockEntity blockEntity, C context) {
        for (ICapabilityProvider<BlockEntity, C, T> provider : this.providers.getOrDefault(blockEntity.getType(), List.of())) {
            T found = provider.getCapability(blockEntity, context);
            if (found != null) return found;
        }
        return null;
    }

    @Nullable
    public T getCapability(Level level, BlockPos pos, C context) {
        if (!level.isLoaded(pos)) return null;
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity != null && this.providers.containsKey(blockEntity.getType())) return this.getOwn(blockEntity, context);
        return this.fabricLookup == null ? null : this.fabricLookup.find(level, pos, blockEntity, context);
    }
}
