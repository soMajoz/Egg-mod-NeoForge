package com.egg.eggmod.networking.rpg_system;

import com.egg.eggmod.Eggaddons;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

// ИЗМЕНЕНИЕ 1: Добавили String message в record
public record LevelUpPayload(int level, String message) implements CustomPacketPayload {

    public static final Type<LevelUpPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "level_up"));

    public static final StreamCodec<ByteBuf, LevelUpPayload> STREAM_CODEC = new StreamCodec<ByteBuf, LevelUpPayload>() {
        @Override
        public LevelUpPayload decode(ByteBuf buffer) {
            // ИЗМЕНЕНИЕ 2: Читаем и уровень, и текст
            int lvl = ByteBufCodecs.VAR_INT.decode(buffer);
            String msg = ByteBufCodecs.STRING_UTF8.decode(buffer);
            return new LevelUpPayload(lvl, msg);
        }

        @Override
        public void encode(ByteBuf buffer, LevelUpPayload value) {
            // ИЗМЕНЕНИЕ 3: Пишем и уровень, и текст
            ByteBufCodecs.VAR_INT.encode(buffer, value.level);
            ByteBufCodecs.STRING_UTF8.encode(buffer, value.message);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
