package com.acula.neoport.neoforge.event.level;

import com.acula.neoport.bus.api.CancellableEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BlockEvent {
    private BlockEvent() {}

    /** Fired before a player breaks a block. Use {@link BreakEvents#fire} so that other Fabric mods are asked too. */
    public static class BreakEvent extends CancellableEvent {
        private final Level level;
        private final BlockPos pos;
        private final BlockState state;
        private final Player player;

        public BreakEvent(Level level, BlockPos pos, BlockState state, Player player) {
            this.level = level;
            this.pos = pos;
            this.state = state;
            this.player = player;
        }

        public Level getLevel() {
            return this.level;
        }

        public BlockPos getPos() {
            return this.pos;
        }

        public BlockState getState() {
            return this.state;
        }

        public Player getPlayer() {
            return this.player;
        }
    }
}
