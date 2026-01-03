package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
import com.egg.eggmod.utils.DebugUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class MiningSpeedHandler {

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player == null) return;

        // 1. Проверяем, подходит ли инструмент для блока (кирка для камня и т.д.)
        // И проверяем, что ломаем именно блок, который копается киркой
        if (event.getState().is(BlockTags.MINEABLE_WITH_PICKAXE)) {

            PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            long xp = p.getSkillXpMap().getOrDefault("mining", 0L);
            int level = ProgressionMath.getSkillLevel(xp);

            if (level > 0) {
                float originalSpeed = event.getOriginalSpeed();
                // +1% за уровень. (Ур 10 = +10% = x1.10)
                float multiplier = 1.0f + (level * 0.01f);
                float newSpeed = originalSpeed * multiplier;

                event.setNewSpeed(newSpeed);
                
                DebugUtils.serverDebug("Mining speed boost - Player: %s, Level: %d, Speed: %.2f -> %.2f (x%.2f)", 
                        player.getName().getString(), level, originalSpeed, newSpeed, multiplier);

                // --- DEBUG INFO ---
                // Выводим только раз в секунду (20 тиков), чтобы не спамить в чат при ломании обсидиана
                /*
                if (player.hasPermissions(2) && player.level().getGameTime() % 20 == 0) {
                    String debugMsg = String.format("§8[EggDebug Mining] Lvl: %d | Speed: %.1f -> §a%.1f (x%.2f)",
                            level, originalSpeed, newSpeed, multiplier);
                    player.sendSystemMessage(Component.literal(debugMsg));
                }
                */
            } else {
                DebugUtils.serverDebug("Player %s has mining level 0, no speed boost applied", player.getName().getString());
            }
        }
    }
}
