package com.egg.eggmod.networking.rpg_system;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientPayloadHandler {
    public static void handleLevelUp(final LevelUpPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            Component title = Component.literal("EGG LEVEL UP! " + payload.newLevel())
                    .withStyle(ChatFormatting.BOLD, ChatFormatting.GOLD);
            Component subtitle = Component.literal(payload.rewardText());

            // ИСПОЛЬЗУЕМ ДОСТУПНЫЙ ID ИЗ ТВОЕГО СПИСКА
            SystemToast toast = new SystemToast(
                    SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                    title,
                    subtitle
            );
            mc.getToasts().addToast(toast);
        });
    }
}
