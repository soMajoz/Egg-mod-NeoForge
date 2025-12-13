package com.egg.eggmod.networking;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record TotemData(int entid, String namespace, String path) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TotemData> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "totem_data"));

    public static final StreamCodec<ByteBuf, TotemData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            TotemData::entid,
            ByteBufCodecs.STRING_UTF8,
            TotemData::namespace,
            ByteBufCodecs.STRING_UTF8,
            TotemData::path,
            TotemData::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
