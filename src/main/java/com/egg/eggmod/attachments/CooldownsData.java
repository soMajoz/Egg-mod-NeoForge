package com.egg.eggmod.attachments;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class CooldownsData implements INBTSerializable<CompoundTag> {
    private final Map<String, Long> dataMap = new HashMap<>();

    public CooldownsData() {}

    public Map<String, Long> getDataMap() {
        return dataMap;
    }

    public Optional<Long> getValue(String key) {
        return Optional.ofNullable(dataMap.get(key));
    }

    public void remove(String key) {
        dataMap.remove(key);
    }

    public void setValue(String key, Long value) {
        dataMap.put(key, value);
    }

    public void removeValue(String key) {
        dataMap.remove(key);
    }

    public boolean hasKey(String key) {
        return dataMap.containsKey(key);
    }

    public void clear() {
        dataMap.clear();
    }

    public int size() {
        return dataMap.size();
    }

    public boolean isEmpty() {
        return dataMap.isEmpty();
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<String, Long> entry : dataMap.entrySet()) {
            tag.putLong(entry.getKey(), entry.getValue());
        }
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        dataMap.clear();
        for (String key : tag.getAllKeys()) {
            if (tag.contains(key, Tag.TAG_LONG)) {
                dataMap.put(key, tag.getLong(key));
            }
        }
    }
}