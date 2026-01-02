package com.egg.eggmod.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Утилита для отслеживания блоков, поставленных игроком.
 * Используется для предотвращения фарма опыта за блоки, которые игрок сам поставил.
 */
public class PlacedBlockTracker {
    // Используем ConcurrentHashMap для потокобезопасности
    // Ключ: dimension + позиция блока (в виде строки для простоты)
    // Значение: UUID игрока, который поставил блок
    private static final Map<String, UUID> placedBlocks = new ConcurrentHashMap<>();

    /**
     * Регистрирует блок как поставленный игроком.
     * @param level Уровень, в котором был поставлен блок
     * @param pos Позиция блока
     * @param player Игрок, который поставил блок
     */
    public static void markAsPlaced(Level level, BlockPos pos, ServerPlayer player) {
        if (level instanceof ServerLevel && player != null) {
            String key = getKey(level, pos);
            placedBlocks.put(key, player.getUUID());
        }
    }

    /**
     * Регистрирует блок как поставленный игроком (без указания игрока, для обратной совместимости).
     * @param level Уровень, в котором был поставлен блок
     * @param pos Позиция блока
     */
    public static void markAsPlaced(Level level, BlockPos pos) {
        // Для обратной совместимости, но лучше использовать версию с игроком
        if (level instanceof ServerLevel) {
            String key = getKey(level, pos);
            // Используем null UUID как маркер "поставлен кем-то"
            placedBlocks.put(key, null);
        }
    }

    /**
     * Удаляет блок из списка поставленных (когда блок разрушен).
     * @param level Уровень, в котором был разрушен блок
     * @param pos Позиция блока
     */
    public static void removePlaced(Level level, BlockPos pos) {
        if (level instanceof ServerLevel) {
            String key = getKey(level, pos);
            placedBlocks.remove(key);
        }
    }

    /**
     * Проверяет, был ли блок поставлен игроком.
     * @param level Уровень, в котором находится блок
     * @param pos Позиция блока
     * @return true если блок был поставлен игроком, false если он был сгенерирован естественным образом
     */
    public static boolean wasPlacedByPlayer(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel)) {
            return false; // На клиенте всегда возвращаем false
        }
        String key = getKey(level, pos);
        return placedBlocks.containsKey(key);
    }

    /**
     * Проверяет, был ли блок поставлен конкретным игроком.
     * @param level Уровень, в котором находится блок
     * @param pos Позиция блока
     * @param player Игрок, для которого проверяется блок
     * @return true если блок был поставлен этим игроком (или кем-то, если UUID null), false в противном случае
     */
    public static boolean wasPlacedByPlayer(Level level, BlockPos pos, ServerPlayer player) {
        if (!(level instanceof ServerLevel) || player == null) {
            return false;
        }
        String key = getKey(level, pos);
        // Если ключа нет в трекере, блок не был поставлен игроком
        if (!placedBlocks.containsKey(key)) {
            return false;
        }
        UUID placedBy = placedBlocks.get(key);
        // Если UUID null, значит блок был поставлен кем-то (старая версия без указания игрока)
        // В этом случае для безопасности считаем, что блок был поставлен, чтобы предотвратить фарм
        // Если UUID не null, проверяем, что это тот же игрок
        return placedBy == null || placedBy.equals(player.getUUID());
    }

    /**
     * Генерирует уникальный ключ для блока на основе уровня и позиции.
     * @param level Уровень
     * @param pos Позиция
     * @return Уникальный ключ в виде строки
     */
    private static String getKey(Level level, BlockPos pos) {
        // Используем dimension ID и позицию для создания уникального ключа
        return level.dimension().location().toString() + ":" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    /**
     * Очищает все отслеживаемые блоки (для отладки или при необходимости).
     */
    public static void clearAll() {
        placedBlocks.clear();
    }

    /**
     * Возвращает количество отслеживаемых блоков (для отладки).
     * @return Количество блоков в трекере
     */
    public static int getTrackedCount() {
        return placedBlocks.size();
    }
}

