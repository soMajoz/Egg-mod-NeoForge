package com.egg.eggmod.attachments.base_server;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

public class WorldSetupData extends SavedData {
    private boolean setupDone = false;

    // Метод получения данных (или создания новых)
    public static WorldSetupData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(
                        WorldSetupData::new,
                        WorldSetupData::load,
                        DataFixTypes.LEVEL
                ),
                "egg_world_setup" // Имя файла: egg_world_setup.dat
        );
    }

    public boolean isSetupDone() {
        return setupDone;
    }

    public void setSetupDone(boolean done) {
        this.setupDone = done;
        this.setDirty(); // Помечаем для сохранения на диск
    }

    // Загрузка из NBT
    public static WorldSetupData load(CompoundTag tag, HolderLookup.Provider provider) {
        WorldSetupData data = new WorldSetupData();
        data.setupDone = tag.getBoolean("SetupDone");
        return data;
    }

    // Сохранение в NBT
    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putBoolean("SetupDone", setupDone);
        return tag;
    }
}
