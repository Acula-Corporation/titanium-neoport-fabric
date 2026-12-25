package com.acula.neoport.bus.api;

/** An {@link Event} that can be cancelled by its listeners. */
public abstract class CancellableEvent extends Event implements ICancellableEvent {
    private boolean canceled;

    @Override
    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }

    @Override
    public boolean isCanceled() {
        return this.canceled;
    }
}
