package com.egg.eggmod.commands.shop.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ShopManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<ShopTrade> trades = new ArrayList<>();

    // Путь: run/config/eggaddons/shop_catalogue.json
    private static final Path CONFIG_DIR = FMLPaths.CONFIGDIR.get().resolve("eggaddons");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("shop_catalogue.json");

    public static void load() {
        trades.clear(); // Очистка списка перед загрузкой

        try {
            // Создаем папку и файл, если их нет
            if (!Files.exists(CONFIG_DIR)) Files.createDirectories(CONFIG_DIR);

            if (!Files.exists(CONFIG_FILE)) {
                createDefaultConfig();
            }

            try (Reader reader = Files.newBufferedReader(CONFIG_FILE)) {
                JsonArray array = GSON.fromJson(reader, JsonArray.class);
                if (array == null) return; // Защита от пустого файла

                for (JsonElement element : array) {
                    JsonObject obj = element.getAsJsonObject();

                    // 1. ID предмета
                    String itemId = obj.get("itemId").getAsString();

                    // 2. Количество
                    int count = obj.has("count") ? obj.get("count").getAsInt() : 1;

                    // 3. Цена
                    int cost = obj.get("cost").getAsInt();

                    // 4. Тип валюты (normal / event)
                    String currencyType = obj.has("currency") ? obj.get("currency").getAsString() : "normal";
                    boolean isEvent = "event".equalsIgnoreCase(currencyType);

                    // Создаем ItemStack
                    ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId)), count);

                    // Читаем NBT если есть (опционально, если нужно — раскомментируйте и реализуйте парсер NBT)
                    // if (obj.has("nbt")) { ... }

                    trades.add(new ShopTrade(stack, cost, isEvent));
                }
            }

            // Лог для отладки
            System.out.println("EggAddons Shop: Loaded " + trades.size() + " trades.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void createDefaultConfig() {
        JsonArray defaults = new JsonArray();

        // Пример 1: Алмаз за серебро
        JsonObject diamond = new JsonObject();
        diamond.addProperty("itemId", "minecraft:diamond");
        diamond.addProperty("count", 1);
        diamond.addProperty("cost", 50);
        diamond.addProperty("currency", "normal");
        defaults.add(diamond);

        // Пример 2: Супер-меч за ивентовую валюту
        JsonObject sword = new JsonObject();
        sword.addProperty("itemId", "minecraft:netherite_sword");
        sword.addProperty("count", 1);
        sword.addProperty("cost", 10);
        sword.addProperty("currency", "event");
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
