package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import net.minecraft.ChatFormatting;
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

        // 1. ПРОВЕРКА: Правильный ли инструмент?
        // Если блок требует кирку (например, камень, руды), а игрок бьет рукой -> false.
        // Если блок можно сломать рукой (земля), но он не дает дропа без лопаты (снег) -> тоже сработает корректно.
        if (!event.getPlayer().hasCorrectToolForDrops(state)) {
            return; // Нет дропа = нет опыта
        }

        // 2. Определяем опыт (Пример простой логики)
        int xpToGive = 0;

        // Даем опыт ТОЛЬКО за блоки, которые копаются киркой (чтобы не абузили на земле/дереве в майнинге)
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            if (state.is(BlockTags.COAL_ORES)) xpToGive = 10;
            else if (state.is(BlockTags.IRON_ORES)) xpToGive = 20;
            else if (state.is(BlockTags.GOLD_ORES)) xpToGive = 30;
            else if (state.is(BlockTags.DIAMOND_ORES)) xpToGive = 100; // Редкое
            else if (state.is(BlockTags.EMERALD_ORES)) xpToGive = 150;
            else if (state.is(BlockTags.LAPIS_ORES)) xpToGive = 40;
            else if (state.is(BlockTags.REDSTONE_ORES)) xpToGive = 30;
            else xpToGive = 1; // За обычный камень/булыжник
        }

        if (xpToGive > 0) {
            addMiningXp(player, xpToGive);
        }
    }

    private static void addMiningXp(ServerPlayer player, int amount) {
        PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        p.addSkillXp("mining", amount);

        PacketDistributor.sendToPlayer(player, new SyncDataPayload(
                p.getEggXp(),
                p.getSkillXpMap() != null ? p.getSkillXpMap() : new HashMap<>(),
                p.getMobKillsMap() != null ? p.getMobKillsMap() : new HashMap<>()
        ));

        player.sendSystemMessage(Component.literal("§7+ " + amount + " Mining XP")
                .withStyle(ChatFormatting.BOLD), true);
    }
}
