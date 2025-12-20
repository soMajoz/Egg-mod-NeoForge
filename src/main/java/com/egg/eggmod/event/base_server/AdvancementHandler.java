package com.egg.eggmod.event.base_server;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.utils.NotificationUtils;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import java.util.Optional;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class AdvancementHandler {

    // 2. Обработка получения достижения
    @SubscribeEvent
    public static void onAdvancementEarn(AdvancementEvent.AdvancementEarnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer earner)) return;

        AdvancementHolder advancement = event.getAdvancement();
        Optional<DisplayInfo> displayOpt = advancement.value().display();

        // Игнорируем скрытые или не анонсируемые достижения
        if (displayOpt.isEmpty() || !displayOpt.get().shouldAnnounceChat()) return;

        DisplayInfo display = displayOpt.get();

        NotificationUtils.broadcastAdvancement(earner, display.getTitle(), display.getIcon(), display.getType());
    }
}
