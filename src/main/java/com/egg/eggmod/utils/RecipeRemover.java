package com.egg.eggmod.utils;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.ServerConfig;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.*;

@EventBusSubscriber(modid = Eggaddons.MODID) // Убедитесь, что ID совпадает
public class RecipeRemover {
    private static final Logger LOGGER = LoggerFactory.getLogger(RecipeRemover.class);

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        if (ServerConfig.BANNED_RECIPE_IDS.isEmpty()) return;

        RecipeManager recipeManager = event.getServer().getRecipeManager();

        try {
            removeRecipes(recipeManager, ServerConfig.BANNED_RECIPE_IDS);
        } catch (Exception e) {
            LOGGER.error("Failed to remove recipes via reflection", e);
        }
    }

    private static void removeRecipes(RecipeManager manager, Set<ResourceLocation> idsToRemove) throws IllegalAccessException {
        // 1. Получаем доступ к полю 'byName' (Map<ResourceLocation, RecipeHolder<?>>)
        Field byNameField = ObfuscationReflectionHelper.findField(RecipeManager.class, "byName"); // SRG имя не нужно в dev среде, но для продакшена лучше проверить
        byNameField.setAccessible(true);

        // Читаем текущую карту
        Map<ResourceLocation, RecipeHolder<?>> originalByName =
                (Map<ResourceLocation, RecipeHolder<?>>) byNameField.get(manager);

        // Создаем изменяемую копию
        Map<ResourceLocation, RecipeHolder<?>> newByName = new HashMap<>(originalByName);

        int removedCount = 0;
        for (ResourceLocation id : idsToRemove) {
            if (newByName.remove(id) != null) {
                removedCount++;
            }
        }

        // Записываем обновленную карту обратно
        byNameField.set(manager, ImmutableMap.copyOf(newByName));


        // 2. Получаем доступ к полю 'byType' (Multimap<RecipeType<?>, RecipeHolder<?>>)
        // В 1.21 это Multimap, а не Map<Type, Map<Id, Recipe>>
        Field byTypeField = ObfuscationReflectionHelper.findField(RecipeManager.class, "byType");
        byTypeField.setAccessible(true);

        Multimap<RecipeType<?>, RecipeHolder<?>> originalByType =
                (Multimap<RecipeType<?>, RecipeHolder<?>>) byTypeField.get(manager);

        // Создаем новый билдер для Multimap
        ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> newByTypeBuilder = ImmutableMultimap.builder();

        // Перебираем все записи и пропускаем удаленные
        for (Map.Entry<RecipeType<?>, RecipeHolder<?>> entry : originalByType.entries()) {
            if (!idsToRemove.contains(entry.getValue().id())) {
                newByTypeBuilder.put(entry);
            }
        }

        // Записываем обновленный Multimap обратно
        byTypeField.set(manager, newByTypeBuilder.build());

        LOGGER.info("Successfully removed {} recipes from memory.", removedCount);
    }
}
