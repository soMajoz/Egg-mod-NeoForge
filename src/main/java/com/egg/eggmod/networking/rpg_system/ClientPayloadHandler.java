package com.egg.eggmod.networking.rpg_system;

import com.egg.eggmod.Client.ClientHooks;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientPayloadHandler {

    // 1. Обработчик повышения уровня (Тост)
    public static void handleLevelUp(final LevelUpPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            // Проверка на клиент
            if (context.flow() == PacketFlow.CLIENTBOUND) {
                Component title = Component.literal("LEVEL UP! " + payload.level())
                        .withStyle(ChatFormatting.BOLD, ChatFormatting.GOLD);
                Component subtitle = Component.literal(payload.message());

                // БЕЗОПАСНЫЙ ВЫЗОВ ЧЕРЕЗ ХУК
                ClientHooks.showToast(title, subtitle);
            }
        });
    }

    // 2. Обработчик получения опыта (Action Bar - Визуал)
    public static void handleXpGain(final XpGainPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.flow() == PacketFlow.CLIENTBOUND) {
                Component msg = Component.literal("+")
                        .append(Component.literal(String.valueOf(payload.amount())).withStyle(ChatFormatting.GOLD))
                        .append(Component.literal(" Egg XP ").withStyle(ChatFormatting.AQUA))
                        .append(Component.literal("(" + payload.totalXp() + ")").withStyle(ChatFormatting.GRAY));

                // БЕЗОПАСНЫЙ ВЫЗОВ (добавьте метод showActionBar в ClientHooks)
                ClientHooks.showActionBar(msg);
            }
        });
    }

    // 3. Полная синхронизация данных
    public static void handleSyncData(final SyncDataPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.flow() == PacketFlow.CLIENTBOUND) {
                // БЕЗОПАСНЫЙ ВЫЗОВ (добавьте метод syncRpgData в ClientHooks)
                ClientHooks.syncRpgData(payload.totalEggXp(), payload.skillXp(), payload.mobKills());
            }
        });
    }
}
