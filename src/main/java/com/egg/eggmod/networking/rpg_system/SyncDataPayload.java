package com.egg.eggmod.networking.rpg_system;

import com.egg.eggmod.Eggaddons;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public record SyncDataPayload(long totalEggXp, Map<String, Long> skillXp, Map<String, Integer> mobKills) implements CustomPacketPayload {

    public static final Type<SyncDataPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "sync_data"));

    public static final StreamCodec<ByteBuf, SyncDataPayload> STREAM_CODEC = new StreamCodec<ByteBuf, SyncDataPayload>() {
        @Override
        public SyncDataPayload decode(ByteBuf buffer) {
            long xp = ByteBufCodecs.VAR_LONG.decode(buffer);
            // Читаем как HashMap, Java автоматически приведет к Map
            Map<String, Long> skills = ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_LONG).decode(buffer);
            Map<String, Integer> kills = ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT).decode(buffer);
            return new SyncDataPayload(xp, skills, kills);
        }

        @Override
        public void encode(ByteBuf buffer, SyncDataPayload value) {
            ByteBufCodecs.VAR_LONG.encode(buffer, value.totalEggXp);

            // ИСПРАВЛЕНИЕ ОШИБКИ КОМПИЛЯЦИИ: Создаем новые HashMap
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_LONG)
                    .encode(buffer, new HashMap<>(value.skillXp));

            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT)
                    .encode(buffer, new HashMap<>(value.mobKills));
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
