package com.acula.neoport.neoforge.event.level;

import com.acula.neoport.neoforge.common.NeoForge;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Connects {@link BlockEvent.BreakEvent} with Fabric's block break event. */
public final class BreakEvents {
    private BreakEvents() {}

    public static void init() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) ->
                !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled());
    }

    /** Asks all mods whether the player may break the block, without breaking it. Returns false when it is denied. */
    public static boolean fire(Level level, BlockPos pos, BlockState state, Player player) {
        return PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, pos, state, level.getBlockEntity(pos));
    }
}
