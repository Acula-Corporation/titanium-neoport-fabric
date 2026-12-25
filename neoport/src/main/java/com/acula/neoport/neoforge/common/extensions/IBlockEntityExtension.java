package com.acula.neoport.neoforge.common.extensions;

public interface IBlockEntityExtension {
    /** Capabilities are looked up again every time, so nothing has to be invalidated. */
    default void invalidateCapabilities() {}

    /** Called once at the start of the first tick after the block entity came into the world. */
    default void onLoad() {}
}
