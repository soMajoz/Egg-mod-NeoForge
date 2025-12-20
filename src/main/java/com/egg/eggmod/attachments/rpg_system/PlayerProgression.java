package com.egg.eggmod.attachments.rpg_system;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.HashMap;
import java.util.Map;

public class PlayerProgression implements INBTSerializable<CompoundTag> {

    // Хранилища данных
    private final Map<String, Integer> mobKills = new HashMap<>();
    private final Map<String, Boolean> firstKillClaimed = new HashMap<>();
    private final Map<String, Long> skillXp = new HashMap<>(); // Mining, Combat, etc.

    private long eggXp = 0; // Глобальный уровень

    // --- БЕСТИАРИЙ ---
    public void addKill(String mobId) {
        mobKills.merge(mobId, 1, Integer::sum);
    }

    public int getKills(String mobId) {
        return mobKills.getOrDefault(mobId, 0);
    }

    // Геттер всей карты (нужен для SyncDataPayload)
    public Map<String, Integer> getMobKillsMap() {
        return mobKills;
    }

    public boolean hasClaimedFirstKill(String mobId) {
        return firstKillClaimed.getOrDefault(mobId, false);
    }

    public void setClaimedFirstKill(String mobId) {
        firstKillClaimed.put(mobId, true);
    }

    private boolean showAdvancements = true; // По умолчанию включено

    // --- Геттеры и Сеттеры ---

    public boolean isShowAdvancements() {
        return showAdvancements;
    }

    public void setShowAdvancements(boolean show) {
        this.showAdvancements = show;
    }

    // --- ГЛОБАЛЬНЫЙ ОПЫТ ---
    public long getEggXp() { return eggXp; }
    public void setEggXp(long xp) { this.eggXp = xp; }
    public void addEggXp(long amount) { this.eggXp += amount; }

    // --- НАВЫКИ ---
    public long getSkillXp(String skillId) {
        return skillXp.getOrDefault(skillId, 0L);
    }

    public void addSkillXp(String skillId, long amount) {
        skillXp.merge(skillId, amount, Long::sum);
    }

    // Геттер всей карты навыков
    public Map<String, Long> getSkillXpMap() {
        return skillXp;
    }

    // Формула уровня навыка (например, линейная: 500 XP = 1 уровень)
    public int getSkillLevel(String skillId) {
        long xp = getSkillXp(skillId);
        return (int) (xp / 500) + 1;
    }

    // --- СЕРИАЛИЗАЦИЯ (Сохранение в NBT) ---
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();

        // 1. Бестиарий (Kills)
        CompoundTag killsTag = new CompoundTag();
        mobKills.forEach(killsTag::putInt);
        tag.put("MobKills", killsTag);

        // 2. Первая кровь
        ListTag firstKillList = new ListTag();
        firstKillClaimed.forEach((id, claimed) -> {
            if(claimed) firstKillList.add(StringTag.valueOf(id));
        });
        tag.put("FirstKillClaims", firstKillList);

        // 3. Глобальный опыт
        tag.putLong("EggXP", eggXp);

        // 4. Навыки
        CompoundTag skillsTag = new CompoundTag();
        skillXp.forEach(skillsTag::putLong);
        tag.put("Skills", skillsTag);

        tag.putBoolean("ShowAdvancements", showAdvancements);

        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        if (tag.contains("MobKills")) {
            CompoundTag killsTag = tag.getCompound("MobKills");
            for (String key : killsTag.getAllKeys()) {
                mobKills.put(key, killsTag.getInt(key));
            }
        }
        if (tag.contains("FirstKillClaims")) {
            ListTag list = tag.getList("FirstKillClaims", Tag.TAG_STRING);
            for (Tag t : list) {
                firstKillClaimed.put(t.getAsString(), true);
            }
        }
        if (tag.contains("EggXP")) {
            eggXp = tag.getLong("EggXP");
        }
        if (tag.contains("Skills")) {
            CompoundTag skillsTag = tag.getCompound("Skills");
            for (String key : skillsTag.getAllKeys()) {
                skillXp.put(key, skillsTag.getLong(key));
            }
        }

        if (tag.contains("ShowAdvancements")) {
            this.showAdvancements = tag.getBoolean("ShowAdvancements");
        }
    }
}
