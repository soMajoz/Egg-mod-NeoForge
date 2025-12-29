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

    public static volatile int FAULTY_TOTEM_CHANCE_VALUE = 60;

    public static final ModConfigSpec.IntValue FAULTY_TOTEM_CHANCE = BUILDER
            .comment("Chance for a faulty totem of undying to work.")
            .defineInRange("faultTotemChanceIntroduction", 60, 0, 100); // диапазон [0..100] [web:98]

    // --------- Enchant limits: List<String> "id=firstDisallowed" ----------
    private static List<String> defaultEnchantLimits() {
        return java.util.List.of(
                "minecraft:sharpness=4",
                "minecraft:unbreaking=3",
                "minecraft:efficiency=4",
                "minecraft:fortune=3",
                "minecraft:silk_touch=1",
                "minecraft:infinity=1",
                "minecraft:protection=4",
                "minecraft:power=4",
                "minecraft:looting=3",
                "minecraft:mending=1",
                "minecraft:impaling=4",
                "minecraft:quick_charge=3",
                "minecraft:lure=3",
                "minecraft:loyalty=3",
                "minecraft:knockback=2",
                "minecraft:density=4",
                "minecraft:piercing=4",
                "farmersdelight:backstabbing=3",
                "create:potato_recovery=3",
                "create:capacity=3"
        );
    }

    public static final ModConfigSpec.ConfigValue<List<? extends String>> LIMITS_LIST = BUILDER
            .comment(
                    "Enchant limits as 'namespace:id=firstDisallowedLevel'.",
                    "Example: 'minecraft:sharpness=4' bans 4+; 'minecraft:mending=1' bans all."
            )
            .defineListAllowEmpty(
                    java.util.List.of("enchanting", "limits"),
                    ServerConfig::defaultEnchantLimits,
                    o -> o instanceof String s && isValidEnchantLimit(s)
            ); // списки строк поддерживаются напрямую [web:98]

    // --------- Banned trade items: List<String> "id" ----------
    private static List<String> defaultBannedItems() {
        return java.util.List.of(
                "minecraft:diamond_chestplate",
                "minecraft:diamond_helmet",
                "minecraft:diamond_leggings",
                "minecraft:diamond_boots",
                "minecraft:golden_carrot",
                "minecraft:diamond_pickaxe",
                "minecraft:diamond_axe",
                "minecraft:diamond_shovel",
                "minecraft:diamond_hoe",
                "minecraft:diamond_sword"
        );
    }

    public static final ModConfigSpec.ConfigValue<List<? extends String>> BANNED_ITEMS_LIST = BUILDER
            .comment(
                    "Banned villager trade result items as 'namespace:id'.",
                    "Example: 'minecraft:mending'."
            )
            .defineListAllowEmpty(
                    java.util.List.of("trades", "banned_items"),
                    ServerConfig::defaultBannedItems,
                    o -> o instanceof String s && isValidId(s)
            ); // списки строк [web:98]

    static final ModConfigSpec SPEC = BUILDER.build(); // сборка SPEC [web:98]

    public static final Map<ResourceLocation, Integer> ENCHANT_LIMITS = new ConcurrentHashMap<>(); // кэш [web:98]

    private ServerConfig() {}

    // --------- Validators ----------
    private static boolean isValidId(String s) {
        String t = s.strip();
        try { ResourceLocation.parse(t); return true; } catch (Exception e) { return false; } // проверка id [web:191]
    }

    private static boolean isValidEnchantLimit(String s) {
        String t = s.strip();
        int eq = t.indexOf('=');
        if (eq <= 0 || eq == t.length() - 1) return false; // нужен "id=number" [web:98]
        String id = t.substring(0, eq).strip();
        String num = t.substring(eq + 1).strip();
        if (!isValidId(id)) return false; // валидный ResourceLocation [web:191]
        return NumberUtils.isParsable(num); // валидное число [web:98]
    }

    // --------- Lifecycle ----------
    public static void onLoad(ModConfigEvent.Loading e) {
        if (e.getConfig().getSpec() != SPEC) return; // сверка SPEC [web:98]
        FAULTY_TOTEM_CHANCE_VALUE = FAULTY_TOTEM_CHANCE.get(); // кэшируем IntValue [web:98]
        LOG.info("[ServerConfig] faultyTotemChanceIntroduction = {}", FAULTY_TOTEM_CHANCE_VALUE); // лог [web:98]
        rebuildEnchantLimits(); // парсинг enchant limits [web:98]
        rebuildBannedItems();   // парсинг banned items [web:98]
    }

    public static void onReload(ModConfigEvent.Reloading e) {
        if (e.getConfig().getSpec() != SPEC) return; // [web:98]
        FAULTY_TOTEM_CHANCE_VALUE = FAULTY_TOTEM_CHANCE.get(); // [web:98]
        LOG.info("[ServerConfig] (reload) faultyTotemChanceIntroduction = {}", FAULTY_TOTEM_CHANCE_VALUE); // [web:98]
        rebuildEnchantLimits(); // [web:98]
        rebuildBannedItems();   // [web:98]
    }

    // --------- Parsers ----------
    public static void rebuildEnchantLimits() {
        var tmp = new java.util.HashMap<ResourceLocation, Integer>(); // временная карта [web:98]
        int ok = 0, bad = 0; // счётчики [web:98]
        for (String raw : LIMITS_LIST.get()) { // чтение списка [web:98]
            if (raw == null) { bad++; continue; } // [web:98]
            String s = raw.strip();
            int eq = s.indexOf('=');
            if (eq <= 0 || eq == s.length() - 1) { bad++; continue; } // [web:98]
            String idStr = s.substring(0, eq).strip();
            String numStr = s.substring(eq + 1).strip();
            try {
                var id = ResourceLocation.parse(idStr); // строгий парсинг [web:191]
                int firstDisallowed = Integer.parseInt(numStr); // число [web:98]
                int cap = Math.max(0, firstDisallowed); // нормализуем [web:98]
                tmp.put(id, cap); ok++; // добавляем [web:98]
            } catch (Exception ex) {
                bad++; // ошибка [web:98]
            }
        }
        ENCHANT_LIMITS.clear(); // сброс [web:98]
        ENCHANT_LIMITS.putAll(tmp); // обновление кэша [web:98]
        LOG.info("[ServerConfig] Enchant limits parsed: {} ok, {} invalid", ok, bad); // итог [web:98]
    }

    public static void rebuildBannedItems() {
        var out = new java.util.LinkedHashSet<ResourceLocation>(); // порядок-стабильность [web:98]
        int ok = 0, bad = 0; // счётчики [web:98]
        for (String raw : BANNED_ITEMS_LIST.get()) { // список id [web:98]
            if (raw == null) { bad++; continue; } // [web:98]
            String s = raw.strip();
            try {
                var id = ResourceLocation.parse(s); // строгий парсинг [web:191]
                out.add(id); ok++; // добавление [web:98]
            } catch (Exception ex) {
                bad++; // ошибка [web:98]
            }
        }
        TradeItemBans.setAll(out); // применяем бан-список [web:98]
        LOG.info("[ServerConfig] Banned trade items parsed: {} ok, {} invalid", ok, bad); // итог [web:98]
    }
}