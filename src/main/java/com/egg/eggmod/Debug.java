package com.egg.eggmod;

import com.egg.eggmod.utils.DebugUtils;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * @deprecated Используйте DebugUtils для дебага. Этот класс оставлен для обратной совместимости.
 */
@Deprecated
public class Debug {
    public static final boolean ENCHANTMENT = !FMLEnvironment.production;
    
    /**
     * Проверяет, включен ли серверный дебаг (через конфиг).
     */
    public static boolean isServerDebugEnabled() {
        return DebugUtils.isServerDebugEnabled();
    }
    
    /**
     * Проверяет, включен ли клиентский дебаг (через конфиг).
     */
    public static boolean isClientDebugEnabled() {
        return DebugUtils.isClientDebugEnabled();
    }
}
