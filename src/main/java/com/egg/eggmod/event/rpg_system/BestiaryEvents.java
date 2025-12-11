package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.item.ModItems;
import com.egg.eggmod.networking.rpg_system.LevelUpPayload;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import com.egg.eggmod.networking.rpg_system.XpGainPayload;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class BestiaryEvents {

    // 1. УБИЙСТВА МОБОВ
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            String mobId = EntityType.getKey(event.getEntity().getType()).toString();
            Component mobName = event.getEntity().getType().getDescription();

            // --- ПЕРВАЯ КРОВЬ ---
            if (!progression.hasClaimedFirstKill(mobId)) {
                progression.setClaimedFirstKill(mobId);

                // Рандом серебра (1-10)
                int silverAmount = player.getRandom().nextInt(10) + 1; // 1..10

                ItemStack rewardStack;
                String rewardText;

                // ДЖЕКПОТ (Шанс 10%)
                if (silverAmount == 10) {
                    rewardStack = new ItemStack(ModItems.GOLD_COIN.get());
                    rewardText = "§6Золотую Монету";

                    // Звуковой эффект победы
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            net.minecraft.sounds.SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                            net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
                } else {
                    // Обычная награда (Серебро)
                    // ВАЖНО: Если SILVER_COIN нет, используй IRON_COIN
                    rewardStack = new ItemStack(ModItems.IRON_COIN.get(), silverAmount);
                    rewardText = "§f" + silverAmount + " Железных Монет";
                }

                if (!player.getInventory().add(rewardStack)) player.drop(rewardStack, false);

                player.sendSystemMessage(Component.literal("§6Первая Кровь! Вы убили ")
                        .append(mobName).append(" и получили " + rewardText + "!"));
            }

            // --- БЕСТИАРИЙ & XP ---
            progression.addKill(mobId);

            // Начисление опыта навыка "Combat"
            progression.addSkillXp("combat", 10); // +10 Combat XP

            // Начисление общего Egg XP
            long xpGain = 15;
            addXpWithCheck(player, progression, xpGain);
        }
    }

    // 2. АЧИВКИ
    @SubscribeEvent
    public static void onAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        AdvancementHolder advancement = event.getAdvancement();
        Optional<DisplayInfo> displayOpt = advancement.value().display();

        if (displayOpt.isEmpty()) return;

        PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        DisplayInfo display = displayOpt.get();
        AdvancementType type = display.getType(); // TASK, GOAL, CHALLENGE

        long xpReward = 0;
        if (type == AdvancementType.TASK) xpReward = 50;
        else if (type == AdvancementType.GOAL) xpReward = 150;
        else if (type == AdvancementType.CHALLENGE) xpReward = 500;

        if (xpReward > 0) {
            addXpWithCheck(player, progression, xpReward);
        }
    }

    // 3. СИНХРОНИЗАЦИЯ ПРИ ВХОДЕ
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncAllData(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncAllData(player);
        }
    }

    // --- УТИЛИТА: Полная Синхронизация ---
    private static void syncAllData(ServerPlayer player) {
        var p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

        // ЗАЩИТА ОТ NULL (Чтобы избежать крашей при кодировании пакета)
        Map<String, Long> skills = p.getSkillXpMap();
        if (skills == null) skills = new HashMap<>();

        Map<String, Integer> kills = p.getMobKillsMap();
        if (kills == null) kills = new HashMap<>();

        // Отправляем пакет
        PacketDistributor.sendToPlayer(player, new SyncDataPayload(
                p.getEggXp(),
                skills,
                kills
        ));

        // DEBUG
        // System.out.println("EGGMOD SYNC: Sent data to " + player.getName().getString());
    }

    // --- УТИЛИТА: Начисление XP с чеками ---
    private static void addXpWithCheck(ServerPlayer player, PlayerProgression progression, long amount) {
        long oldXp = progression.getEggXp();
        int oldLvl = (oldXp < 100) ? 1 : (int) (Math.log(oldXp / 100.0) / Math.log(1.5)) + 2;

        progression.addEggXp(amount);

        long newXp = progression.getEggXp();
        int newLvl = (newXp < 100) ? 1 : (int) (Math.log(newXp / 100.0) / Math.log(1.5)) + 2;

        // ВАЖНО: Вызываем полную синхронизацию, чтобы клиент увидел изменения сразу
        syncAllData(player);

        // Визуал (Action Bar)
        PacketDistributor.sendToPlayer(player, new XpGainPayload(amount, newXp));

        // Level Up (Тост + Хил)
        if (newLvl > oldLvl) {
            PacketDistributor.sendToPlayer(player, new LevelUpPayload(newLvl, "Уровень повышен!"));
            player.setHealth(player.getMaxHealth());

            // Звук повышения уровня
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }


    // 4. БОНУС К УРОНУ ОТ БЕСТИАРИЯ
    @SubscribeEvent
    public static void onIncomingDamage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        // Проверяем, что источник урона - Игрок
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            var progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            String mobId = EntityType.getKey(event.getEntity().getType()).toString();

            // Считаем уровень бестиария
            int kills = progression.getMobKillsMap().getOrDefault(mobId, 0);
            int level = Math.min(25, kills / 10);

            if (level > 0) {
                // Бонус: +0.1 урона за уровень (кроме 5, 10, 15...)
                int milestones = level / 5;
                int damageLevels = level - milestones;

                float bonusDamage = damageLevels * 0.1f;

                if (bonusDamage > 0) {
                    // В LivingIncomingDamageEvent метод setAmount работает стабильно
                    event.setAmount(event.getAmount() + bonusDamage);
                }
            }
        }
    }

}
