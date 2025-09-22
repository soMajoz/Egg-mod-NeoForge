package com.egg.eggmod.enchantment;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class AnvilEnchantmentLimitHandler {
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

    // Метод для получения зачарований с предмета (обычного или книжки)
    public static ItemEnchantments getEnchantments(ItemStack stack) {
        if (stack.is(Items.ENCHANTED_BOOK)) {
            return stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        }
        return stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
    }

    /**
     * Проверяет, запрещена ли комбинация двух уровней зачарования
     * ЗАПРЕЩАЕМ только если:
     * - Уровни одинаковые И результат (уровень + 1) >= лимита
     */
    private static boolean isCombinationForbidden(int leftLevel, int rightLevel, int limit) {
        if (leftLevel == 0) {
            return false;
        }

        if (leftLevel == rightLevel) {
            int resultLevel = leftLevel + 1;
            return resultLevel >= limit;
        }

        return false;
    }

    /**
     * ОБРАБОТЧИК НАКОВАЛЬНИ
     * Блокирует объединение одинаковых уровней зачарований, если результат >= лимита
     */
    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        if (left.isEmpty() || right.isEmpty()) return;

        ItemEnchantments leftEnchants = getEnchantments(left);
        ItemEnchantments rightEnchants = getEnchantments(right);

        Map<String, Integer> leftEnchantMap = new HashMap<>();
        Map<String, Integer> rightEnchantMap = new HashMap<>();

        leftEnchants.entrySet().forEach(entry -> {
            String enchId = entry.getKey().getKey().location().toString();
            leftEnchantMap.put(enchId, entry.getIntValue());
        });

        rightEnchants.entrySet().forEach(entry -> {
            String enchId = entry.getKey().getKey().location().toString();
            rightEnchantMap.put(enchId, entry.getIntValue());
        });

        boolean forbidden = false;
        for (var entry : rightEnchantMap.entrySet()) {
            String enchId = entry.getKey();
            int rightLevel = entry.getValue();
            int leftLevel = leftEnchantMap.getOrDefault(enchId, 0);

            Integer limit = limits.get(enchId);
            if (limit != null) {
                if (isCombinationForbidden(leftLevel, rightLevel, limit)) {
                    forbidden = true;
                    System.out.println("Anvil: Forbidden equal-level combination: " + enchId +
                            " (Left: " + leftLevel + ", Right: " + rightLevel +
                            ", Result would be: " + (leftLevel + 1) + ", Limit: " + limit + ")");
                    break;
                }
            }
        }

        if (forbidden) {
            event.setCanceled(true);
        }
    }
}
