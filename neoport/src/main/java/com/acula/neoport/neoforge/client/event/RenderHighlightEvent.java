package com.acula.neoport.neoforge.client.event;

import com.acula.neoport.bus.api.CancellableEvent;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.BlockHitResult;

public abstract class RenderHighlightEvent {
    private RenderHighlightEvent() {}

    /** Fired before the outline of the targeted block is drawn; cancel it to replace the outline. */
    public static class Block extends CancellableEvent {
        private final Camera camera;
        private final BlockHitResult target;
        private final DeltaTracker deltaTracker;
        private final MultiBufferSource bufferSource;

        public Block(Camera camera, BlockHitResult target, DeltaTracker deltaTracker, MultiBufferSource bufferSource) {
            this.camera = camera;
            this.target = target;
            this.deltaTracker = deltaTracker;
            this.bufferSource = bufferSource;
        }

        public Camera getCamera() {
            return this.camera;
        }

        public BlockHitResult getTarget() {
            return this.target;
        }

        public DeltaTracker getDeltaTracker() {
            return this.deltaTracker;
        }

        public MultiBufferSource getMultiBufferSource() {
            return this.bufferSource;
        }
    }
}
