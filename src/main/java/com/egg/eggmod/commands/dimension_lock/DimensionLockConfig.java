package com.egg.eggmod.commands.dimension_lock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.neoforged.fml.loading.FMLPaths;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DimensionLockConfig {
    private static final String CONFIG_FILE = "eggaddons/dimension_locks.json";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public String netherLockedUntil;
    public String endLockedUntil;
    public String lastNotificationDate;
    public boolean wasNetherLocked;
    public boolean wasEndLocked;

    public DimensionLockConfig() {
        this.netherLockedUntil = null;
        this.endLockedUntil = null;
        this.lastNotificationDate = null;
        this.wasNetherLocked = false;
        this.wasEndLocked = false;
    }

    // Вспомогательные методы для работы с датами
    public LocalDateTime getNetherLockedUntil() {
        return parseDateTime(netherLockedUntil);
    }

    public void setNetherLockedUntil(LocalDateTime dateTime) {
        this.netherLockedUntil = formatDateTime(dateTime);
    }

    public LocalDateTime getEndLockedUntil() {
        return parseDateTime(endLockedUntil);
    }

    public void setEndLockedUntil(LocalDateTime dateTime) {
        this.endLockedUntil = formatDateTime(dateTime);
    }

    public LocalDateTime getLastNotificationDate() {
        return parseDateTime(lastNotificationDate);
    }

    public void setLastNotificationDate(LocalDateTime dateTime) {
        this.lastNotificationDate = formatDateTime(dateTime);
    }

    private LocalDateTime parseDateTime(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try {
            return LocalDateTime.parse(dateStr, FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(FORMATTER) : null;
    }

    public static DimensionLockConfig load() {
        Path configPath = FMLPaths.CONFIGDIR.get().resolve(CONFIG_FILE);

        if (!Files.exists(configPath)) {
            return new DimensionLockConfig();
        }

        try (FileReader reader = new FileReader(configPath.toFile())) {
            DimensionLockConfig config = GSON.fromJson(reader, DimensionLockConfig.class);
            return config != null ? config : new DimensionLockConfig();
        } catch (IOException e) {
            e.printStackTrace();
            return new DimensionLockConfig();
        }
    }

    public void save() {
        Path configPath = FMLPaths.CONFIGDIR.get().resolve(CONFIG_FILE);

        try (FileWriter writer = new FileWriter(configPath.toFile())) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static LocalDateTime parseTime(String timeStr) {
        if (timeStr == null || timeStr.length() < 2) return null;

        char unit = timeStr.charAt(timeStr.length() - 1);
        String valueStr = timeStr.substring(0, timeStr.length() - 1);

        try {
            int value = Integer.parseInt(valueStr);
            LocalDateTime now = LocalDateTime.now();

            switch (unit) {
                case 'd':
                    return now.plusDays(value);
                case 'h':
                    return now.plusHours(value);
                case 'm':
                    return now.plusMinutes(value);
                default:
                    return null;
            }
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String formatDate(LocalDateTime date) {
        if (date == null) return "неизвестно";

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy 'г.' HH:mm");
        return date.format(formatter)
                .replace("January", "января")
                .replace("February", "февраля")
                .replace("March", "марта")
                .replace("April", "апреля")
                .replace("May", "мая")
                .replace("June", "июня")
                .replace("July", "июля")
                .replace("August", "августа")
                .replace("September", "сентября")
                .replace("October", "октября")
                .replace("November", "ноября")
                .replace("December", "декабря");
    }
}
