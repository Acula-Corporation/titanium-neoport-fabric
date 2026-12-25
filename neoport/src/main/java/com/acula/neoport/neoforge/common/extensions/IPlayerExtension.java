package com.acula.neoport.neoforge.common.extensions;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;

import java.util.function.Consumer;

public interface IPlayerExtension {
    /** Opens a menu whose type was made with {@link IMenuTypeExtension#create}. */
    default void openMenu(MenuProvider menuProvider, Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
        if (this instanceof ServerPlayer player) IMenuTypeExtension.openMenu(player, menuProvider, extraDataWriter);
    }
}
