package com.egg.eggmod.commands.shop.config;

import com.egg.eggmod.utils.DebugUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ShopManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<ShopTrade> trades = new ArrayList<>();

    private static final Path CONFIG_DIR = FMLPaths.CONFIGDIR.get().resolve("eggaddons");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("shop_catalogue.json");

    public static void load() {
        DebugUtils.serverDebug("Loading shop trades from file: %s", CONFIG_FILE);
        trades.clear();

        try {
            if (!Files.exists(CONFIG_DIR)) {
                DebugUtils.serverDebug("Creating shop config directory: %s", CONFIG_DIR);
                Files.createDirectories(CONFIG_DIR);
            }

            if (!Files.exists(CONFIG_FILE)) {
                DebugUtils.serverDebug("Shop config file not found, creating default");
                createDefaultConfig();
            }

            try (Reader reader = Files.newBufferedReader(CONFIG_FILE)) {
                JsonElement jsonElement = GSON.fromJson(reader, JsonElement.class);
                
                // Проверяем, что это действительно массив, а не строка или другой тип
                if (jsonElement == null) {
                    DebugUtils.serverDebugError("Shop config file is empty or null", null);
                    createDefaultConfig();
                    return;
                }
                
                if (!jsonElement.isJsonArray()) {
                    DebugUtils.serverDebugError("Shop config file does not contain a JSON array. Found: " + jsonElement.getClass().getSimpleName(), null);
                    System.err.println("ERROR: shop_catalogue.json должен содержать JSON массив [], но содержит: " + jsonElement.getClass().getSimpleName());
                    System.err.println("Содержимое файла начинается с: " + (jsonElement.isJsonPrimitive() ? jsonElement.getAsString().substring(0, Math.min(100, jsonElement.getAsString().length())) : jsonElement.toString().substring(0, Math.min(100, jsonElement.toString().length()))));
                    // Создаем новый файл с дефолтными значениями
                    createDefaultConfig();
                    return;
                }
                
                JsonArray array = jsonElement.getAsJsonArray();
                if (array == null || array.size() == 0) return;

                // Создаем RegistryAccess для правильной работы с тегами в 1.21
                var registryAccess = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);

                for (JsonElement element : array) {
                    JsonObject obj = element.getAsJsonObject();

                    // 1. Основные поля
                    String itemId = obj.get("itemId").getAsString();
                    int count = obj.has("count") ? obj.get("count").getAsInt() : 1;
                    int cost = obj.get("cost").getAsInt();

                    String currencyType = obj.has("currency") ? obj.get("currency").getAsString() : "normal";
                    boolean isEvent = "event".equalsIgnoreCase(currencyType);

                    // 2. Создание предмета (с учетом NBT/Components)
                    ItemStack finalStack;

                    if (obj.has("nbt")) {
                        try {
                            // Парсим строку NBT из конфига (ожидается формат SNBT)
                            CompoundTag customNbt = TagParser.parseTag(obj.get("nbt").getAsString());

                            // Формируем полный тег предмета для загрузки через ItemStack.parse
                            // В 1.21 структура такая: { id: "...", count: 1, components: { ... } }
                            CompoundTag fullItemTag = new CompoundTag();
                            fullItemTag.putString("id", itemId);
                            fullItemTag.putInt("count", count);

                            // Если в NBT передан ключ "components", используем его
                            if (customNbt.contains("components")) {
                                fullItemTag.put("components", customNbt.get("components"));
                            } else {
                                // Если пользователь передал данные без обертки components (например, просто теги),
                                // в 1.21 это может не сработать для стандартных полей.
                                // Но на всякий случай, если это кастомные данные, можно попробовать:
                                // fullItemTag.put("components", customNbt); // (Рискованно, лучше требовать явный формат)

                                // Логируем предупреждение, если формат старый
                                // System.out.println("Warning: Item " + itemId + " has NBT without 'components' block. It might not work in 1.21.");
                            }

                            // Пытаемся восстановить предмет из полного тега
                            Optional<ItemStack> parsed = ItemStack.parse(registryAccess, fullItemTag);

                            if (parsed.isPresent()) {
                                finalStack = parsed.get();
                            } else {
                                System.err.println("Failed to parse ItemStack for " + itemId + ". Check your NBT format.");
                                finalStack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId)), count);
                            }
                        } catch (Exception e) {
                            System.err.println("Error processing NBT for " + itemId);
                            e.printStackTrace();
                            finalStack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId)), count);
                        }
                    } else {
                        // Если NBT нет, создаем чистый предмет
                        finalStack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId)), count);
                    }

                    // 3. Описание
                    List<Component> description = new ArrayList<>();
                    if (obj.has("description")) {
                        JsonArray descArray = obj.getAsJsonArray("description");
                        for (JsonElement line : descArray) {
                            description.add(Component.literal(line.getAsString()));
                        }
                    }

                    trades.add(new ShopTrade(finalStack, cost, isEvent, description));
                }
            }
            System.out.println("EggAddons Shop: Loaded " + trades.size() + " trades.");
            DebugUtils.serverDebugInfo("Shop trades loaded successfully: %d trades", trades.size());
        } catch (JsonParseException e) {
            System.err.println("ERROR: Не удалось распарсить shop_catalogue.json. Файл поврежден или имеет неправильный формат.");
            System.err.println("Ошибка: " + e.getMessage());
            DebugUtils.serverDebugError("JSON parsing error in shop config", e);
            e.printStackTrace();
            // Пытаемся создать дефолтный конфиг
            try {
                System.err.println("Пытаемся создать новый файл с дефолтными значениями...");
                createDefaultConfig();
            } catch (Exception ex) {
                System.err.println("Не удалось создать дефолтный конфиг: " + ex.getMessage());
                ex.printStackTrace();
            }
        } catch (Exception e) {
            DebugUtils.serverDebugError("Error loading shop trades", e);
            System.err.println("ERROR: Ошибка при загрузке shop_catalogue.json: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void createDefaultConfig() {
        JsonArray defaults = new JsonArray();

        // Пример: Меч с уроном и именем (формат 1.21)
        JsonObject sword = new JsonObject();
        sword.addProperty("itemId", "minecraft:diamond_sword");
        sword.addProperty("count", 1);
        sword.addProperty("cost", 100);
        sword.addProperty("currency", "normal");

        // ВАЖНО: Формат NBT для 1.21. Используем блок "components".
        // minecraft:custom_name требует экранированный JSON-строку.
        // minecraft:damage просто число.
        sword.addProperty("nbt", "{components:{\"minecraft:damage\":10, \"minecraft:custom_name\":'{\"text\":\"Супер Меч\",\"color\":\"red\"}'}}");

        JsonArray desc = new JsonArray();
        desc.add("§7Легендарное оружие");
        desc.add("§cТолько для героев");
        sword.add("description", desc);

        defaults.add(sword);

        try (Writer writer = Files.newBufferedWriter(CONFIG_FILE)) {
            GSON.toJson(defaults, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<ShopTrade> getTrades() {
        return trades;
    }
}
