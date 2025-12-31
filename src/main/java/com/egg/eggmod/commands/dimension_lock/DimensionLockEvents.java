package com.egg.eggmod.commands.dimension_lock;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class DimensionLockEvents {
    private static int tickCounter = 0;

    @SubscribeEvent
    public static void onEntityTravelToDimension(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        ResourceKey<Level> dimension = event.getDimension();
        DimensionLockConfig config = DimensionLockConfig.load();
        LocalDateTime lockedUntil = null;
        String dimName = null;

        if (dimension == Level.NETHER) {
            lockedUntil = config.getNetherLockedUntil();
            dimName = "Незер";
        } else if (dimension == Level.END) {
            lockedUntil = config.getEndLockedUntil();
            dimName = "Край";
        }

        if (lockedUntil != null && LocalDateTime.now().isBefore(lockedUntil)) {
            event.setCanceled(true);
            String message = dimName + " будет разблокирован " + DimensionLockConfig.formatDate(lockedUntil);
            // Отправляем actionbar с красным цветом
            player.displayClientMessage(Component.literal(message).withStyle(style -> style.withColor(0xFF5555)), true);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        tickCounter++;
        if (tickCounter >= 1200) { // каждые 60 секунд (20 тиков * 60)
            tickCounter = 0;

            DimensionLockConfig config = DimensionLockConfig.load();
            LocalDateTime now = LocalDateTime.now();
            String today = now.toLocalDate().toString();

            // Получаем текущие даты блокировки
            LocalDateTime netherLocked = config.getNetherLockedUntil();
            LocalDateTime endLocked = config.getEndLockedUntil();
            LocalDateTime lastNotification = config.getLastNotificationDate();

            // Проверяем истечение времени блокировок
            boolean currentNetherLocked = netherLocked != null && now.isBefore(netherLocked);
            boolean currentEndLocked = endLocked != null && now.isBefore(endLocked);

            boolean configChanged = false;

            // Отправляем уведомления при истечении
            if (config.wasNetherLocked && !currentNetherLocked) {
                String dimName = "Незер";
                broadcastActionBar(event.getServer(), dimName + " теперь разблокирован!", "green");
                broadcastTitle(event.getServer(), dimName + " теперь разблокирован!");
                config.wasNetherLocked = false;
                configChanged = true;
            }

            if (config.wasEndLocked && !currentEndLocked) {
                String dimName = "Край";
                broadcastActionBar(event.getServer(), dimName + " теперь разблокирован!", "green");
                broadcastTitle(event.getServer(), dimName + " теперь разблокирован!");
                config.wasEndLocked = false;
                configChanged = true;
            }

            // Обновляем состояние блокировок
            if (config.wasNetherLocked != currentNetherLocked) {
                config.wasNetherLocked = currentNetherLocked;
                configChanged = true;
            }

            if (config.wasEndLocked != currentEndLocked) {
                config.wasEndLocked = currentEndLocked;
                configChanged = true;
            }

            // Ежедневные уведомления
            if (lastNotification == null ||
                    !lastNotification.toLocalDate().toString().equals(today)) {

                if (netherLocked != null && now.isBefore(netherLocked)) {
                    long daysLeft = ChronoUnit.DAYS.between(now, netherLocked) + 1;
                    String message = "Незер будет разблокирован через " + daysLeft + " дн.";
                    broadcastActionBar(event.getServer(), message, "red");
                }

                if (endLocked != null && now.isBefore(endLocked)) {
                    long daysLeft = ChronoUnit.DAYS.between(now, endLocked) + 1;
                    String message = "Край будет разблокирован через " + daysLeft + " дн.";
                    broadcastActionBar(event.getServer(), message, "red");
                }

                config.setLastNotificationDate(now);
                configChanged = true;
            }

            if (configChanged) {
                config.save();
            }
        }
    }

    public static void broadcastActionBar(MinecraftServer server, String message, String color) {
        int colorValue = switch (color.toLowerCase()) {
            case "green" -> 0x55FF55;
            case "red" -> 0xFF5555;
            case "yellow" -> 0xFFFF55;
            default -> 0xFFFFFF;
        };

        Component component = Component.literal(message).withStyle(style -> style.withColor(colorValue));

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.displayClientMessage(component, true);
        }
    }

    public static void broadcastMessage(MinecraftServer server, String message) {
        Component component = Component.literal(message);
        server.getPlayerList().broadcastSystemMessage(component, false);
    }

    /**
     * Отправляет title уведомление всем игрокам
     * Использует system message с жирным зеленым текстом для лучшей видимости
     */
    public static void broadcastTitle(MinecraftServer server, String title) {
        Component titleComponent = Component.literal(title)
                .withStyle(style -> style.withColor(ChatFormatting.GREEN).withBold(true));
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            // Отправляем как system message для видимости в чате
            player.sendSystemMessage(titleComponent);
            // Также отправляем через actionbar для постоянной видимости над хотбаром
            player.displayClientMessage(titleComponent, true);
        }
    }
}
