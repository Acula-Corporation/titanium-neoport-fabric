package com.acula.neoport.fml;

public class ModLoadingContext {
    private static final ModLoadingContext INSTANCE = new ModLoadingContext();

    private ModContainer activeContainer;

    public static ModLoadingContext get() {
        return INSTANCE;
    }

    /** The mod that is being constructed or that is currently handling a mod bus event. */
    public ModContainer getActiveContainer() {
        if (this.activeContainer == null) throw new IllegalStateException("No mod is being loaded right now");
        return this.activeContainer;
    }

    void setActiveContainer(ModContainer container) {
        this.activeContainer = container;
    }
}
