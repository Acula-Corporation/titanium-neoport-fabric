/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.recipe.condition;

import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.impl.datagen.FabricDataGenHelper;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import org.jetbrains.annotations.Nullable;

/**
 * Attaches load conditions to generated recipes.
 */
public final class RecipeConditions {

    private RecipeConditions() {
    }

    public static RecipeOutput with(RecipeOutput output, ResourceCondition... conditions) {
        return new RecipeOutput() {
            @Override
            public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
                RecipeConditions.accept(output, id, recipe, advancement, conditions);
            }

            @Override
            public Advancement.Builder advancement() {
                return output.advancement();
            }
        };
    }

    public static void accept(RecipeOutput output, ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ResourceCondition... conditions) {
        if (conditions.length > 0) {
            FabricDataGenHelper.addConditions(recipe, conditions);
            if (advancement != null) FabricDataGenHelper.addConditions(advancement.value(), conditions);
        }
        output.accept(id, recipe, advancement);
    }
}
