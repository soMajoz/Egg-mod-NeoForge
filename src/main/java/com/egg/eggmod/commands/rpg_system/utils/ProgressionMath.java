package com.egg.eggmod.commands.rpg_system.utils;

public class ProgressionMath {

    // --- EGG LEVEL (Глобальный) ---
    // Формула: Base * (Multiplier ^ Level)
    // Уровень 1: 0 XP
    // Уровень 2: 100 XP
    // Уровень 3: 250 XP
    // Уровень 10: ~5,000 XP
    public static int getEggLevel(long xp) {
        if (xp <= 0) return 1;
        // Реверс формулы: XP = 100 * (1.5 ^ (Lvl-1))
        // Lvl = log_1.5(XP / 100) + 1
        double logBase1_5 = Math.log(xp / 100.0) / Math.log(1.5);
        int level = (int) Math.floor(logBase1_5) + 2;
        return Math.max(1, level);
    }

    public static long getXpForEggLevel(int level) {
        if (level <= 1) return 0;
        return (long) (100 * Math.pow(1.5, level - 2));
    }

    // --- BESTIARY LEVEL (Мобы) ---
    // Макс уровень 25.
    // Lvl 1: 1 kill
    // Lvl 25: 500 kills (например)
    public static int getBestiaryLevel(int kills) {
        if (kills <= 0) return 0;
        if (kills >= 500) return 25; // Кап

        // Линейно-квадратичная зависимость, чтобы не было слишком жестко
        // Формула подгона: Kills = 2 * Level^2
        // Level = sqrt(Kills / 2)
        int level = (int) Math.sqrt(kills / 0.8);
        return Math.min(25, Math.max(0, level));
    }
}
