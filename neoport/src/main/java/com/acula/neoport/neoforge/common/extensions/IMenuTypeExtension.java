package com.acula.neoport.neoforge.common.extensions;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** Menus that send extra data to the client when they are opened, on top of Fabric's extended screen handlers. */
public final class IMenuTypeExtension {
    @FunctionalInterface
    public interface IContainerFactory<T extends AbstractContainerMenu> {
        T create(int windowId, Inventory inventory, RegistryFriendlyByteBuf data);
    }

    private record ExtraData(byte[] bytes) {
        private static final StreamCodec<RegistryFriendlyByteBuf, ExtraData> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.BYTE_ARRAY, ExtraData::bytes, ExtraData::new);
    }

    private IMenuTypeExtension() {}

    public static <T extends AbstractContainerMenu> MenuType<T> create(IContainerFactory<T> factory) {
        return new ExtendedScreenHandlerType<T, ExtraData>((windowId, inventory, data) ->
                factory.create(windowId, inventory, new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data.bytes()), inventory.player.registryAccess())),
                ExtraData.STREAM_CODEC);
    }

    /** Opens a menu whose type was made with {@link #create}. */
    public static void openMenu(ServerPlayer player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
        player.openMenu(new ExtendedScreenHandlerFactory<ExtraData>() {
            @Override
            public ExtraData getScreenOpeningData(ServerPlayer player) {
                RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
                extraDataWriter.accept(buffer);
                byte[] bytes = new byte[buffer.readableBytes()];
                buffer.readBytes(bytes);
                return new ExtraData(bytes);
            }

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Nullable
            @Override
            public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
                return provider.createMenu(windowId, inventory, player);
            }
        });
    }
}
