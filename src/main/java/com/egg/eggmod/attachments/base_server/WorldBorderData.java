package com.egg.eggmod.attachments.base_server;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Сохраняемые данные для отслеживания уникальных игроков, которые уже учтены для расширения границ мира.
 */
public class WorldBorderData extends SavedData {
    private final Set<UUID> countedPlayers = new HashSet<>();

    // Метод получения данных (или создания новых)
    public static WorldBorderData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(
                        WorldBorderData::new,
                        WorldBorderData::load,
                        DataFixTypes.LEVEL
                ),
                "egg_world_border" // Имя файла: egg_world_border.dat
        );
    }

    /**
     * Проверяет, был ли игрок уже учтен для расширения границ.
     *
     * @param playerUUID UUID игрока
     * @return true, если игрок уже был учтен
     */
    public boolean isPlayerCounted(UUID playerUUID) {
        return countedPlayers.contains(playerUUID);
    }

    /**
     * Добавляет игрока в список учтенных и помечает данные для сохранения.
     *
     * @param playerUUID UUID игрока
     */
    public void addCountedPlayer(UUID playerUUID) {
        countedPlayers.add(playerUUID);
        this.setDirty(); // Помечаем для сохранения на диск
    }

    /**
     * Получает количество учтенных игроков.
     *
     * @return количество уникальных игроков
     */
    public int getCountedPlayersCount() {
        return countedPlayers.size();
    }

    // Загрузка из NBT
    public static WorldBorderData load(CompoundTag tag, HolderLookup.Provider provider) {
        WorldBorderData data = new WorldBorderData();
        ListTag playersList = tag.getList("CountedPlayers", Tag.TAG_STRING);
        for (Tag playerTag : playersList) {
            try {
                UUID uuid = UUID.fromString(playerTag.getAsString());
                data.countedPlayers.add(uuid);
            } catch (IllegalArgumentException e) {
                // Игнорируем некорректные UUID
            }
        }
        return data;
    }

    // Сохранение в NBT
    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag playersList = new ListTag();
        for (UUID uuid : countedPlayers) {
            playersList.add(StringTag.valueOf(uuid.toString()));
        }
        tag.put("CountedPlayers", playersList);
        return tag;
    }
}

