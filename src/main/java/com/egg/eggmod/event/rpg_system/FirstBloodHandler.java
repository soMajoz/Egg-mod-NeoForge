package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.advancements.EggCriteriaTriggers;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.item.ModItems; // Убедитесь, что импорт монет верный
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class FirstBloodHandler {

    /**
     * Вызывается при смерти моба, если убийца - игрок.
     * @param player Игрок, убивший моба
     * @param victim Убитый моб
     * @param progression Данные прогрессии игрока (из attachment)
     */
    public static void handleFirstBlood(ServerPlayer player, LivingEntity victim, PlayerProgression progression) {
        // Получаем ID моба (например, "minecraft:zombie")
        String mobId = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).toString();

        // Проверяем, убивал ли игрок этого моба ранее
        if (!progression.hasClaimedFirstKill(mobId)) {

            // 1. Записываем, что убийство совершено (сохранение прогресса)
            progression.setClaimedFirstKill(mobId);

            // 2. Выдача награды (Монеты)
            // Шанс: обычно железные монеты, редко золотая
            int rng = player.getRandom().nextInt(10) + 1;
            ItemStack rewardStack;

            if (rng == 10) {
                rewardStack = new ItemStack(ModItems.GOLD_COIN.get()); // 1 Золотая
            } else {
                rewardStack = new ItemStack(ModItems.IRON_COIN.get(), rng); // 1-9 Железных
            }


            // Проверяем, что жертва существует и мы на сервере (важно для спавна энтити)
            if (victim != null && !victim.level().isClientSide()) {
                // spawnAtLocation выбрасывает предмет из позиции entity
                victim.spawnAtLocation(rewardStack);
            }

            // Триггер достижения для золотых монет (если выдали золотую)
            if (rng == 10) {
                int totalGoldCoins = countGoldCoins(player);
                EggCriteriaTriggers.GOLD_COINS.get().trigger(player, totalGoldCoins);
            }

            // 3. ФИКС: Цветокоррекция сообщения
            // Формат: [Мечи] Первая кровь! (Золотой) + Имя моба (Красный)
            MutableComponent message = Component.literal("§6§l⚔ Первая кровь! §r§7Вы впервые убили: ")
                    .append(victim.getDisplayName().copy().withStyle(ChatFormatting.RED));

            player.sendSystemMessage(message);

            // 4. ФИКС: Звук
            // playNotifySound играет звук ТОЛЬКО для этого игрока (не на весь сервер)
            // Используем EXPERIENCE_ORB_PICKUP для "обычного", не грандиозного эффекта
            player.playNotifySound(
                    SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS,
                    1.0f,  // Громкость
                    1.2f   // Питч (немного выше обычного, чтобы звучало приятнее)
            );
        }
    }

    /**
     * Подсчитывает общее количество золотых монет в инвентаре игрока.
     */
    private static int countGoldCoins(ServerPlayer player) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == ModItems.GOLD_COIN.get()) {
                total += stack.getCount();
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.getItem() == ModItems.GOLD_COIN.get()) {
            total += offhand.getCount();
        }
        return total;
    }
}
