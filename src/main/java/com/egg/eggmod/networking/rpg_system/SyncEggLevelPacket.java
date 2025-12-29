package com.egg.eggmod.networking.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs; // <--- ВАЖНЫЙ ИМПОРТ
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncEggLevelPacket(int entityId, long xp) implements CustomPacketPayload {

    public static final Type<SyncEggLevelPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "sync_egg_level"));

    // ИСПРАВЛЕННЫЙ КОДЕК:
    // Используем ByteBufCodecs.INT вместо ручной записи
    public static final StreamCodec<ByteBuf, SyncEggLevelPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, SyncEggLevelPacket::entityId,
            ByteBufCodecs.VAR_LONG, SyncEggLevelPacket::xp, // Используем VAR_LONG для long
            SyncEggLevelPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // Внутри метода handle:

    public static void handle(SyncEggLevelPacket packet, IPayloadContext context) {
        // ВАЖНО: Всегда оборачиваем действия в enqueueWork (выполнение в главном потоке)
        context.enqueueWork(() -> {
            // Мы на клиенте? (Проверка не повредит, хотя пакет playToClient)
            // Используем Minecraft.getInstance() для доступа к миру клиента
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();

            if (mc.level != null) {
                Player player = (Player) mc.level.getEntity(packet.entityId());

                if (player != null) {
                    // 1. Обновляем данные
                    PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
                    progression.setEggXp(packet.xp());

                    // 2. Обновляем визуал над головой
                    player.refreshDisplayName();

                    // 3. Обновляем таб-лист (безопасно)
                    if (mc.getConnection() != null) {
                        var playerInfo = mc.getConnection().getPlayerInfo(player.getUUID());
                        if (playerInfo != null) {
                            playerInfo.setTabListDisplayName(player.getDisplayName());
                        }
                    }
                }
            }
        });
    }


}
