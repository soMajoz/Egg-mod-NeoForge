package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
import com.egg.eggmod.networking.rpg_system.LevelUpPayload;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class FishingSkillHandler {

    private static final int XP_COMMON = 15;
    private static final int XP_UNCOMMON = 40;
    private static final int XP_RARE = 100;
    private static final int XP_EPIC = 250;
    private static final int XP_SPECIAL = 600;

    @SubscribeEvent
    public static void onItemFished(ItemFishedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        // 1. Считаем опыт за ВАНИЛЬНЫЙ улов
        int totalXp = 0;
        for (ItemStack drop : event.getDrops()) {
            totalXp += getXpForCatch(drop);
        }

        PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        long currentXp = p.getSkillXpMap().getOrDefault("fishing", 0L);
        int oldLevel = ProgressionMath.getSkillLevel(currentXp);

        // --- МЕХАНИКА СОКРОВИЩ ---
        // Шанс: 1% за уровень (1 ур = 1%, 50 ур = 50%)
        float treasureChance = oldLevel * 0.01f;
        if (treasureChance < 0.01f) treasureChance = 0.01f;

        float roll = player.getRandom().nextFloat();

        // DEBUG (Only for OP)
        if (player.hasPermissions(2)) {
            String chancePercent = String.format("%.1f", treasureChance * 100);
            String rollPercent = String.format("%.1f", roll * 100);
            String color = (roll < treasureChance) ? "§a" : "§c";
            player.sendSystemMessage(Component.literal("§8[EggDebug] §7Lvl: " + oldLevel + " | Chance: " + chancePercent + "% | Roll: " + color + rollPercent + "%"));
        }

        if (roll < treasureChance) {
            ItemStack treasure = getWeightedTreasure(oldLevel, player.getRandom());

            if (!treasure.isEmpty()) {
                FishingHook hook = event.getHookEntity();
                double spawnX = (hook != null) ? hook.getX() : player.getX();
                double spawnY = (hook != null) ? hook.getY() : player.getY() + 0.5;
                double spawnZ = (hook != null) ? hook.getZ() : player.getZ();

                ItemEntity entityItem = new ItemEntity(player.level(), spawnX, spawnY, spawnZ, treasure.copy());

                // --- ФИЗИКА ПОЛЕТА ---
                if (hook != null) {
                    double dX = player.getX() - spawnX;
                    double dY = player.getY() - spawnY;
                    double dZ = player.getZ() - spawnZ;

                    // Скорость полета (0.08 - плавно)
                    double speed = 0.08;

                    // Расчет дуги
                    double arcHeight = Math.sqrt(dX * dX + dZ * dZ) * 0.04;

                    // Убран +0.1, теперь предмет летит строго по рассчитанной дуге
                    entityItem.setDeltaMovement(
                            dX * speed,
                            dY * speed + arcHeight,
                            dZ * speed
                    );
                } else {
                    entityItem.setDeltaMovement(0, 0.2, 0);
                }

                entityItem.setNoPickUpDelay();
                player.level().addFreshEntity(entityItem);

                player.sendSystemMessage(Component.literal("§6★ СУПЕР УЛОВ! Вы нашли: §e" + treasure.getHoverName().getString())
                        .withStyle(ChatFormatting.GOLD));

                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 2.0f);

                totalXp += 500;
            }
        }

        // --- ВЫДАЧА ОПЫТА ---
        if (totalXp > 0) {
            p.addSkillXp("fishing", totalXp);
            int newLevel = ProgressionMath.getSkillLevel(p.getSkillXpMap().getOrDefault("fishing", 0L));

            if (newLevel > oldLevel) {
                notifyLevelUp(player, "Навык Рыбалки", newLevel);
            }

            PacketDistributor.sendToPlayer(player, new SyncDataPayload(
                    p.getEggXp(),
                    p.getSkillXpMap() != null ? p.getSkillXpMap() : new HashMap<>(),
                    p.getMobKillsMap() != null ? p.getMobKillsMap() : new HashMap<>()
            ));

            player.sendSystemMessage(Component.literal("§b+ " + totalXp + " Fishing XP")
                    .withStyle(ChatFormatting.BOLD), true);
        }
    }

    private static ItemStack getWeightedTreasure(int level, RandomSource random) {
        WeightedLootTable lootTable = new WeightedLootTable();
        // === ОБЫЧНЫЙ ЛУТ ===
        lootTable.add(new ItemStack(Items.IRON_NUGGET, random.nextInt(3) + 3), 50);
        lootTable.add(new ItemStack(Items.GOLD_NUGGET, random.nextInt(3) + 3), 40);
        lootTable.add(new ItemStack(Items.COAL, random.nextInt(3) + 1), 40);
        lootTable.add(new ItemStack(Items.LEATHER), 30);
        lootTable.add(new ItemStack(Items.STRING, 2), 30);
        lootTable.add(new ItemStack(Items.BONE_MEAL, 3), 30);

        // === РЕДКИЙ ЛУТ (с 5 уровня) ===
        if (level >= 5) {
            lootTable.add(new ItemStack(Items.IRON_INGOT), 15);
            lootTable.add(new ItemStack(Items.GOLD_INGOT), 10);
            lootTable.add(new ItemStack(Items.REDSTONE, 4), 10);
            lootTable.add(new ItemStack(Items.LAPIS_LAZULI, 4), 10);
            lootTable.add(new ItemStack(Items.SLIME_BALL), 10);
        }

        // === ЭПИЧЕСКИЙ ЛУТ (с 15 уровня) ===
        if (level >= 15) {
            lootTable.add(new ItemStack(Items.DIAMOND), 2);
            lootTable.add(new ItemStack(Items.EMERALD), 3);
            lootTable.add(new ItemStack(Items.EXPERIENCE_BOTTLE, 3), 5);
            lootTable.add(new ItemStack(Items.GOLDEN_APPLE), 2);
            lootTable.add(new ItemStack(Items.NAME_TAG), 3);
        }

        // === ЛЕГЕНДАРНЫЙ ЛУТ (с 30 уровня) ===
        if (level >= 30) {
            // Убран Netherite Scrap
            lootTable.add(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), 1);
        }

        return lootTable.roll(random);
    }

    private static void notifyLevelUp(ServerPlayer player, String skillName, int newLevel) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
        PacketDistributor.sendToPlayer(player, new LevelUpPayload(newLevel, skillName));
    }

    private static int getXpForCatch(ItemStack stack) {
        if (stack.is(Items.ENCHANTED_BOOK) || stack.is(Items.NAUTILUS_SHELL) || stack.is(Items.HEART_OF_THE_SEA)) return XP_SPECIAL;
        if (stack.is(Items.NAME_TAG) || stack.is(Items.SADDLE) || stack.is(Items.BOW) || stack.is(Items.FISHING_ROD)) return XP_EPIC;
        if (stack.is(Items.PUFFERFISH) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.LILY_PAD) || stack.is(Items.INK_SAC) || stack.is(Items.COCOA_BEANS)) return XP_RARE;
        if (stack.is(Items.COD) || stack.is(Items.SALMON)) return XP_UNCOMMON;
        return XP_COMMON;
    }

    private static class WeightedLootTable {
        private final List<LootEntry> entries = new ArrayList<>();
        private int totalWeight = 0;

        public void add(ItemStack item, int weight) {
            entries.add(new LootEntry(item, weight));
            totalWeight += weight;
        }

        public ItemStack roll(RandomSource random) {
            if (totalWeight <= 0) return ItemStack.EMPTY;
            int currentWeight = random.nextInt(totalWeight);
            for (LootEntry entry : entries) {
                currentWeight -= entry.weight;
                if (currentWeight < 0) return entry.item.copy();
            }
            return ItemStack.EMPTY;
        }

        private record LootEntry(ItemStack item, int weight) {}
    }
}
