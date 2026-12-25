package com.acula.neoport.neoforge.common.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

public final class RecipeTypes {
    private RecipeTypes() {}

    public static <T extends Recipe<?>> RecipeType<T> simple(ResourceLocation name) {
        String text = name.toString();
        return new RecipeType<>() {
            @Override
            public String toString() {
                return text;
            }
        };
    }
}
