package com.egg.eggmod.commands.rpg_system.utils;

import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.networking.rpg_system.LevelUpPayload;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import com.egg.eggmod.networking.rpg_system.XpGainPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;

public class ProgressionMath {

    // --- EGG LEVEL (GLOBAL) ---
    // Формула: 100 XP на каждый уровень.
    // 0 XP -> Lvl 1
    // 100 XP -> Lvl 2
    public static int getEggLevel(long xp) {
        if (xp < 0) return 1;
        return (int) (xp / 100) + 1;
    }

    public static long getXpForEggLevel(int level) {
        if (level <= 1) return 0;
        return (long) (level - 1) * 100;
    }

    // --- SKILL LEVEL (Mining, Combat, Fishing, Farming) ---
    // Макс уровень: 50
    // Формула: Level^2 * 400 = XP
    // Lvl 50 = 2500 * 400 = 1,000,000 XP
    public static int getSkillLevel(long xp) {
        if (xp <= 0) return 0;
        int level = (int) Math.sqrt(xp / 400.0);
        return Math.min(level, 50);
    }

    public static long getXpForSkillLevel(int level) {
        return 400L * level * level;
    }

    // --- BESTIARY LEVEL ---
    // Макс уровень: 25
    // Формула: Level^2 * 17.6 = Kills
    // Lvl 25 = 625 * 17.6 = 11,000 Kills
    public static int getBestiaryLevel(int kills) {
        if (kills <= 0) return 0;
        int level = (int) Math.sqrt(kills / 17.6);
        return Math.min(level, 25);
    }

    public static int getKillsForLevel(int level) {
        return (int) (17.6 * level * level);
    }

    // --- TRADING LEVEL ---
    // Макс уровень: 25
    // Формула: Level^2 * 24
    // Lvl 25 = 625 * 24 = 15,000 XP
    public static int getTradingLevel(long xp) {
        if (xp <= 0) return 0;
        int level = (int) Math.sqrt(xp / 24.0);
        return Math.min(level, 25);
    }

    public static long getXpForTradingLevel(int level) {
        return 24L * level * level;
    }

    // Слоты магазина: База 3 + (Level / 2)
    // Ур 0: 3 слота
    // Ур 2: 4 слота
    // ...
    // Ур 24: 15 слотов
    public static int getTradingSlots(int level) {
        return 3 + (level / 2);
    }

    // --- UTILITIES ---

    /**
     * Проверяет повышение уровня навыка и выдает награду за КАЖДЫЙ полученный уровень.
     * Используется в Fishing, Mining, Combat, Farming, Trading.
     *
     * Награда: 50 Global XP (обычный), 100 Global XP (кратный 5).
     */
    public static void checkAndRewardSkillLevelUp(ServerPlayer player, PlayerProgression progression, int oldLevel, int newLevel, String skillDisplayName) {
        if (newLevel <= oldLevel) return;

        // 1. Звук и Тост (один раз)
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
        PacketDistributor.sendToPlayer(player, new LevelUpPayload(newLevel, skillDisplayName));

        // 2. Цикл награждения за каждый уровень
        int totalReward = 0;
        for (int lvl = oldLevel + 1; lvl <= newLevel; lvl++) {
            // Обычный уровень: 50 XP, Юбилейный (кратный 5): 100 XP
            int reward = (lvl % 5 == 0) ? 100 : 50;
            totalReward += reward;
        }

        if (totalReward > 0) {
            addGlobalXpWithCheck(player, progression, totalReward);
            player.sendSystemMessage(Component.literal("§a+ " + totalReward + " Global XP за " + (newLevel - oldLevel) + " уровней навыка!"));
        }
    }

    /**
     * Добавляет глобальный опыт и обрабатывает Level Up (звук, хил, тост, обновление имени).
     */
    public static void addGlobalXpWithCheck(ServerPlayer player, PlayerProgression progression, long amount) {
        long oldXp = progression.getEggXp();
        int oldLvl = getEggLevel(oldXp);

        progression.addEggXp(amount);

        // Отправляем пакет получения опыта (визуализация)
        PacketDistributor.sendToPlayer(player, new XpGainPayload(amount, progression.getEggXp()));

        int newLvl = getEggLevel(progression.getEggXp());

        if (newLvl > oldLvl) {
            PacketDistributor.sendToPlayer(player, new LevelUpPayload(newLvl, "Общий Уровень"));

            // Хил и звук при левелапе
            player.setHealth(player.getMaxHealth());
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.0f);
        }

        // Синхронизация данных
        PacketDistributor.sendToPlayer(player, new SyncDataPayload(
                progression.getEggXp(),
                progression.getSkillXpMap(),
                progression.getMobKillsMap()
        ));

        // Обновляем префикс в табе/чате
        player.refreshDisplayName();
    }
}
