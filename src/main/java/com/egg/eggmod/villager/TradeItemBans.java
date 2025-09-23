package com.egg.eggmod.villager;

import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public final class TradeItemBans {
    private static final Set<ResourceLocation> BANNED = new LinkedHashSet<>(); // хранит актуальный бан‑список

    private TradeItemBans() {}

    public static Set<ResourceLocation> bannedIds() {
        return Collections.unmodifiableSet(BANNED); // внешний доступ «только чтение»
    }

    // Вызывается из ServerConfig.rebuildBannedItems()
    public static void setAll(Set<ResourceLocation> ids) {
        BANNED.clear();   // очистка перед обновлением
        BANNED.addAll(ids); // загрузка значений из конфига
    }

    public static boolean isBanned(ResourceLocation id) {
        return BANNED.contains(id); // проверка по ResourceLocation
    }
}
