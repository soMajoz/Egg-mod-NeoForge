package com.egg.eggmod.enchantment;

import com.egg.eggmod.ServerConfig;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.Holder;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;


public final class EnchantLimits {
    // 0 = полный запрет (если используется семантика "первый запрещённый уровень", значение 1 фактически банит все уровни)
    public static final int BAN = 0;

    // Экспорт карты ограничений как "final"-поля: это неизменяемое представление над кэшем из конфига.
    // При перезагрузке конфига EnchantConfig.LIMITS меняется, а это представление видит актуальные данные.
    public static final Map<ResourceLocation, Integer> FORBIDDEN_IDS =
            Collections.unmodifiableMap(ServerConfig.ENCHANT_LIMITS);

    private EnchantLimits() {}

    // Явный запрет по id: cap<=BAN — трактуем как полный запрет.
    public static boolean isBanned(ResourceLocation id) {
        Integer cap = FORBIDDEN_IDS.get(id); // ключи — ResourceLocation (registry name) [web:213][web:212]
        return cap != null && cap <= BAN; // BAN=0; при политике "первый запрещённый уровень" используйте <=1
    }

    // Удалить оффер, если cap<=BAN либо (при "первый запрещённый уровень") level >= cap.
    public static boolean shouldRemove(Holder<Enchantment> holder, int level) {
        Optional<ResourceKey<Enchantment>> keyOpt = holder.unwrapKey();
        if (keyOpt.isEmpty()) return false;
        Integer cap = FORBIDDEN_IDS.get(keyOpt.get().location());
        return cap != null && level >= cap; // «первый запрещённый» [web:52]
    }

    // Обрезать уровень: для "макс. допустимого" cap => min(level, cap); для "первого запрещённого" cap => min(level, cap-1).
    public static int clampLevel(Holder<Enchantment> holder, int level) {
        Optional<ResourceKey<Enchantment>> keyOpt = holder.unwrapKey();
        if (keyOpt.isEmpty()) return level;
        Integer cap = FORBIDDEN_IDS.get(keyOpt.get().location());
        if (cap == null) return level;
        int maxAllowed = cap - 1;
        return maxAllowed <= 0 ? level : Math.min(level, maxAllowed); // обрезка под «cap-1» [web:52]
    }
}