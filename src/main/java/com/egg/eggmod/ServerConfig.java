package com.egg.eggmod;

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

    static final ModConfigSpec SPEC = BUILDER.build();

    public static final Map<ResourceLocation, Integer> ENCHANT_LIMITS = new ConcurrentHashMap<>();

    private ServerConfig() {}

    public static void onLoad(ModConfigEvent.Loading e) {
        if (e.getConfig().getSpec() != SPEC) return;
        // 1) Сначала обновляем кэш тотаема
        FAULTY_TOTEM_CHANCE_VALUE = FAULTY_TOTEM_CHANCE.get();
        LOG.info("[ServerConfig] faultyTotemChanceIntroduction = {}", FAULTY_TOTEM_CHANCE_VALUE);
        // 2) Затем перестраиваем лимиты чар
        rebuildEnchantLimits();
    }

    public static void onReload(ModConfigEvent.Reloading e) {
        if (e.getConfig().getSpec() != SPEC) return;
        // 1) Сначала обновляем кэш тотаема
        FAULTY_TOTEM_CHANCE_VALUE = FAULTY_TOTEM_CHANCE.get();
        LOG.info("[ServerConfig] (reload) faultyTotemChanceIntroduction = {}", FAULTY_TOTEM_CHANCE_VALUE);
        // 2) Затем перестраиваем лимиты чар
        rebuildEnchantLimits();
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
}