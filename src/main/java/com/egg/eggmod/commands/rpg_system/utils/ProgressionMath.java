package com.egg.eggmod.commands.rpg_system.utils;

import com.egg.eggmod.advancements.EggCriteriaTriggers;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.chat_feature.PlayerNameHandler;
import com.egg.eggmod.networking.rpg_system.LevelUpPayload;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import com.egg.eggmod.networking.rpg_system.XpGainPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Objects;

public class ProgressionMath {

    // --- EGG LEVEL (GLOBAL) ---
    // Формула: 100 XP на каждый уровень.
    public static int getEggLevel(long xp) {
        if (xp < 0) return 1;
        return (int) (xp / 100) + 1;
    }

    public static long getXpForEggLevel(int level) {
        if (level <= 1) return 0;
        return (long) (level - 1) * 100;
    }

    // --- SKILL LEVEL ---
    public static int getSkillLevel(long xp) {
        if (xp <= 0) return 0;
        int level = (int) Math.sqrt(xp / 400.0);
        return Math.min(level, 50);
    }

    public static long getXpForSkillLevel(int level) {
        return 400L * level * level;
    }

    // --- BESTIARY LEVEL ---
    public static int getBestiaryLevel(int kills) {
        if (kills <= 0) return 0;
        int level = (int) Math.sqrt(kills / 17.6);
        return Math.min(level, 25);
    }

    public static int getKillsForLevel(int level) {
        return (int) (17.6 * level * level);
    }

    // --- TRADING LEVEL ---
    public static int getTradingLevel(long xp) {
        if (xp <= 0) return 0;
        int level = (int) Math.sqrt(xp / 24.0);
        return Math.min(level, 25);
    }

    public static long getXpForTradingLevel(int level) {
        return 24L * level * level;
    }

    public static int getTradingSlots(int level) {
        return 3 + (level / 2);
    }

    // --- UTILITIES ---

    /**
     * Проверяет повышение уровня навыка и выдает награду.
     */
    public static void checkAndRewardSkillLevelUp(ServerPlayer player, PlayerProgression progression, int oldLevel, int newLevel, String skillDisplayName) {
        if (newLevel <= oldLevel) return;

        if (Objects.equals(skillDisplayName, "Навык Майнинга")) {
            EggCriteriaTriggers.SKILL_LEVEL.get().trigger(player, "mining", newLevel);
        }
        if (Objects.equals(skillDisplayName, "Навык Боя")) {
            EggCriteriaTriggers.SKILL_LEVEL.get().trigger(player, "combat", newLevel);
        }
        if (Objects.equals(skillDisplayName, "Навык Фермерства")) {
            EggCriteriaTriggers.SKILL_LEVEL.get().trigger(player, "farming", newLevel);
        }
        if (Objects.equals(skillDisplayName, "Навык Рыбалки")) {
            EggCriteriaTriggers.SKILL_LEVEL.get().trigger(player, "fishing", newLevel);
        }
        if (Objects.equals(skillDisplayName, "Навык Торговли")) {
            EggCriteriaTriggers.SKILL_LEVEL.get().trigger(player, "trading", newLevel);
        }

        // 1. Пакет для визуализации (gui/toast на клиенте)
        PacketDistributor.sendToPlayer(player, new LevelUpPayload(newLevel, skillDisplayName));

        // 2. Звук (ИСПРАВЛЕНО: теперь приватный и более приятный, вместо громкого UI_TOAST)
        player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.2f);

        // 3. Расчет награды
        int totalReward = 0;
        for (int lvl = oldLevel + 1; lvl <= newLevel; lvl++) {
            int reward = (lvl % 5 == 0) ? 100 : 50;
            totalReward += reward;
        }

        // 4. Выдача награды
        if (totalReward > 0) {
            addGlobalXpWithCheck(player, progression, totalReward);

            player.sendSystemMessage(
                    Component.literal("§a+ " + totalReward + " Global XP за " + (newLevel - oldLevel) + " уровней навыка!")
            );
        }
    }

    /**
     * Добавляет глобальный опыт и обрабатывает Global Level Up.
     */
    public static void addGlobalXpWithCheck(ServerPlayer player, PlayerProgression progression, long amount) {
        long oldXp = progression.getEggXp();
        int oldLvl = getEggLevel(oldXp);

        progression.addEggXp(amount);

        // Пакет анимации получения XP
        PacketDistributor.sendToPlayer(player, new XpGainPayload(amount, progression.getEggXp()));

        int newLvl = getEggLevel(progression.getEggXp());

        // Если уровень повысился
        if (newLvl > oldLvl) {
            // Пакет Level Up
            PacketDistributor.sendToPlayer(player, new LevelUpPayload(newLvl, "Общий Уровень"));

            EggCriteriaTriggers.GLOBAL_LEVEL.get().trigger(player, newLvl);

            // Звук (ИСПРАВЛЕНО: приватный)
            player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.0f);

            // Синхронизация данных
            PacketDistributor.sendToPlayer(player, new SyncDataPayload(
                    progression.getEggXp(),
                    progression.getSkillXpMap(),
                    progression.getMobKillsMap()
            ));

            // Сообщение в чат (Красивое)
//            ChatFormatting color = PlayerNameHandler.getLevelColor(newLvl);
//            player.sendSystemMessage(
//                    Component.literal("§6§lУРОВЕНЬ ПОВЫШЕН! §r§eТеперь у вас ")
//                            .append(Component.literal(String.valueOf(newLvl)).withStyle(color))
//                            .append(" уровень!")
//            );

            // ИСПРАВЛЕНО: Используем наш метод из PlayerNameHandler для полного обновления (ник + таб)
            PlayerNameHandler.refreshPlayer(player);
        }
    }
}
