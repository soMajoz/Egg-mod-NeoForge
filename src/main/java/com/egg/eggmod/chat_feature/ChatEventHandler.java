package com.egg.eggmod.chat_feature;

import com.egg.eggmod.Eggaddons;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Аннотация регистрирует этот класс как обработчик игровых событий
@EventBusSubscriber(modid = Eggaddons.MODID)
public class ChatEventHandler {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    @SubscribeEvent
    public static void onChat(ServerChatEvent event) {
        // Получаем сырой текст сообщения
        String rawMessage = event.getRawText().trim();

        // Проверяем, глобальное ли сообщение
        boolean isGlobal = rawMessage.startsWith("!");
        String messageContent = isGlobal ? rawMessage.substring(1).trim() : rawMessage;

        // Если сообщение пустое после обрезки префикса, ничего не делаем (опционально)
        if (messageContent.isEmpty()) {
            event.setCanceled(true);
            return;
        }

        ServerPlayer sender = event.getPlayer();
        String nick = sender.getGameProfile().getName(); // Получаем имя игрока

        // Получаем текущее время (аналог new Date())
        String timestamp = LocalTime.now().format(TIME_FORMATTER);

        // Формируем компоненты сообщения
        // 1. Timestamp | (Серый/Белый)
        Component timestampComp = Component.literal(timestamp + " | ")
                .withStyle(ChatFormatting.WHITE);

        // 2. Nick: (Бирюзовый/Aqua)
        Component nickComp = Component.literal(nick + ": ")
                .withStyle(ChatFormatting.AQUA);

        // 3. Сообщение (Белое для глобала, Серое для локального)
        Component messageComp = Component.literal(messageContent)
                .withStyle(isGlobal ? ChatFormatting.WHITE : ChatFormatting.GRAY);

        // Собираем всё в одно сообщение
        Component finalMessage = Component.empty()
                .append(timestampComp)
                .append(nickComp)
                .append(messageComp);

        if (isGlobal) {
            // Глобальный чат: отправляем всем игрокам на сервере
            sender.getServer().getPlayerList().getPlayers().forEach(player -> {
                player.sendSystemMessage(finalMessage);
            });
        } else {
            // Локальный чат: логируем в консоль (как в оригинале) и отправляем в радиусе 100 блоков
            // В KubeJS было console.log, в Java используем логгер или System.out
            System.out.println("[LocalChat] " + nick + ": " + messageContent);

            double radiusSq = 100.0 * 100.0; // Используем квадрат расстояния для оптимизации

            sender.getServer().getPlayerList().getPlayers().forEach(player -> {
                // Проверяем, находятся ли игроки в одном мире и в радиусе
                if (player.level() == sender.level() && player.distanceToSqr(sender) <= radiusSq) {
                    player.sendSystemMessage(finalMessage);
                }
            });
        }

        // Отменяем ванильную обработку чата, чтобы сообщение не отправилось дважды
        event.setCanceled(true);
    }
}
