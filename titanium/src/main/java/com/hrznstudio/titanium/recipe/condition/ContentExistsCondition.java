/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.recipe.condition;

import com.hrznstudio.titanium.Titanium;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public record ContentExistsCondition(ResourceLocation registry, ResourceLocation contentName) implements ResourceCondition {
    public static final MapCodec<ContentExistsCondition> CODEC = RecordCodecBuilder.mapCodec(in -> in.group(
        ResourceLocation.CODEC.fieldOf("registry").forGetter(ContentExistsCondition::registry),
        ResourceLocation.CODEC.fieldOf("name").forGetter(ContentExistsCondition::contentName)
    ).apply(in, ContentExistsCondition::new));
    public static final ResourceLocation NAME = ResourceLocation.fromNamespaceAndPath(Titanium.MODID, "content_exists");
    public static final ResourceConditionType<ContentExistsCondition> TYPE = ResourceConditionType.create(NAME, CODEC);

    @Override
    public boolean test(@Nullable HolderLookup.Provider registryLookup) {
        if (registryLookup == null) {
            Registry<?> builtIn = BuiltInRegistries.REGISTRY.get(registry);
            return builtIn != null && builtIn.containsKey(contentName);
        }
        ResourceKey<Registry<Object>> key = ResourceKey.createRegistryKey(registry);
        return registryLookup.lookup(key).flatMap(lookup -> lookup.get(ResourceKey.create(key, contentName))).isPresent();
    }

    @Override
    public ResourceConditionType<?> getType() {
        return TYPE;
    }
}
