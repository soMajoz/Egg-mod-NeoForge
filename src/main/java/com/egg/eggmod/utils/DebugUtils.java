package com.egg.eggmod.utils;

import com.egg.eggmod.ClientConfig;
import com.egg.eggmod.ServerConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

/**
 * Утилита для дебага с разделением на серверную и клиентскую стороны.
 * Серверный дебаг активируется через ServerConfig, клиентский - через ClientConfig.
 */
public class DebugUtils {
    private static final Logger LOGGER = LogUtils.getLogger();
    
    /**
     * Проверяет, включен ли серверный дебаг.
     * @return true если серверный дебаг включен
     */
    public static boolean isServerDebugEnabled() {
        try {
            return ServerConfig.SERVER_DEBUG_ENABLED.get();
        } catch (IllegalStateException e) {
            // Конфиг еще не загружен, возвращаем false
            return false;
        }
    }
    
    /**
     * Проверяет, включен ли клиентский дебаг.
     * @return true если клиентский дебаг включен
     */
    public static boolean isClientDebugEnabled() {
        try {
            return ClientConfig.INSTANCE.clientDebugEnabled.get();
        } catch (IllegalStateException e) {
            // Конфиг еще не загружен, возвращаем false
            return false;
        }
    }
    
    /**
     * Логирует серверное сообщение дебага.
     * @param message сообщение для логирования
     */
    public static void serverDebug(String message) {
        if (isServerDebugEnabled()) {
            LOGGER.debug("[ServerDebug] {}", message);
        }
    }
    
    /**
     * Логирует серверное сообщение дебага с форматированием.
     * @param format формат строки
     * @param args аргументы для форматирования
     */
    public static void serverDebug(String format, Object... args) {
        if (isServerDebugEnabled()) {
            LOGGER.debug("[ServerDebug] {}", String.format(format, args));
        }
    }
    
    /**
     * Логирует серверное информационное сообщение дебага.
     * @param message сообщение для логирования
     */
    public static void serverDebugInfo(String message) {
        if (isServerDebugEnabled()) {
            LOGGER.info("[ServerDebug] {}", message);
        }
    }
    
    /**
     * Логирует серверное информационное сообщение дебага с форматированием.
     * @param format формат строки
     * @param args аргументы для форматирования
     */
    public static void serverDebugInfo(String format, Object... args) {
        if (isServerDebugEnabled()) {
            LOGGER.info("[ServerDebug] {}", String.format(format, args));
        }
    }
    
    /**
     * Логирует серверное предупреждение дебага.
     * @param message сообщение для логирования
     */
    public static void serverDebugWarn(String message) {
        if (isServerDebugEnabled()) {
            LOGGER.warn("[ServerDebug] {}", message);
        }
    }
    
    /**
     * Логирует серверное предупреждение дебага с форматированием.
     * @param format формат строки
     * @param args аргументы для форматирования
     */
    public static void serverDebugWarn(String format, Object... args) {
        if (isServerDebugEnabled()) {
            LOGGER.warn("[ServerDebug] {}", String.format(format, args));
        }
    }
    
    /**
     * Логирует серверное сообщение об ошибке дебага.
     * @param message сообщение для логирования
     * @param throwable исключение (может быть null)
     */
    public static void serverDebugError(String message, Throwable throwable) {
        if (isServerDebugEnabled()) {
            if (throwable != null) {
                LOGGER.error("[ServerDebug] {}", message, throwable);
            } else {
                LOGGER.error("[ServerDebug] {}", message);
            }
        }
    }
    
    /**
     * Отправляет серверное сообщение дебага игроку (если он имеет права).
     * @param player игрок для отправки сообщения
     * @param message сообщение
     */
    public static void serverDebugToPlayer(ServerPlayer player, String message) {
        if (isServerDebugEnabled() && player != null) {
            player.sendSystemMessage(Component.literal("§8[ServerDebug] §7" + message));
        }
    }
    
    /**
     * Отправляет серверное сообщение дебага игроку с форматированием.
     * @param player игрок для отправки сообщения
     * @param format формат строки
     * @param args аргументы для форматирования
     */
    public static void serverDebugToPlayer(ServerPlayer player, String format, Object... args) {
        if (isServerDebugEnabled() && player != null) {
            serverDebugToPlayer(player, String.format(format, args));
        }
    }
    
    /**
     * Логирует клиентское сообщение дебага.
     * @param message сообщение для логирования
     */
    public static void clientDebug(String message) {
        if (isClientDebugEnabled()) {
            LOGGER.debug("[ClientDebug] {}", message);
        }
    }
    
    /**
     * Логирует клиентское сообщение дебага с форматированием.
     * @param format формат строки
     * @param args аргументы для форматирования
     */
    public static void clientDebug(String format, Object... args) {
        if (isClientDebugEnabled()) {
            LOGGER.debug("[ClientDebug] {}", String.format(format, args));
        }
    }
    
    /**
     * Логирует клиентское информационное сообщение дебага.
     * @param message сообщение для логирования
     */
    public static void clientDebugInfo(String message) {
        if (isClientDebugEnabled()) {
            LOGGER.info("[ClientDebug] {}", message);
        }
    }
    
    /**
     * Логирует клиентское информационное сообщение дебага с форматированием.
     * @param format формат строки
     * @param args аргументы для форматирования
     */
    public static void clientDebugInfo(String format, Object... args) {
        if (isClientDebugEnabled()) {
            LOGGER.info("[ClientDebug] {}", String.format(format, args));
        }
    }
    
    /**
     * Логирует клиентское предупреждение дебага.
     * @param message сообщение для логирования
     */
    public static void clientDebugWarn(String message) {
        if (isClientDebugEnabled()) {
            LOGGER.warn("[ClientDebug] {}", message);
        }
    }
    
    /**
     * Логирует клиентское предупреждение дебага с форматированием.
     * @param format формат строки
     * @param args аргументы для форматирования
     */
    public static void clientDebugWarn(String format, Object... args) {
        if (isClientDebugEnabled()) {
            LOGGER.warn("[ClientDebug] {}", String.format(format, args));
        }
    }
    
    /**
     * Логирует клиентское сообщение об ошибке дебага.
     * @param message сообщение для логирования
     * @param throwable исключение (может быть null)
     */
    public static void clientDebugError(String message, Throwable throwable) {
        if (isClientDebugEnabled()) {
            if (throwable != null) {
                LOGGER.error("[ClientDebug] {}", message, throwable);
            } else {
                LOGGER.error("[ClientDebug] {}", message);
            }
        }
    }
}

