package com.egg.eggmod.enchantment;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.ItemStackedOnOtherEvent;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static com.egg.eggmod.Eggaddons.LOGGER;

public class EnchantmentLimitHandler {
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
            // Дефолтные лимиты
            limits.put("minecraft:sharpness", 4);
            limits.put("minecraft:protection", 3);
            limits.put("minecraft:efficiency", 4);
            limits.put("minecraft:power", 4);
            limits.put("minecraft:unbreaking", 3);
            limits.put("minecraft:fortune", 3);
            limits.put("minecraft:looting", 3);
            System.out.println("EnchantmentLimitHandler: Using default limits");
        }
    }

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        if (left.isEmpty() || right.isEmpty()) return;

        // Получаем чарования через DataComponents (1.21+ подход)
        ItemEnchantments leftEnchants = left.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments rightEnchants = right.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

        // Проверяем нарушения лимитов
        boolean forbidden = false;

        // Проверяем левый предмет
        for (var entry : leftEnchants.entrySet()) {
            String enchId = entry.getKey().getKey().location().toString();
            LOGGER.info(enchId);
            int level = entry.getIntValue();
            Integer limit = limits.get(enchId);

            if (limit != null && level > limit) {
                forbidden = true;
                break;
            }
        }

        // Проверяем правый предмет
        if (!forbidden) {
            for (var entry : rightEnchants.entrySet()) {
                String enchId = entry.getKey().getKey().location().toString();
                int level = entry.getIntValue();
                Integer limit = limits.get(enchId);

                if (limit != null && level > limit) {
                    forbidden = true;
                    break;
                }
            }
        }

        // Симулируем комбинирование для проверки результирующих уровней
        if (!forbidden) {
            Map<String, Integer> predictedEnchants = new HashMap<>();

            // Копируем с левого
            leftEnchants.entrySet().forEach(entry -> {
                String enchId = entry.getKey().getKey().location().toString();
                predictedEnchants.put(enchId, entry.getIntValue());
            });

            // Комбинируем с правым
            for (var entry : rightEnchants.entrySet()) {
                String enchId = entry.getKey().getKey().location().toString();
                int rightLevel = entry.getIntValue();
                int leftLevel = predictedEnchants.getOrDefault(enchId, 0);

                int newLevel;
                if (leftLevel == 0) {
                    newLevel = rightLevel;
                } else if (leftLevel == rightLevel) {
                    newLevel = leftLevel + 1;
                } else {
                    newLevel = Math.max(leftLevel, rightLevel);
                }

                Integer limit = limits.get(enchId);
                if (limit != null && newLevel > limit) {
                    forbidden = true;
                    break;
                }

                predictedEnchants.put(enchId, newLevel);
            }
        }

        if (forbidden) {
            event.setCanceled(true);
        }
    }
}
