package com.egg.eggmod;

import com.egg.eggmod.villager.TradeItemBans;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ServerConfig {
    private static final Logger LOG = LogUtils.getLogger();
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // Кэшируемое значение (доступно геймплею)
    public static volatile int FAULTY_TOTEM_CHANCE_VALUE = 60;

    public static final ModConfigSpec.IntValue FAULTY_TOTEM_CHANCE = BUILDER
            .comment("Chance for a faulty totem of undying to work.")
            .defineInRange("faultTotemChanceIntroduction", 60, 0, 100);

    private static List<? extends UnmodifiableConfig> defaultLimitsAoT() {
        java.util.ArrayList<UnmodifiableConfig> list = new java.util.ArrayList<>();
        list.add(entry("minecraft:sharpness", 4));
        list.add(entry("minecraft:unbreaking", 3));
        list.add(entry("minecraft:efficiency", 4));
        list.add(entry("minecraft:fortune", 3));
        list.add(entry("minecraft:silk_touch", 1));
        list.add(entry("minecraft:infinity", 1));
        list.add(entry("minecraft:protection", 4));
        list.add(entry("minecraft:power", 4));
        list.add(entry("minecraft:looting", 3));
        list.add(entry("minecraft:mending", 1));
        return list;
    }

    private static UnmodifiableConfig entry(String id, int firstDisallowed) {
        CommentedConfig c = CommentedConfig.inMemory();
        c.set("id", id);
        c.set("firstDisallowed", firstDisallowed);
        return c;
    }

    public static final ModConfigSpec.ConfigValue<List<? extends UnmodifiableConfig>> LIMITS_TABLE =
            BUILDER
                    .comment(
                            "Array of tables; each entry has 'id' and 'firstDisallowed'.",
                            "Example: [[enchanting.limits]] id=\"minecraft:sharpness\" firstDisallowed=4 bans 4+."
                    )
                    .defineListAllowEmpty(
                            java.util.List.of("enchanting", "limits"),
                            ServerConfig::defaultLimitsAoT,
                            o -> o instanceof UnmodifiableConfig u && u.get("id") instanceof String && u.get("firstDisallowed") instanceof Number
                    );

    private static java.util.List<? extends UnmodifiableConfig> defaultBannedItemsAoT() {
        var list = new java.util.ArrayList<UnmodifiableConfig>();
        list.add(bannedEntry("minecraft:diamond_chestplate"));
        list.add(bannedEntry("minecraft:diamond_helmet"));
        list.add(bannedEntry("minecraft:diamond_leggings"));
        list.add(bannedEntry("minecraft:diamond_boots"));
        list.add(bannedEntry("minecraft:golden_carrot"));
        list.add(bannedEntry("minecraft:diamond_pickaxe"));
        list.add(bannedEntry("minecraft:diamond_axe"));
        list.add(bannedEntry("minecraft:diamond_shovel"));
        list.add(bannedEntry("minecraft:diamond_hoe"));
        list.add(bannedEntry("minecraft:diamond_sword"));
        return list;
    }

    private static UnmodifiableConfig bannedEntry(String id) {
        CommentedConfig c = CommentedConfig.inMemory();
        c.set("id", id);
        return c;
    }

    // Вверху, рядом с другими define:
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends UnmodifiableConfig>> BANNED_ITEMS =
            BUILDER
                    .comment(
                            "Array of tables; each entry has 'id'.",
                            "Example: [[trades.banned_items]] id=\"minecraft:mending\" bans the result item in villager offers."
                    )
                    .defineListAllowEmpty(
                            java.util.List.of("trades", "banned_items"),
                            ServerConfig::defaultBannedItemsAoT,
                            o -> o instanceof UnmodifiableConfig u && u.get("id") instanceof String
                    );

    static final ModConfigSpec SPEC = BUILDER.build();

    public static final Map<ResourceLocation, Integer> ENCHANT_LIMITS = new ConcurrentHashMap<>();

    private ServerConfig() {}

    public static void onLoad(ModConfigEvent.Loading e) {
        if (e.getConfig().getSpec() != SPEC) return; // [web:98]
        FAULTY_TOTEM_CHANCE_VALUE = FAULTY_TOTEM_CHANCE.get(); // [web:98]
        LOG.info("[ServerConfig] faultyTotemChanceIntroduction = {}", FAULTY_TOTEM_CHANCE_VALUE); // [web:98]
        rebuildEnchantLimits(); // [web:98]
        rebuildBannedItems();   // новый шаг — выгрузка предметов [web:98]
    }

    public static void onReload(ModConfigEvent.Reloading e) {
        if (e.getConfig().getSpec() != SPEC) return; // [web:98]
        FAULTY_TOTEM_CHANCE_VALUE = FAULTY_TOTEM_CHANCE.get(); // [web:98]
        LOG.info("[ServerConfig] (reload) faultyTotemChanceIntroduction = {}", FAULTY_TOTEM_CHANCE_VALUE); // [web:98]
        rebuildEnchantLimits(); // [web:98]
        rebuildBannedItems();   // [web:98]
    }

    public static void rebuildEnchantLimits() {
        var tmp = new java.util.HashMap<net.minecraft.resources.ResourceLocation,Integer>();
        var list = LIMITS_TABLE.get(); // List<? extends UnmodifiableConfig>
        int ok = 0, bad = 0;
        for (UnmodifiableConfig u : list) {
            Object idObj = u.get("id");
            Object capObj = u.get("firstDisallowed");
            try {
                var id = net.minecraft.resources.ResourceLocation.parse(String.valueOf(idObj));
                int cap = Math.max(0, ((Number) capObj).intValue());
                tmp.put(id, cap);
                ok++;
            } catch (Exception ex) {
                bad++;
            }
        }
        ENCHANT_LIMITS.clear();
        ENCHANT_LIMITS.putAll(tmp);
        LOG.info("[ServerConfig] Enchant limits parsed: {} ok, {} invalid", ok, bad);
    }

    public static void rebuildBannedItems() {
        var list = BANNED_ITEMS.get(); // List<? extends UnmodifiableConfig> [web:98]
        var out = new java.util.LinkedHashSet<net.minecraft.resources.ResourceLocation>(); // сохраняем порядок [web:98]
        int ok = 0, bad = 0;
        for (UnmodifiableConfig u : list) {
            Object idObj = u.get("id"); // поле 'id' в AoT [web:98]
            if (idObj == null) { bad++; continue; } // [web:98]
            try {
                var id = net.minecraft.resources.ResourceLocation.parse(String.valueOf(idObj)); // строгая проверка [web:212][web:191]
                out.add(id); // [web:98]
                ok++;
            } catch (Exception ex) {
                bad++;
            }
        }
        TradeItemBans.setAll(out); // применяем бан‑список [web:98]
        LOG.info("[ServerConfig] Banned trade items parsed: {} ok, {} invalid", ok, bad); // [web:98]
    }
}