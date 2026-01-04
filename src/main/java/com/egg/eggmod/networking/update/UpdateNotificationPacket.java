package com.egg.eggmod.networking.update;

import com.egg.eggmod.Client.ClientHooks;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateNotificationPacket(String currentVersion, String latestVersion) implements CustomPacketPayload {

    public static final Type<UpdateNotificationPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "update_notification"));

    public static final StreamCodec<ByteBuf, UpdateNotificationPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, UpdateNotificationPacket::currentVersion,
            ByteBufCodecs.STRING_UTF8, UpdateNotificationPacket::latestVersion,
            UpdateNotificationPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final UpdateNotificationPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.flow().isClientbound()) {
                ClientHooks.openUpdateNotificationScreen(payload.currentVersion(), payload.latestVersion());
            }
        });
    }
}


