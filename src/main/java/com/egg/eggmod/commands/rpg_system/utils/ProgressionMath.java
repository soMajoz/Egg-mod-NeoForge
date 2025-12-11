package com.egg.eggmod.commands.rpg_system.utils;

public class ProgressionMath {

    // --- EGG LEVEL (Глобальный Уровень) ---
    // Формула: Экспоненциальная (как раньше)
    public static int getEggLevel(long xp) {
        if (xp < 100) return 1;
        // Level = log_1.5(XP / 100) + 2
        return (int) (Math.log(xp / 100.0) / Math.log(1.5)) + 2;
    }

    public static long getXpForEggLevel(int level) {
        if (level <= 1) return 0;
        return (long) (100 * Math.pow(1.5, level - 2));
    }

    // --- SKILL LEVEL (Навыки: Mining, Combat...) ---
    // Hypixel-style упрощенная кривая (до 50 уровня)
    // Формула: XP = 100 * Level^2
    // Обратная: Level = sqrt(XP / 100)
    public static int getSkillLevel(long xp) {
        if (xp <= 0) return 0;
        int level = (int) Math.sqrt(xp / 100.0);
        return Math.min(level, 50); // Максимум 50 уровней
    }

    // Сколько всего XP нужно для достижения уровня N
    public static long getXpForSkillLevel(int level) {
        return 100L * level * level;
    }

    // --- BESTIARY LEVEL (Бестиарий) ---
    // Макс уровень 25.
    // Формула: Kills = 10 * Level^1.5
    // Ур 1 = 10 киллов
    // Ур 5 = ~110 киллов
    // Ур 25 = ~1250 киллов
    public static int getBestiaryLevel(int kills) {
        if (kills <= 0) return 0;
        // Level = (Kills / 10)^(1/1.5) -> (Kills/10)^(0.666)
        int level = (int) Math.pow(kills / 10.0, 1.0 / 1.5);
        return Math.min(level, 25); // Кап 25 уровней
    }

    // Сколько всего киллов нужно для уровня N
    public static int getKillsForLevel(int level) {
        return (int) (10 * Math.pow(level, 1.5));
    }
}
