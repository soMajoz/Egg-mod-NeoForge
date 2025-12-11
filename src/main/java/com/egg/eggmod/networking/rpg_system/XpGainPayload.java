package com.egg.eggmod.networking.rpg_system;

import com.egg.eggmod.Eggaddons;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record XpGainPayload(long amount, long totalXp) implements CustomPacketPayload {

    // Уникальный идентификатор пакета
    public static final Type<XpGainPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "xp_gain"));

    // Кодек для передачи данных (long amount, long totalXp)
    public static final StreamCodec<ByteBuf, XpGainPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, XpGainPayload::amount,
            ByteBufCodecs.VAR_LONG, XpGainPayload::totalXp,
            XpGainPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
