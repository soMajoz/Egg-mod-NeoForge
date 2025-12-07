package com.egg.eggmod.networking.rpg_system;

import com.egg.eggmod.Eggaddons;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record LevelUpPayload(int newLevel, String rewardText) implements CustomPacketPayload {
    public static final Type<LevelUpPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "level_up"));

    public static final StreamCodec<ByteBuf, LevelUpPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, LevelUpPayload::newLevel,
            ByteBufCodecs.STRING_UTF8, LevelUpPayload::rewardText,
            LevelUpPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
