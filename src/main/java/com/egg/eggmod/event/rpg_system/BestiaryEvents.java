package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class BestiaryEvents {

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            LivingEntity victim = event.getEntity();

            // 1. Проверка на враждебность (Мирные мобы не враги)
            boolean isEnemy = victim instanceof Enemy;

            PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            String mobId = EntityType.getKey(victim.getType()).toString();
            Component mobName = victim.getType().getDescription();

            // --- ПЕРВАЯ КРОВЬ (First Blood) ---
            if (!progression.hasClaimedFirstKill(mobId)) {
                progression.setClaimedFirstKill(mobId);
                int silverAmount = player.getRandom().nextInt(10) + 1;
                ItemStack rewardStack;
                String rewardText;

                if (silverAmount == 10) {
                    rewardStack = new ItemStack(ModItems.GOLD_COIN.get());
                    rewardText = "§6Золотую Монету";
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            net.minecraft.sounds.SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                            net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
                } else {
                    rewardStack = new ItemStack(ModItems.IRON_COIN.get(), silverAmount);
                    rewardText = "§f" + silverAmount + " Железных Монет";
                }
                if (!player.getInventory().add(rewardStack)) player.drop(rewardStack, false);
                player.sendSystemMessage(Component.literal("§6Первая Кровь! Вы убили ")
                        .append(mobName).append(" и получили " + rewardText + "!"));
            }

            // --- БЕСТИАРИЙ (Считаем всех) ---
            progression.addKill(mobId);

            // --- COMBAT XP (Только за врагов) ---
            if (isEnemy) {
                // 3. Динамический опыт: HP / 2
                float maxHealth = victim.getMaxHealth();
                int combatXp = (int) Math.ceil(maxHealth / 2.0f);

                // Ограничиваем от 1 до 500 XP
                combatXp = Math.max(1, Math.min(combatXp, 500));

                progression.addSkillXp("combat", combatXp);
                player.displayClientMessage(Component.literal("§c+ " + combatXp + " Combat XP"), true);
            }

            syncAllData(player);
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            var progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            String mobId = EntityType.getKey(event.getEntity().getType()).toString();
            int kills = progression.getMobKillsMap().getOrDefault(mobId, 0);

            // Получаем уровень бестиария по новой формуле
            int level = ProgressionMath.getBestiaryLevel(kills);

            if (level > 0) {
                int milestones = level / 5;
                int damageLevels = level - milestones;
                float bonusDamage = damageLevels * 0.1f;
                if (bonusDamage > 0) event.setAmount(event.getAmount() + bonusDamage);
            }
        }
    }

    @SubscribeEvent
    public static void onAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        AdvancementHolder advancement = event.getAdvancement();
        Optional<DisplayInfo> displayOpt = advancement.value().display();
        if (displayOpt.isEmpty()) return;

        PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        DisplayInfo display = displayOpt.get();
        AdvancementType type = display.getType();
        long xpReward = 0;

        if (type == AdvancementType.TASK) xpReward = 50;
        else if (type == AdvancementType.GOAL) xpReward = 150;
        else if (type == AdvancementType.CHALLENGE) xpReward = 500;

        if (xpReward > 0) addXpWithCheck(player, progression, xpReward);
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) syncAllData(player);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) syncAllData(player);
    }

    private static void syncAllData(ServerPlayer player) {
        var p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        Map<String, Long> skills = p.getSkillXpMap();
        if (skills == null) skills = new HashMap<>();
        Map<String, Integer> kills = p.getMobKillsMap();
        if (kills == null) kills = new HashMap<>();

        PacketDistributor.sendToPlayer(player, new SyncDataPayload(p.getEggXp(), skills, kills));
    }

    private static void addXpWithCheck(ServerPlayer player, PlayerProgression progression, long amount) {
        long oldXp = progression.getEggXp();
        int oldLvl = ProgressionMath.getEggLevel(oldXp);

        progression.addEggXp(amount);

        long newXp = progression.getEggXp();
        int newLvl = ProgressionMath.getEggLevel(newXp);

        syncAllData(player);
        PacketDistributor.sendToPlayer(player, new XpGainPayload(amount, newXp));

        if (newLvl > oldLvl) {
            PacketDistributor.sendToPlayer(player, new LevelUpPayload(newLvl, "Уровень повышен!"));
            player.setHealth(player.getMaxHealth());
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP, net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }
}
