package com.egg.eggmod.event;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;

/**
 * Обработчик клонирования игрока при смерти.
 * Копирует все необходимые данные от старого игрока к новому, включая:
 * - PlayerProgression (опыт, навыки, киллы)
 * - PersistentData (флаги первого входа и другие данные)
 */
@EventBusSubscriber(modid = Eggaddons.MODID)
public class PlayerCloneHandler {

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer newPlayer)) return;
        if (!(event.getOriginal() instanceof ServerPlayer oldPlayer)) return;

        // Копируем данные прогрессии
        copyPlayerProgression(oldPlayer, newPlayer);

        // Копируем persistentData (включая флаг hasReceivedCodex)
        copyPersistentData(oldPlayer, newPlayer);

        // Синхронизируем данные с клиентом
        syncAllData(newPlayer);
    }

    /**
     * Копирует данные прогрессии игрока (опыт, навыки, киллы, firstKillClaimed).
     * Использует сериализацию/десериализацию для надежного копирования всех данных.
     */
    private static void copyPlayerProgression(ServerPlayer oldPlayer, ServerPlayer newPlayer) {
        var oldProg = oldPlayer.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        var newProg = newPlayer.getData(AttachmentRegistry.PLAYER_PROGRESSION);

        // Используем сериализацию/десериализацию для копирования всех данных прогрессии
        // Это гарантирует, что все поля будут скопированы, включая firstKillClaimed
        var provider = oldPlayer.server.registryAccess();
        CompoundTag oldTag = oldProg.serializeNBT(provider);
        newProg.deserializeNBT(provider, oldTag);
    }

    /**
     * Копирует persistentData игрока (флаги первого входа и другие данные).
     * Это важно для предотвращения повторной выдачи кодекса при смерти и перезаходе.
     */
    private static void copyPersistentData(ServerPlayer oldPlayer, ServerPlayer newPlayer) {
        var oldData = oldPlayer.getPersistentData();
        var newData = newPlayer.getPersistentData();

        // Копируем все данные из старого persistentData в новый
        // В NeoForge persistentData это CompoundTag, который можно скопировать через merge
        // merge копирует все ключи из старого в новый, перезаписывая существующие
        newData.merge(oldData.copy());
    }

    /**
     * Синхронизирует все данные прогрессии с клиентом.
     */
    private static void syncAllData(ServerPlayer player) {
        var p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        PacketDistributor.sendToPlayer(player, new SyncDataPayload(
                p.getEggXp(),
                p.getSkillXpMap() != null ? p.getSkillXpMap() : new HashMap<>(),
                p.getMobKillsMap() != null ? p.getMobKillsMap() : new HashMap<>()
        ));
    }
}

