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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class BestiaryEvents {

    // --- ДРОП (Суммируем шансы + Выбираем ОДИН предмет) ---
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;

        LivingEntity victim = event.getEntity();
        PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

        // 1. Combat Bonus: 0.5% за уровень (10 ур = 5%)
        long combatXp = p.getSkillXpMap().getOrDefault("combat", 0L);
        int combatLevel = ProgressionMath.getSkillLevel(combatXp);
        float combatChance = combatLevel * 0.005f;

        // 2. Bestiary Bonus: 1% за каждые 5 уровней (25 ур = 5%)
        String mobId = EntityType.getKey(victim.getType()).toString();
        int kills = p.getMobKillsMap().getOrDefault(mobId, 0);
        int bestiaryLevel = ProgressionMath.getBestiaryLevel(kills);
        float bestiaryChance = (bestiaryLevel / 5) * 0.01f;

        // СУММИРУЕМ ШАНСЫ
        float totalChance = combatChance + bestiaryChance;

        Collection<ItemEntity> drops = event.getDrops();
        if (drops.isEmpty() || totalChance <= 0) return;

        // Роллим шанс один раз на всё событие
        float roll = player.getRandom().nextFloat();
        boolean success = roll < totalChance;

        // DEBUG INFO
        if (player.hasPermissions(2)) {
            String cStr = String.format("%.1f", combatChance * 100);
            String bStr = String.format("%.1f", bestiaryChance * 100);
            String tStr = String.format("%.1f", totalChance * 100);
            String rStr = String.format("%.1f", roll * 100);
            String color = success ? "§a" : "§c";

            player.sendSystemMessage(Component.literal("§8[EggDebug Drop] Chance: " + tStr + "% (" + cStr + "+" + bStr + ") | Roll: " + color + rStr + "%"));
        }

        if (success) {
            // Превращаем коллекцию в список, чтобы можно было взять по индексу
            java.util.List<ItemEntity> dropList = new java.util.ArrayList<>(drops);
            if (dropList.isEmpty()) return;

            // Выбираем ОДИН случайный предмет из выпавших
            int randomIndex = player.getRandom().nextInt(dropList.size());
            ItemEntity chosenEntity = dropList.get(randomIndex);

            // Дублируем его
            ItemStack originalStack = chosenEntity.getItem();
            ItemStack bonusStack = originalStack.copy();

            ItemEntity bonusEntity = new ItemEntity(victim.level(), victim.getX(), victim.getY(), victim.getZ(), bonusStack);
            bonusEntity.setDefaultPickUpDelay();

            // Добавляем бонусный предмет в мир (в список дропа события)
            event.getDrops().add(bonusEntity);

            if (player.hasPermissions(2)) {
                player.sendSystemMessage(Component.literal("§6★ BONUS DROP: " + originalStack.getHoverName().getString() + " (x" + bonusStack.getCount() + ")"));
            }
        }
    }


    // --- УРОН (Дебаг) ---
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            var progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            String mobId = EntityType.getKey(event.getEntity().getType()).toString();
            int kills = progression.getMobKillsMap().getOrDefault(mobId, 0);

            int level = ProgressionMath.getBestiaryLevel(kills);
            if (level > 0) {
                // +1 урон за каждые 5 уровней
                float bonusDamage = (level / 5) * 1.0f;

                if (bonusDamage > 0) {
                    float originalDamage = event.getAmount();
                    event.setAmount(originalDamage + bonusDamage);

                    // DEBUG INFO
                    if (player.hasPermissions(2)) {
                        String total = String.format("%.1f", originalDamage + bonusDamage);
                        player.sendSystemMessage(Component.literal("§8[EggDebug Dmg] Base: " + originalDamage + " + Bonus: §a" + bonusDamage + "§8 = §c" + total));
                    }
                }
            }
        }
    }

    // --- СМЕРТЬ (Опыт и Киллы) ---
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            LivingEntity victim = event.getEntity();
            boolean isEnemy = victim instanceof Enemy;

            PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            String mobId = EntityType.getKey(victim.getType()).toString();
            Component mobName = victim.getType().getDescription();

            // First Blood
            if (!progression.hasClaimedFirstKill(mobId)) {
                progression.setClaimedFirstKill(mobId);
                int silverAmount = player.getRandom().nextInt(10) + 1;
                ItemStack rewardStack;

                if (silverAmount == 10) {
                    rewardStack = new ItemStack(ModItems.GOLD_COIN.get());
                } else {
                    rewardStack = new ItemStack(ModItems.IRON_COIN.get(), silverAmount);
                }

                if (!player.getInventory().add(rewardStack)) player.drop(rewardStack, false);

                player.sendSystemMessage(Component.literal("§6Первая Кровь! Вы убили ").append(mobName));
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        net.minecraft.sounds.SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                        net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
            }

            progression.addKill(mobId);

            // Combat XP
            if (isEnemy) {
                float maxHealth = victim.getMaxHealth();
                int combatXp = (int) Math.ceil(maxHealth / 2.0f);
                combatXp = Math.max(1, Math.min(combatXp, 500));

                progression.addSkillXp("combat", combatXp);

                long currentXp = progression.getSkillXpMap().getOrDefault("combat", 0L);
                int oldLvl = ProgressionMath.getSkillLevel(currentXp - combatXp);
                int newLvl = ProgressionMath.getSkillLevel(currentXp);

                if (newLvl > oldLvl) {
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            net.minecraft.sounds.SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                            net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
                    PacketDistributor.sendToPlayer(player, new LevelUpPayload(newLvl, "Навык Боя"));
                }

                player.displayClientMessage(Component.literal("§c+ " + combatXp + " Combat XP"), true);
                syncAllData(player);
            } else {
                syncAllData(player);
            }
        }
    }

    // --- ОСТАЛЬНОЕ (Без изменений) ---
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
            PacketDistributor.sendToPlayer(player, new LevelUpPayload(newLvl, "Общий Уровень"));
            player.setHealth(player.getMaxHealth());
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP, net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }
}
