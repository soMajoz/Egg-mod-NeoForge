package com.egg.eggmod.chat_feature;

import com.egg.eggmod.Eggaddons;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class ChatEventHandler {

    private static final int LOCAL_CHAT_RADIUS = 100;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        String rawMessage = event.getMessage().getString();
        ServerPlayer player = event.getPlayer();

        // Время: "15:30:00 | "
        String time = LocalTime.now().format(TIME_FORMATTER);

        // БАЗА: "15:30:00 | [12] Nickname"
        // (DisplayName уже содержит [Level] и цвет AQUA из PlayerNameHandler)
        MutableComponent senderInfo = Component.literal(time + " | ")
                .withStyle(ChatFormatting.GRAY)
                .append(player.getDisplayName());

        // --- ГЛОБАЛЬНЫЙ ЧАТ (!сообщение) ---
        if (rawMessage.startsWith("!")) {
            String content = rawMessage.substring(1).trim();
            if (content.isEmpty()) {
                event.setCanceled(true); return;
            }

            // Глобальный: Белый текст сообщения
            MutableComponent globalMsg = senderInfo.copy()
                    .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(content).withStyle(ChatFormatting.WHITE));

            player.server.getPlayerList().broadcastSystemMessage(globalMsg, false);
            event.setCanceled(true);
        }

        // --- ЛОКАЛЬНЫЙ ЧАТ (без "!") ---
        else {
            // Локальный: Серый текст сообщения
            MutableComponent localMsg = senderInfo.copy()
                    .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(rawMessage).withStyle(ChatFormatting.GRAY));

            List<ServerPlayer> players = player.server.getPlayerList().getPlayers();
            int recipients = 0;

            for (ServerPlayer target : players) {
                if (target.level() == player.level() && target.distanceToSqr(player) <= LOCAL_CHAT_RADIUS * LOCAL_CHAT_RADIUS) {
                    target.sendSystemMessage(localMsg);
                    recipients++;
                }
            }

            event.setCanceled(true);
        }
    }
}
