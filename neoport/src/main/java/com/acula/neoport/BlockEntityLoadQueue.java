package com.acula.neoport;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Calls {@code onLoad} of new block entities once their level ticks, when the level around them can be used. */
final class BlockEntityLoadQueue {
    private final Set<BlockEntity> waiting = new LinkedHashSet<>();

    void add(BlockEntity blockEntity) {
        this.waiting.add(blockEntity);
    }

    void load(Level level) {
        if (this.waiting.isEmpty()) return;
        List<BlockEntity> ready = new ArrayList<>();
        this.waiting.removeIf(blockEntity -> {
            if (blockEntity.isRemoved()) return true;
            if (blockEntity.getLevel() != level) return false;
            return ready.add(blockEntity);
        });
        ready.forEach(BlockEntity::onLoad);
    }

    void clear() {
        this.waiting.clear();
    }
}
