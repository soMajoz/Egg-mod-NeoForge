package com.egg.eggmod.enchantment;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class EnchantingTableLimitHandler {
    private static Map<String, Integer> limits = new HashMap<>();
    private static final Gson GSON = new Gson();

    static {
        loadLimits();
    }

    private static void loadLimits() {
        Path configPath = FMLPaths.CONFIGDIR.get().resolve("enchantment_limits.json");

        try (FileReader reader = new FileReader(configPath.toFile())) {
            TypeToken<Map<String, Integer>> typeToken = new TypeToken<Map<String, Integer>>() {};
            Map<String, Integer> loadedLimits = GSON.fromJson(reader, typeToken.getType());
            if (loadedLimits != null) {
                limits = loadedLimits;
            }
        } catch (IOException e) {
            limits.put("minecraft:sharpness", 4);
            limits.put("minecraft:protection", 3);
            limits.put("minecraft:efficiency", 4);
            limits.put("minecraft:power", 4);
            limits.put("minecraft:unbreaking", 3);
            limits.put("minecraft:fortune", 3);
            limits.put("minecraft:looting", 3);
        }
    }

    /**
     * Проверяет и корректирует зачарования после получения из зачаровательного стола
     * Вызывается каждые несколько тиков
     */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        // Этот подход менее эффективен, но работает
        // Можно заменить на более специфические события когда они станут доступны

        event.getServer().getPlayerList().getPlayers().forEach(player -> {
            // Проверяем предметы в инвентаре игрока на недавно зачарованные предметы
            for (ItemStack stack : player.getInventory().items) {
                if (stack.isEmpty()) continue;

                ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
                boolean modified = false;
                ItemEnchantments.Mutable mutableEnchantments = new ItemEnchantments.Mutable(enchantments);

                for (var entry : enchantments.entrySet()) {
                    String enchId = entry.getKey().getKey().location().toString();
                    int level = entry.getIntValue();

                    Integer limit = limits.get(enchId);
                    if (limit != null && level >= limit) {
                        int newLevel = Math.max(1, limit - 1);
                        mutableEnchantments.set(entry.getKey(), newLevel);
                        modified = true;
                    }
                }

                if (modified) {
                    stack.set(DataComponents.ENCHANTMENTS, mutableEnchantments.toImmutable());
                }
            }
        });
    }
}
