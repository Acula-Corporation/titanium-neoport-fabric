package com.acula.neoport.neoforge.common.util;

import net.minecraft.world.entity.item.ItemEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Collects the item entities that some code drops, instead of adding them to the world. */
public final class DropCapture {
    private static final ThreadLocal<List<ItemEntity>> CAPTURED = new ThreadLocal<>();

    private DropCapture() {}

    public static List<ItemEntity> capture(Runnable code) {
        List<ItemEntity> outer = CAPTURED.get();
        List<ItemEntity> drops = new ArrayList<>();
        CAPTURED.set(drops);
        try {
            code.run();
        } finally {
            CAPTURED.set(outer);
        }
        return drops;
    }

    /** The list that takes the drops at the moment, or null when they go to the world. */
    @Nullable
    public static List<ItemEntity> current() {
        return CAPTURED.get();
    }
}
