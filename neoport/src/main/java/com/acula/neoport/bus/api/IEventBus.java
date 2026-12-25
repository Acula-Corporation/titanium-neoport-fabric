package com.acula.neoport.bus.api;

import java.util.function.Consumer;

public interface IEventBus {
    /**
     * Registers all methods annotated with {@link SubscribeEvent}: the instance methods of an object,
     * or the static methods when a {@link Class} is passed.
     */
    void register(Object target);

    <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Class<T> eventType, Consumer<T> consumer);

    default <T extends Event> void addListener(Class<T> eventType, Consumer<T> consumer) {
        this.addListener(EventPriority.NORMAL, false, eventType, consumer);
    }

    <T extends Event> T post(T event);
}
