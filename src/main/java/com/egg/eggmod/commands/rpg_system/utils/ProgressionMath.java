package com.egg.eggmod.commands.rpg_system.utils;

public class ProgressionMath {

    // --- EGG LEVEL (Глобальный Уровень) ---
    // НОВАЯ ФОРМУЛА: Линейная (100 XP за уровень)
    // 0 XP -> Lvl 1
    // 100 XP -> Lvl 2
    // 200 XP -> Lvl 3
    public static int getEggLevel(long xp) {
        if (xp < 0) return 1;
        return (int) (xp / 100) + 1;
    }

    // Сколько всего XP нужно для достижения уровня N
    // Lvl 2 -> 100 XP
    // Lvl 3 -> 200 XP
    public static long getXpForEggLevel(int level) {
        if (level <= 1) return 0;
        return (long) ((level - 1) * 100);
    }

    // --- SKILL LEVEL (Навыки) ---
    // Максимум: 50 уровень = 1,000,000 XP
    // Формула: XP = 400 * Level^2
    public static int getSkillLevel(long xp) {
        if (xp <= 0) return 0;
        // Обратная формула: Level = sqrt(XP / 400)
        int level = (int) Math.sqrt(xp / 400.0);
        return Math.min(level, 50); // Кап 50
    }

    public static long getXpForSkillLevel(int level) {
        // 400 * 50 * 50 = 1,000,000
        return 400L * level * level;
    }

    // --- BESTIARY LEVEL (Бестиарий) ---
    // Максимум: 25 уровень = 11,000 Убийств
    // Формула: Kills = 17.6 * Level^2
    public static int getBestiaryLevel(int kills) {
        if (kills <= 0) return 0;
        // Обратная формула: Level = sqrt(Kills / 17.6)
        int level = (int) Math.sqrt(kills / 17.6);
        return Math.min(level, 25); // Кап 25
    }

    public static int getKillsForLevel(int level) {
        // 17.6 * 25 * 25 = 11,000
        return (int) (17.6 * level * level);
    }
}
