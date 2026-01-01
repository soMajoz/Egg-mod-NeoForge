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
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

public final class ServerConfig {
    private static final Logger LOG = LogUtils.getLogger();
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static volatile int FAULTY_TOTEM_CHANCE_VALUE = 60;

    public static final ModConfigSpec.IntValue FAULTY_TOTEM_CHANCE = BUILDER
            .comment("Chance for a faulty totem of undying to work.")
            .defineInRange("faultTotemChanceIntroduction", 60, 0, 100);

    public static final ModConfigSpec.BooleanValue SERVER_DEBUG_ENABLED = BUILDER
            .comment("Enable server-side debug logging. This will log debug information for all server-side functionality.")
            .define("debug.enabled", false);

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
            );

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
            );

    // --------- Banned recipes: List<String> "id" ----------
    // Добавляем кэш для рецептов, который будет использовать RecipeRemover
    public static final Set<ResourceLocation> BANNED_RECIPE_IDS = new HashSet<>();

    private static List<String> defaultBannedRecipes() {
        return java.util.List.of(
                "endrem:exotic_eye",
                "minecraft:netherite_scrap_from_blasting",
                "minecraft:diamond_from_blasting_deepslate_diamond_ore",
                "minecraft:diamond_from_blasting_diamond_ore",
                "minecraft:diamond_from_smelting_deepslate_diamond_ore",
                "minecraft:diamond_from_smelting_diamond_ore",
                "create:crushing/diamond_horse_armor",
                "create:crushing/diamond_ore",
                "create:crushing/deepslate_diamond_ore",
                "advancednetherite:netherite_iron_ingot",
                "advancednetherite:netherite_gold_ingot",
                "advancednetherite:netherite_emerald_ingot",
                "advancednetherite:netherite_diamond_ingot",
                "endrem:witch_eye",
                "endrem:undead_eye",
                "minecraft:golden_carrot",
                "minecraft:lodestone",
                "advancednetherite:lodestone",
                "naturescompass:natures_compass",
                "advancednetherite:netherite_iron_helmet_smithing",
                "advancednetherite:netherite_gold_helmet_smithing",
                "advancednetherite:netherite_emerald_helmet_smithing",
                "advancednetherite:netherite_diamond_helmet_smithing",
                "advancednetherite:netherite_iron_chestplate_smithing",
                "advancednetherite:netherite_gold_chestplate_smithing",
                "advancednetherite:netherite_emerald_chestplate_smithing",
                "advancednetherite:netherite_diamond_chestplate_smithing",
                "advancednetherite:netherite_iron_leggings_smithing",
                "advancednetherite:netherite_gold_leggings_smithing",
                "advancednetherite:netherite_emerald_leggings_smithing",
                "advancednetherite:netherite_diamond_leggings_smithing",
                "advancednetherite:netherite_iron_boots_smithing",
                "advancednetherite:netherite_gold_boots_smithing",
                "advancednetherite:netherite_emerald_boots_smithing",
                "advancednetherite:netherite_diamond_boots_smithing",
                "advancednetherite:netherite_iron_sword_smithing",
                "advancednetherite:netherite_gold_sword_smithing",
                "advancednetherite:netherite_emerald_sword_smithing",
                "advancednetherite:netherite_diamond_sword_smithing",
                "advancednetherite:netherite_iron_axe_smithing",
                "advancednetherite:netherite_gold_axe_smithing",
                "advancednetherite:netherite_emerald_axe_smithing",
                "advancednetherite:netherite_diamond_axe_smithing",
                "advancednetherite:netherite_iron_pickaxe_smithing",
                "advancednetherite:netherite_gold_pickaxe_smithing",
                "advancednetherite:netherite_emerald_pickaxe_smithing",
                "advancednetherite:netherite_diamond_pickaxe_smithing",
                "advancednetherite:netherite_iron_shovel_smithing",
                "advancednetherite:netherite_gold_shovel_smithing",
                "advancednetherite:netherite_emerald_shovel_smithing",
                "advancednetherite:netherite_diamond_shovel_smithing",
                "advancednetherite:netherite_iron_hoe_smithing",
                "advancednetherite:netherite_gold_hoe_smithing",
                "advancednetherite:netherite_emerald_hoe_smithing",
                "advancednetherite:netherite_diamond_hoe_smithing"
        );
    }

    public static final ModConfigSpec.ConfigValue<List<? extends String>> BANNED_RECIPES_LIST = BUILDER
            .comment(
                    "List of recipe IDs to remove from the game completely.",
                    "Example: 'minecraft:wooden_hoe'."
            )
            .defineListAllowEmpty(
                    java.util.List.of("recipes", "banned_ids"),
                    ServerConfig::defaultBannedRecipes,
                    o -> o instanceof String s && isValidId(s)
            );

    static final ModConfigSpec SPEC = BUILDER.build();

    public static final Map<ResourceLocation, Integer> ENCHANT_LIMITS = new ConcurrentHashMap<>();

    private ServerConfig() {}

    // --------- Validators ----------
    private static boolean isValidId(String s) {
        if (s == null) return false;
        String t = s.strip();
        if (t.isEmpty()) return false;
        try { ResourceLocation.parse(t); return true; } catch (Exception e) { return false; }
    }

    private static boolean isValidEnchantLimit(String s) {
        String t = s.strip();
        int eq = t.indexOf('=');
        if (eq <= 0 || eq == t.length() - 1) return false;
        String id = t.substring(0, eq).strip();
        String num = t.substring(eq + 1).strip();
        if (!isValidId(id)) return false;
        return NumberUtils.isParsable(num);
    }

    // --------- Lifecycle ----------
    public static void onLoad(ModConfigEvent.Loading e) {
        if (e.getConfig().getSpec() != SPEC) return;
        FAULTY_TOTEM_CHANCE_VALUE = FAULTY_TOTEM_CHANCE.get();
        LOG.info("[ServerConfig] faultyTotemChanceIntroduction = {}", FAULTY_TOTEM_CHANCE_VALUE);
        rebuildEnchantLimits();
        rebuildBannedItems();
        rebuildBannedRecipes(); // <-- Добавлена пересборка рецептов при загрузке
    }

    public static void onReload(ModConfigEvent.Reloading e) {
        if (e.getConfig().getSpec() != SPEC) return;
        FAULTY_TOTEM_CHANCE_VALUE = FAULTY_TOTEM_CHANCE.get();
        LOG.info("[ServerConfig] (reload) faultyTotemChanceIntroduction = {}", FAULTY_TOTEM_CHANCE_VALUE);
        rebuildEnchantLimits();
        rebuildBannedItems();
        rebuildBannedRecipes(); // <-- Добавлена пересборка рецептов при перезагрузке
    }

    // --------- Parsers ----------
    public static void rebuildEnchantLimits() {
        var tmp = new java.util.HashMap<ResourceLocation, Integer>();
        int ok = 0, bad = 0;
        for (String raw : LIMITS_LIST.get()) {
            if (raw == null) { bad++; continue; }
            String s = raw.strip();
            if (s.isEmpty()) { bad++; continue; }
            int eq = s.indexOf('=');
            if (eq <= 0 || eq == s.length() - 1) { bad++; continue; }
            String idStr = s.substring(0, eq).strip();
            String numStr = s.substring(eq + 1).strip();
            if (idStr.isEmpty() || numStr.isEmpty()) { bad++; continue; }
            try {
                var id = ResourceLocation.parse(idStr);
                int firstDisallowed = Integer.parseInt(numStr);
                int cap = Math.max(0, firstDisallowed);
                tmp.put(id, cap); ok++;
            } catch (Exception ex) {
                bad++;
            }
        }
        ENCHANT_LIMITS.clear();
        ENCHANT_LIMITS.putAll(tmp);
        LOG.info("[ServerConfig] Enchant limits parsed: {} ok, {} invalid", ok, bad);
    }

    public static void rebuildBannedItems() {
        var out = new java.util.LinkedHashSet<ResourceLocation>();
        int ok = 0, bad = 0;
        for (String raw : BANNED_ITEMS_LIST.get()) {
            if (raw == null) { bad++; continue; }
            String s = raw.strip();
            if (s.isEmpty()) { bad++; continue; }
            try {
                var id = ResourceLocation.parse(s);
                out.add(id); ok++;
            } catch (Exception ex) {
                bad++;
            }
        }
        TradeItemBans.setAll(out);
        LOG.info("[ServerConfig] Banned trade items parsed: {} ok, {} invalid", ok, bad);
    }

    // Новый парсер для рецептов
    public static void rebuildBannedRecipes() {
        BANNED_RECIPE_IDS.clear();
        int ok = 0, bad = 0;
        for (String raw : BANNED_RECIPES_LIST.get()) {
            if (raw == null) { bad++; continue; }
            String s = raw.strip();
            if (s.isEmpty()) { bad++; continue; }
            try {
                var id = ResourceLocation.parse(s);
                BANNED_RECIPE_IDS.add(id);
                ok++;
            } catch (Exception ex) {
                bad++;
            }
        }
        LOG.info("[ServerConfig] Banned recipes parsed: {} ok, {} invalid", ok, bad);
    }
}
