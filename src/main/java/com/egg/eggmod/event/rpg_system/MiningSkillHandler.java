package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import com.egg.eggmod.utils.DebugUtils;
import com.egg.eggmod.utils.PlacedBlockTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class MiningSkillHandler {

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        BlockState state = event.getState();
        
        DebugUtils.serverDebug("Block break event - Player: %s, Block: %s", 
                player.getName().getString(), state.getBlock().toString());

        // 1. ПРОВЕРКА: Правильный ли инструмент?
        // Если блок требует кирку (например, камень, руды), а игрок бьет рукой -> false.
        if (!player.hasCorrectToolForDrops(state)) {
            DebugUtils.serverDebug("Player %s doesn't have correct tool for block %s", 
                    player.getName().getString(), state.getBlock().toString());
            return; // Нет дропа = нет опыта
        }

        // 2. Определяем опыт
        int xpToGive = 0;

        // Даем опыт ТОЛЬКО за блоки, которые копаются киркой
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            if (state.is(BlockTags.COAL_ORES)) xpToGive = 10;
            else if (state.is(BlockTags.IRON_ORES)) xpToGive = 20;
            else if (state.is(BlockTags.GOLD_ORES)) xpToGive = 30;
            else if (state.is(BlockTags.DIAMOND_ORES)) xpToGive = 100; // Редкое
            else if (state.is(BlockTags.EMERALD_ORES)) xpToGive = 150;
            else if (state.is(BlockTags.LAPIS_ORES)) xpToGive = 40;
            else if (state.is(BlockTags.REDSTONE_ORES)) xpToGive = 30;
            else xpToGive = 1; // За обычный камень/булыжник/глубинный сланец

            // Проверка: опыт дается только за натурально сгенерированные блоки
            // Если блок был поставлен игроком, не даем опыт
            if (xpToGive > 0) {
                BlockPos pos = event.getPos();
                // Проверяем, был ли блок поставлен этим же игроком
                if (PlacedBlockTracker.wasPlacedByPlayer(player.level(), pos, player)) {
                    DebugUtils.serverDebug("Block %s at %s was placed by player %s, skipping XP", 
                            state.getBlock().toString(), pos.toString(), player.getName().getString());
                    // Удаляем блок из трекера после проверки
                    PlacedBlockTracker.removePlaced(player.level(), pos);
                    return; // Блок был поставлен этим игроком, не даем опыт
                }
                // Удаляем блок из трекера после проверки (если он был там)
                PlacedBlockTracker.removePlaced(player.level(), pos);
                DebugUtils.serverDebug("Giving %d mining XP to player %s for block %s", 
                        xpToGive, player.getName().getString(), state.getBlock().toString());
                addMiningXp(player, xpToGive);
            }
        }
    }

    private static void addMiningXp(ServerPlayer player, int amount) {
        PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

        // Получаем старый уровень ДО добавления опыта
        long currentXp = p.getSkillXpMap().getOrDefault("mining", 0L);
        int oldLevel = ProgressionMath.getSkillLevel(currentXp);
        DebugUtils.serverDebug("Player %s mining XP before: %d (level %d)", 
                player.getName().getString(), currentXp, oldLevel);

        // Добавляем опыт
        p.addSkillXp("mining", amount);

        // Получаем новый уровень ПОСЛЕ добавления опыта
        int newLevel = ProgressionMath.getSkillLevel(p.getSkillXpMap().getOrDefault("mining", 0L));
        DebugUtils.serverDebug("Player %s mining XP after: %d (level %d)", 
                player.getName().getString(), p.getSkillXpMap().getOrDefault("mining", 0L), newLevel);

        // Используем утилитный метод для проверки Level Up и выдачи награды
        if (newLevel > oldLevel) {
            DebugUtils.serverDebugInfo("Player %s leveled up mining skill from %d to %d!", 
                    player.getName().getString(), oldLevel, newLevel);
        }
        ProgressionMath.checkAndRewardSkillLevelUp(player, p, oldLevel, newLevel, "Навык Майнинга");

        // Синхронизируем все данные с клиентом
        DebugUtils.serverDebug("Syncing mining data to client for player %s", player.getName().getString());
        PacketDistributor.sendToPlayer(player, new SyncDataPayload(
                p.getEggXp(),
                p.getSkillXpMap() != null ? p.getSkillXpMap() : new HashMap<>(),
                p.getMobKillsMap() != null ? p.getMobKillsMap() : new HashMap<>()
        ));

        // Сообщение над хотбаром
        player.sendSystemMessage(Component.literal("§7+ " + amount + " Mining XP")
                .withStyle(ChatFormatting.BOLD), true);
    }
}
