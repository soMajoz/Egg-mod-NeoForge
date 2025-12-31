package com.egg.eggmod.event;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.advancements.EggCriteriaTriggers;
import com.egg.eggmod.utils.DebugUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class MusicDiscEvents {
    
    // Храним уникальные диски, которые каждый игрок воспроизвел (по UUID)
    private static final Map<String, Set<String>> playerPlayedDiscs = new HashMap<>();
    
    // Храним количество дисков, полученных из сундуков каждым игроком
    private static final Map<String, Integer> playerDiscsFromChest = new HashMap<>();
    
    /**
     * Отслеживает получение дисков из сундуков через событие открытия контейнера
     * Проверяем инвентарь игрока на наличие новых дисков после открытия сундука
     * 
     * Примечание: Для достижений используется inventory_changed триггер в JSON,
     * который автоматически отслеживает появление дисков в инвентаре
     */
    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        // Это событие можно использовать для дополнительной логики в будущем
        // Основное отслеживание происходит через inventory_changed в JSON достижениях
    }
    
    /**
     * Проверяет наличие диска в проигрывателе и триггерит достижение
     * Вызывается из других мест кода при обнаружении воспроизведения
     */
    public static void onDiscPlayed(ServerPlayer player, Item discItem) {
        ResourceLocation discId = BuiltInRegistries.ITEM.getKey(discItem);
        if (discId == null) return;
        
        String playerId = player.getStringUUID();
        Set<String> playedDiscs = playerPlayedDiscs.computeIfAbsent(playerId, k -> new HashSet<>());
        
        String discIdStr = discId.toString();
        if (!playedDiscs.contains(discIdStr)) {
            playedDiscs.add(discIdStr);
            int uniquePlayed = playedDiscs.size();
            
            DebugUtils.serverDebug("Player %s played disc: %s (total unique: %d)", 
                    player.getName().getString(), discIdStr, uniquePlayed);
            
            EggCriteriaTriggers.MUSIC_DISC_PLAYED.get().trigger(player, uniquePlayed);
        }
    }
    
    /**
     * Отслеживает получение диска из сундука
     * Вызывается при обнаружении диска в инвентаре после открытия сундука
     */
    public static void onDiscFromChest(ServerPlayer player) {
        String playerId = player.getStringUUID();
        int discsFromChest = playerDiscsFromChest.getOrDefault(playerId, 0) + 1;
        playerDiscsFromChest.put(playerId, discsFromChest);
        
        DebugUtils.serverDebug("Player %s got disc from chest (total: %d)", 
                player.getName().getString(), discsFromChest);
        
        EggCriteriaTriggers.MUSIC_DISC_FROM_CHEST.get().trigger(player, discsFromChest);
    }
    
}

