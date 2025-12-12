package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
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

        // 1. Проверяем, подходит ли инструмент для блока (значит это кирка для камня, топор для дерева и т.д.)
        // Но нам нужна именно КИРКА. Проверим тег блока.
        if (event.getState().is(BlockTags.MINEABLE_WITH_PICKAXE)) {

            PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            long xp = p.getSkillXpMap().getOrDefault("mining", 0L);
            int level = ProgressionMath.getSkillLevel(xp);

            if (level > 0) {
                // +1% за уровень. (Ур 10 = +10%, Ур 50 = +50%)
                float multiplier = 1.0f + (level * 0.01f);

                event.setNewSpeed(event.getOriginalSpeed() * multiplier);

                // DEBUG (Опционально, если хочешь проверить)
                // if (player.hasPermissions(2) && player.level().getGameTime() % 20 == 0) {
                //    System.out.println("Mining Bonus: Level " + level + " -> x" + multiplier + " Speed");
                // }
            }
        }
    }
}
