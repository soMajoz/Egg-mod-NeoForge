package com.egg.eggmod.networking.rpg_system;

import com.egg.eggmod.ClientConfig;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientPayloadHandler {

    // 1. Обработчик повышения уровня (Тост)
    public static void handleLevelUp(final LevelUpPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();

            // ИСПРАВЛЕНИЕ: Убрал слово "EGG", теперь универсальный заголовок
            Component title = Component.literal("LEVEL UP! " + payload.level())
                    .withStyle(ChatFormatting.BOLD, ChatFormatting.GOLD);

            // В subtitle будет приходить название навыка или "Общий уровень"
            Component subtitle = Component.literal(payload.message());

            SystemToast toast = new SystemToast(
                    SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                    title,
                    subtitle
            );
            mc.getToasts().addToast(toast);
        });
    }

    // 2. Обработчик получения опыта (Action Bar - Визуал)
    public static void handleXpGain(final XpGainPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (ClientConfig.INSTANCE.showActionBarXp.get()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player == null) return;

                Component msg = Component.literal("+")
                        .append(Component.literal(String.valueOf(payload.amount())).withStyle(ChatFormatting.GOLD))
                        .append(Component.literal(" Egg XP ").withStyle(ChatFormatting.AQUA))
                        .append(Component.literal("(" + payload.totalXp() + ")").withStyle(ChatFormatting.GRAY));

                mc.player.displayClientMessage(msg, true);
            }
        });
    }

    // 3. Полная синхронизация данных
    public static void handleSyncData(final SyncDataPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;

            var progression = mc.player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

            progression.setEggXp(payload.totalEggXp());

            try {
                progression.getSkillXpMap().clear();
                progression.getSkillXpMap().putAll(payload.skillXp());

                progression.getMobKillsMap().clear();
                progression.getMobKillsMap().putAll(payload.mobKills());
            } catch (UnsupportedOperationException e) {
                System.err.println("!!! EGGMOD ERROR: Cannot update Maps in PlayerProgression. Are they immutable?");
                e.printStackTrace();
            }
        });
    }
}
