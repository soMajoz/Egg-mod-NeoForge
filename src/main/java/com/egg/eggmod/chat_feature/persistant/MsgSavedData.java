package com.egg.eggmod.chat_feature.persistant;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MsgSavedData extends SavedData {
    // Ключ для сохранения в data-папке мира
    private static final String DATA_NAME = "msg_data";

    // Хранилище: K=Кому писали (UUID), V=Кто писал (UUID)
    private final Map<UUID, UUID> lastMessagers = new HashMap<>();

    // Метод для получения данных из уровня (обычно Overworld)
    public static MsgSavedData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(
                        MsgSavedData::new, // Конструктор для новых данных
                        MsgSavedData::load, // Метод загрузки
                        DataFixTypes.LEVEL // Тип фиксации данных (можно null или LEVEL)
                ), DATA_NAME);
    }

    // Конструктор по умолчанию
    public MsgSavedData() {}

    // Загрузка из NBT
    public static MsgSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        MsgSavedData data = new MsgSavedData();
        CompoundTag msgTag = tag.getCompound("MsgData");
        for (String key : msgTag.getAllKeys()) {
            try {
                UUID recipient = UUID.fromString(key);
                UUID sender = UUID.fromString(msgTag.getString(key));
                data.lastMessagers.put(recipient, sender);
            } catch (IllegalArgumentException ignored) {
                // Игнорируем некорректные UUID
            }
        }
        return data;
    }

    // Сохранение в NBT
    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        CompoundTag msgTag = new CompoundTag();
        lastMessagers.forEach((recipient, sender) ->
                msgTag.putString(recipient.toString(), sender.toString())
        );
        tag.put("MsgData", msgTag);
        return tag;
    }

    // API для команд
    public void setLastMessager(UUID recipient, UUID sender) {
        lastMessagers.put(recipient, sender);
        this.setDirty(); // Помечаем, что данные изменились и их надо сохранить на диск
    }

    public UUID getLastMessager(UUID recipient) {
        return lastMessagers.get(recipient);
    }
}
