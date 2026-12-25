package com.acula.neoport.bus.api;


/** Mark an {@link Event} as cancellable. The flag is stored by {@link CancellableEvent}. */
public interface ICancellableEvent {
    void setCanceled(boolean canceled);

    boolean isCanceled();
}
