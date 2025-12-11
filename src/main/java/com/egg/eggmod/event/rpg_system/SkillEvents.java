package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class SkillEvents {

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player) {

            // 2. ЗАПРЕТ В КРЕАТИВЕ
            if (player.isCreative()) return;

            PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            int xpAmount = 0;

            if (event.getState().is(BlockTags.COAL_ORES)) xpAmount = 5;
            else if (event.getState().is(BlockTags.IRON_ORES)) xpAmount = 10;
            else if (event.getState().is(BlockTags.DIAMOND_ORES)) xpAmount = 50;
            else if (event.getState().is(BlockTags.GOLD_ORES)) xpAmount = 20;
            else if (event.getState().is(BlockTags.LAPIS_ORES)) xpAmount = 15;
            else if (event.getState().is(BlockTags.REDSTONE_ORES)) xpAmount = 15;
            else if (event.getState().is(BlockTags.EMERALD_ORES)) xpAmount = 100;
            else if (event.getState().is(BlockTags.MINEABLE_WITH_PICKAXE)) xpAmount = 1;

            if (xpAmount > 0) {
                progression.addSkillXp("mining", xpAmount);
                syncData(player, progression);
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal("§b+ " + xpAmount + " Mining XP"),
                        true
                );
            }
        }
    }

    private static void syncData(ServerPlayer player, PlayerProgression p) {
        PacketDistributor.sendToPlayer(player, new SyncDataPayload(
                p.getEggXp(),
                p.getSkillXpMap() != null ? p.getSkillXpMap() : new HashMap<>(),
                p.getMobKillsMap() != null ? p.getMobKillsMap() : new HashMap<>()
        ));
    }
}
