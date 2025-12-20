package com.egg.eggmod.utils;

import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.networking.base_server.AdvancementToastPacket;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class NotificationUtils {

    /**
     * Проигрывает звук ТОЛЬКО для указанного игрока (приватно).
     * Идеально для Level Up, UI кликов и т.д.
     */
    public static void playPrivateSound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.playNotifySound(sound, SoundSource.PLAYERS, volume, pitch);
    }

    /**
     * Отправляет всем игрокам уведомление о том, что кто-то получил ванильное достижение.
     * Уведомление приходит в виде Тоста (справа сверху) и слышно тихий звук.
     * Игроки могут отключить это командой /egg advancements disable.
     *
     * @param earner Игрок, получивший достижение
     * @param title Заголовок достижения
     * @param icon Иконка достижения
     * @param type Тип (TASK, GOAL, CHALLENGE)
     */
    public static void broadcastAdvancement(ServerPlayer earner, Component title, ItemStack icon, AdvancementType type) {
        // Пакет с данными для тоста
        AdvancementToastPacket packet = new AdvancementToastPacket(title, icon, type, earner.getDisplayName().getString());

        // Проходим по всем игрокам сервера
        for (ServerPlayer player : earner.server.getPlayerList().getPlayers()) {
            // Самому получателю не отправляем тост (ванилла сама покажет)
            if (player == earner) continue;

            PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

            // Проверяем настройку игрока
            if (progression.isShowAdvancements()) {
                // Отправляем пакет (Тост)
                PacketDistributor.sendToPlayer(player, packet);

                // Играем тихий звук "плинк" (приватно)
                playPrivateSound(player, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.3f, 1.5f);
            }
        }
    }

}
