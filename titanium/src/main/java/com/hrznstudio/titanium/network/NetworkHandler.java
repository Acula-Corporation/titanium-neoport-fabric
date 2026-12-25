/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.network;

import com.acula.neoport.neoforge.network.handling.IPayloadContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

public class NetworkHandler {
    private final String namespace;
    private final Map<Class<? extends Message>, CustomPacketPayload.Type<MessageWrapper>> types = new HashMap<>();

    public NetworkHandler(String modid) {
        namespace = modid;
    }

    public record MessageWrapper(CustomPacketPayload.Type<MessageWrapper> type, Message message) implements CustomPacketPayload {
    }

    /**
     * Has to be called while the mod is constructed. Every message can be sent in both directions.
     */
    public <REQ extends Message> void registerMessage(String name, Class<REQ> message) {
        CustomPacketPayload.Type<MessageWrapper> type = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(namespace, name));
        types.put(message, type);
        StreamCodec<RegistryFriendlyByteBuf, MessageWrapper> codec = StreamCodec.of((buffer, payload) -> payload.message.toBytes(buffer), buffer -> {
            try {
                REQ req = message.getConstructor().newInstance();
                req.fromBytes(buffer);
                return new MessageWrapper(type, req);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        });
        PayloadTypeRegistry.playC2S().register(type, codec);
        PayloadTypeRegistry.playS2C().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> payload.message.handleMessage(new IPayloadContext(context.player())));
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) Client.registerReceiver(type);
    }

    public CustomPacketPayload wrap(Message message) {
        return new MessageWrapper(types.get(message.getClass()), message);
    }

    public void sendToNearby(Level world, BlockPos pos, int distance, Message message) {
        if (world instanceof ServerLevel serverLevel) {
            CustomPacketPayload payload = wrap(message);
            PlayerLookup.around(serverLevel, pos.getCenter(), distance).forEach(player -> ServerPlayNetworking.send(player, payload));
        }
    }

    public void sendToServer(Message message) {
        Client.send(wrap(message));
    }

    public void sendTo(Message message, ServerPlayer player) {
        ServerPlayNetworking.send(player, wrap(message));
    }

    @Environment(EnvType.CLIENT)
    private static class Client {
        private static void registerReceiver(CustomPacketPayload.Type<MessageWrapper> type) {
            ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> payload.message.handleMessage(new IPayloadContext(context.player())));
        }

        private static void send(CustomPacketPayload payload) {
            ClientPlayNetworking.send(payload);
        }
    }
}
