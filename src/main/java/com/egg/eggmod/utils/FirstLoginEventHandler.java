package com.egg.eggmod.utils;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.networking.welcome.OpenWelcomeScreenPacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Обработчик событий для выдачи предметов и расширения границ мира при первом входе игрока на сервер.
 */
@EventBusSubscriber(modid = Eggaddons.MODID)
public class FirstLoginEventHandler {

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            // Проверяем, первый ли это вход игрока
            var persistentData = player.getPersistentData();
            boolean isFirstLogin = !persistentData.getBoolean("hasReceivedCodex");
            
            // Выдаем кодекс при первом входе
            boolean codexGiven = FirstLoginUtils.giveCodexOnFirstLogin(player);
            
            // Расширяем границы мира для каждого уникального игрока
            WorldBorderUtils.expandBorderForNewPlayer(player);
            
            // Показываем экран приветствия только при первом входе
            if (isFirstLogin || codexGiven) {
                // Отправляем пакет для открытия экрана приветствия на клиенте
                PacketDistributor.sendToPlayer(player, new OpenWelcomeScreenPacket());
            }
        }
    }
}

