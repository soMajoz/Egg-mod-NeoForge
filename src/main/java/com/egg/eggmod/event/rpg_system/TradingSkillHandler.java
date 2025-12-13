package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public class TradingSkillHandler {

    /**
     * Вызывается, когда у игрока (seller) что-то купили.
     */
    public static void onTransaction(ServerPlayer seller, ServerPlayer buyer, int price) {
        // Защита от накрутки (покупка у самого себя)
        if (seller.getUUID().equals(buyer.getUUID())) return;

        // Опыт за продажу (фиксированный 50, как просили)
        int xpGain = 50;

        PlayerProgression p = seller.getData(AttachmentRegistry.PLAYER_PROGRESSION);

        long currentXp = p.getSkillXpMap().getOrDefault("trading", 0L);
        int oldLevel = ProgressionMath.getTradingLevel(currentXp);

        p.addSkillXp("trading", xpGain);

        int newLevel = ProgressionMath.getTradingLevel(p.getSkillXpMap().getOrDefault("trading", 0L));

        if (newLevel > oldLevel) {
            // 1. Выдаем награду за уровни (Global XP)
            // Trading levels (max 25) logic matches checkAndRewardSkillLevelUp internally logic structure (looping rewards)
            // But we need to call it specifically.
            // ВНИМАНИЕ: checkAndRewardSkillLevelUp рассчитан на награды 50/100. Это нам подходит.
            ProgressionMath.checkAndRewardSkillLevelUp(seller, p, oldLevel, newLevel, "Навык Торговли");

            // 2. Уведомление о новых слотах
            if (newLevel % 2 == 0) {
                int slots = ProgressionMath.getTradingSlots(newLevel);
                seller.sendSystemMessage(Component.literal("§6[Торговля] §eВы получили новый слот для магазина! Теперь слотов: " + slots));
                // ТУТ ВАЖНО: Тебе нужно реально обновить кол-во слотов в твоем моде магазина,
                // если оно хранится где-то в PlayerShopData.
                // Например: updateShopSlots(seller, slots);
            }
        } else {
            // Если нет левел-апа, просто синхронизируем данные
            PacketDistributor.sendToPlayer(seller, new SyncDataPayload(
                    p.getEggXp(), p.getSkillXpMap(), p.getMobKillsMap()));
        }

        seller.sendSystemMessage(Component.literal("§6+ " + xpGain + " Trading XP").withStyle(ChatFormatting.GOLD), true);
    }
}
