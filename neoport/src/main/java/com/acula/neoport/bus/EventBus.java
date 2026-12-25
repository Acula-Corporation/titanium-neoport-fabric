package com.acula.neoport.bus;

import com.acula.neoport.bus.api.Event;
import com.acula.neoport.bus.api.EventPriority;
import com.acula.neoport.bus.api.ICancellableEvent;
import com.acula.neoport.bus.api.IEventBus;
import com.acula.neoport.bus.api.SubscribeEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** A small event bus. Listeners also receive subclasses of the event type they were registered for. */
public class EventBus implements IEventBus {
    private record Listener(EventPriority priority, boolean receiveCanceled, Class<?> type, Consumer<Event> consumer) {}

    private final List<Listener> listeners = new ArrayList<>();
    private final Map<Class<?>, Listener[]> cache = new ConcurrentHashMap<>();

    @Override
    @SuppressWarnings("unchecked")
    public void register(Object target) {
        boolean isStatic = target instanceof Class<?>;
        Class<?> owner = isStatic ? (Class<?>) target : target.getClass();
        for (Method method : owner.getMethods()) {
            SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
            if (annotation == null || Modifier.isStatic(method.getModifiers()) != isStatic) continue;
            if (method.getParameterCount() != 1 || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                throw new IllegalArgumentException("@SubscribeEvent method " + method + " must take exactly one event");
            }
            MethodHandle handle;
            try {
                method.setAccessible(true);
                handle = MethodHandles.lookup().unreflect(method);
            } catch (IllegalAccessException e) {
                throw new IllegalArgumentException("Cannot access " + method, e);
            }
            MethodHandle bound = isStatic ? handle : handle.bindTo(target);
            this.addListener(annotation.priority(), annotation.receiveCanceled(), (Class<Event>) method.getParameterTypes()[0], event -> {
                try {
                    bound.invoke(event);
                } catch (RuntimeException | Error e) {
                    throw e;
                } catch (Throwable e) {
                    throw new RuntimeException("Error in event listener " + method, e);
                }
            });
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Class<T> eventType, Consumer<T> consumer) {
        this.listeners.add(new Listener(priority, receiveCanceled, eventType, (Consumer<Event>) (Consumer<?>) consumer));
        this.cache.clear();
    }

    private synchronized Listener[] collect(Class<?> type) {
        Listener[] result = this.listeners.stream()
                .filter(listener -> listener.type().isAssignableFrom(type))
                .sorted(Comparator.comparing(Listener::priority))
                .toArray(Listener[]::new);
        this.cache.put(type, result);
        return result;
    }

    @Override
    public <T extends Event> T post(T event) {
        Listener[] targets = this.cache.get(event.getClass());
        if (targets == null) targets = this.collect(event.getClass());
        for (Listener listener : targets) {
            if (!listener.receiveCanceled() && event instanceof ICancellableEvent cancellable && cancellable.isCanceled()) continue;
            listener.consumer().accept(event);
        }
        return event;
    }
}
