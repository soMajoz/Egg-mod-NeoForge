package com.egg.eggmod.event;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.advancements.EggCriteriaTriggers;
import com.egg.eggmod.utils.DebugUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

import java.util.*;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class ItemEvents {
    
    /**
     * Классические диски C418 (12 штук)
     */
    private static final Set<String> CLASSIC_DISCS = Set.of(
        "minecraft:music_disc_13",
        "minecraft:music_disc_cat",
        "minecraft:music_disc_blocks",
        "minecraft:music_disc_chirp",
        "minecraft:music_disc_far",
        "minecraft:music_disc_mall",
        "minecraft:music_disc_mellohi",
        "minecraft:music_disc_stal",
        "minecraft:music_disc_strad",
        "minecraft:music_disc_ward",
        "minecraft:music_disc_11",
        "minecraft:music_disc_wait"
    );

    /**
     * Современные диски (7 штук)
     */
    private static final Set<String> MODERN_DISCS = Set.of(
        "minecraft:music_disc_pigstep",
        "minecraft:music_disc_otherside",
        "minecraft:music_disc_relic",
        "minecraft:music_disc_5",
        "minecraft:music_disc_creator",
        "minecraft:music_disc_creator_music_box",
        "minecraft:music_disc_precipice"
    );
    
    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Post event) {
        // Используем .Post, чтобы срабатывало ПОСЛЕ того, как предмет реально подобран
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;

        // Получаем предмет, который подняли
        ItemStack pickedUpStack = event.getItemEntity().getItem();
        Item pickedUpItem = pickedUpStack.getItem();
        
        DebugUtils.serverDebug("Player %s picked up item: %s", player.getName().getString(), BuiltInRegistries.ITEM.getKey(pickedUpItem));

        // Проверяем, является ли это музыкальной пластинкой по ID предмета
        if (isMusicDisc(pickedUpItem)) {
            DebugUtils.serverDebug("Music disc detected: %s", BuiltInRegistries.ITEM.getKey(pickedUpItem));
            // 1. Считаем количество УНИКАЛЬНЫХ пластинок в инвентаре игрока
            int uniqueDiscsCount = countUniqueMusicDiscs(player);
            DebugUtils.serverDebug("Player %s has %d unique music discs", player.getName().getString(), uniqueDiscsCount);

            // 2. Вызываем триггеры для достижений
            // music_disc_obtained - для первой пластинки (first_melody)
            EggCriteriaTriggers.MUSIC_DISC_OBTAINED.get().trigger(player, uniqueDiscsCount);
            
            // music_discs_collected - для 10, 20 пластинок (dj, music_master)
            EggCriteriaTriggers.MUSIC_DISCS_COLLECTED.get().trigger(player, uniqueDiscsCount);

            // all_music_discs_collected - для полной коллекции (melomaniac_legend)
            // Проверяем, собраны ли все пластинки, сравнивая с общим количеством в реестре
            int totalDiscsInGame = countTotalMusicDiscsInGame();
            DebugUtils.serverDebug("Total music discs in game: %d, player has: %d", totalDiscsInGame, uniqueDiscsCount);
            if (totalDiscsInGame > 0 && uniqueDiscsCount >= totalDiscsInGame) {
                DebugUtils.serverDebugInfo("Player %s collected all music discs!", player.getName().getString());
                EggCriteriaTriggers.ALL_MUSIC_DISCS.get().trigger(player);
            }
            
            // Проверяем наборы дисков
            checkDiscSets(player);
        }
    }

    /**
     * Проверяет наборы дисков (классические, современные, измерения)
     * Вызывается при получении нового диска для проверки всех наборов
     */
    private static void checkDiscSets(ServerPlayer player) {
        Set<String> playerDiscs = getPlayerDiscIds(player);
        
        // Проверка всех ванильных дисков (классические + современные)
        // Используется для достижения "classic_is_better"
        Set<String> allVanilla = new HashSet<>(CLASSIC_DISCS);
        allVanilla.addAll(MODERN_DISCS);
        if (playerDiscs.containsAll(allVanilla)) {
            DebugUtils.serverDebugInfo("Player %s collected all vanilla discs!", player.getName().getString());
            // Триггер сработает автоматически через inventory_changed для конкретных достижений
            // Для "classic_is_better" используется music_disc_set_collected с setType="vanilla"
        }
    }
    
    /**
     * Получает набор ID всех дисков игрока
     */
    private static Set<String> getPlayerDiscIds(ServerPlayer player) {
        Set<String> discIds = new HashSet<>();
        
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && isMusicDisc(stack.getItem())) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (id != null) {
                    discIds.add(id.toString());
                }
            }
        }
        
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty() && isMusicDisc(offhand.getItem())) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(offhand.getItem());
            if (id != null) {
                discIds.add(id.toString());
            }
        }
        
        return discIds;
    }

    /**
     * Проверяет, является ли предмет музыкальной пластинкой.
     * Проверяет по ID предмета - если содержит "music_disc", то это пластинка.
     * Работает для ванильных и модовых пластинок.
     */
    private static boolean isMusicDisc(Item item) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
        if (itemId == null) return false;
        
        String path = itemId.getPath();
        // Проверяем, содержит ли путь "music_disc"
        return path.contains("music_disc");
    }

    /**
     * Подсчитывает количество УНИКАЛЬНЫХ музыкальных пластинок в инвентаре игрока.
     */
    private static int countUniqueMusicDiscs(ServerPlayer player) {
        Set<Item> uniqueDiscs = new HashSet<>();

        // Проверяем основной инвентарь
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && isMusicDisc(stack.getItem())) {
                uniqueDiscs.add(stack.getItem());
            }
        }
        
        // Проверяем руку (offhand)
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty() && isMusicDisc(offhand.getItem())) {
            uniqueDiscs.add(offhand.getItem());
        }

        return uniqueDiscs.size();
    }

    /**
     * Подсчитывает общее количество музыкальных пластинок в реестре игры.
     * Используется для проверки, собрал ли игрок все пластинки.
     */
    private static int countTotalMusicDiscsInGame() {
        int count = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            if (isMusicDisc(item)) {
                count++;
            }
        }
        return count;
    }

}
