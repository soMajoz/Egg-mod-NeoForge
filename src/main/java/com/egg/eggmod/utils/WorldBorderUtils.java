package com.egg.eggmod.utils;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.advancements.EggCriteriaTriggers;
import com.egg.eggmod.attachments.base_server.WorldBorderData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.border.WorldBorder;
import org.slf4j.Logger;

import java.util.UUID;

/**
 * Утилита для управления границами мира при входе уникальных игроков.
 */
public class WorldBorderUtils {
    private static final Logger LOGGER = Eggaddons.LOGGER;
    private static final double EXPANSION_AMOUNT = 500.0; // Расширение на 500 блоков

    /**
     * Расширяет границы мира на заданное количество блоков для нового уникального игрока.
     * Если игрок уже был учтен ранее, расширение не происходит.
     *
     * @param player Игрок, для которого нужно расширить границы
     * @return true, если границы были расширены, false если игрок уже был учтен
     */
    public static boolean expandBorderForNewPlayer(ServerPlayer player) {
        ServerLevel overworld = player.server.overworld();
        UUID playerUUID = player.getUUID();

        // Получаем данные о границах мира
        WorldBorderData borderData = WorldBorderData.get(overworld);

        // Проверяем, был ли игрок уже учтен
        if (borderData.isPlayerCounted(playerUUID)) {
            LOGGER.debug("Игрок {} уже был учтен для расширения границ мира.", player.getName().getString());
            return false;
        }

        // Получаем текущие границы мира
        WorldBorder border = overworld.getWorldBorder();
        double currentSize = border.getSize();
        double newSize = currentSize + EXPANSION_AMOUNT;

        // Расширяем границы мира
        border.setSize(newSize);

        // Добавляем игрока в список учтенных
        borderData.addCountedPlayer(playerUUID);

        // Отправляем сообщение игроку
        player.sendSystemMessage(Component.literal(
                String.format("§aГраницы мира расширены на %d блоков! Новый размер: %.0f блоков", 
                        (int) EXPANSION_AMOUNT, newSize)
        ));

        // Логируем действие
        LOGGER.info("Границы мира расширены для игрока {} (UUID: {}). Старый размер: {}, Новый размер: {}", 
                player.getName().getString(), playerUUID, currentSize, newSize);

        // Триггер достижения
        EggCriteriaTriggers.BORDER_EXPANSION.get().trigger(player);

        return true;
    }

    /**
     * Получает количество уникальных игроков, которые уже учтены для расширения границ.
     *
     * @param level Уровень мира
     * @return количество учтенных игроков
     */
    public static int getCountedPlayersCount(ServerLevel level) {
        WorldBorderData borderData = WorldBorderData.get(level);
        return borderData.getCountedPlayersCount();
    }
}

