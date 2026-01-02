package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import com.egg.eggmod.utils.PlacedBlockTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class FarmingSkillHandler {

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;

        BlockState state = event.getState();
        Block block = state.getBlock();

        // Проверяем, что это урожай и он созрел
        boolean isMature = false;
        int xpToGive = 0;
        ItemStack bonusDrop = ItemStack.EMPTY;

        // 1. Обычные культуры (Wheat, Carrot, Potato, Beetroot)
        if (block instanceof CropBlock crop) {
            if (crop.isMaxAge(state)) {
                isMature = true;
                if (block == Blocks.WHEAT) { xpToGive = 15; bonusDrop = new ItemStack(Items.WHEAT); }
                else if (block == Blocks.CARROTS) { xpToGive = 15; bonusDrop = new ItemStack(Items.CARROT); }
                else if (block == Blocks.POTATOES) { xpToGive = 15; bonusDrop = new ItemStack(Items.POTATO); }
                else if (block == Blocks.BEETROOTS) { xpToGive = 20; bonusDrop = new ItemStack(Items.BEETROOT); }
            }
        }
        // 2. Nether Wart
        else if (block == Blocks.NETHER_WART) {
            if (state.getValue(NetherWartBlock.AGE) >= 3) {
                isMature = true;
                xpToGive = 30; // Сложнее найти
                bonusDrop = new ItemStack(Items.NETHER_WART);
            }
        }
        // 3. Melon & Pumpkin (блоками)
        else if (block == Blocks.MELON) {
            isMature = true;
            xpToGive = 20;
            bonusDrop = new ItemStack(Items.MELON_SLICE);
        }
        else if (block == Blocks.PUMPKIN) {
            isMature = true;
            xpToGive = 20;
            bonusDrop = new ItemStack(Items.PUMPKIN);
        }

        // Проверка: опыт дается только за натурально сгенерированные блоки
        // Если блок был поставлен игроком, не даем опыт
        if (isMature && xpToGive > 0) {
            BlockPos pos = event.getPos();
            // Проверяем, был ли блок поставлен этим же игроком
            if (PlacedBlockTracker.wasPlacedByPlayer(player.level(), pos, player)) {
                return; // Блок был поставлен этим игроком, не даем опыт
            }
            // Удаляем блок из трекера после проверки (если он был там)
            PlacedBlockTracker.removePlaced(player.level(), pos);
            PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

            // --- Выдача опыта ---
            long currentXp = p.getSkillXpMap().getOrDefault("farming", 0L);
            int oldLevel = ProgressionMath.getSkillLevel(currentXp);

            p.addSkillXp("farming", xpToGive);

            int newLevel = ProgressionMath.getSkillLevel(p.getSkillXpMap().getOrDefault("farming", 0L));

            ProgressionMath.checkAndRewardSkillLevelUp(player, p, oldLevel, newLevel, "Навык Фермерства");

            PacketDistributor.sendToPlayer(player, new SyncDataPayload(
                    p.getEggXp(),
                    p.getSkillXpMap() != null ? p.getSkillXpMap() : new HashMap<>(),
                    p.getMobKillsMap() != null ? p.getMobKillsMap() : new HashMap<>()
            ));

            player.displayClientMessage(Component.literal("§a+ " + xpToGive + " Farming XP"), true);

            // --- Бонус Дропа (25% на 50 уровне = 0.5% за уровень) ---
            float bonusChance = oldLevel * 0.005f; // Ур 50 * 0.005 = 0.25 (25%)

            if (!bonusDrop.isEmpty() && player.getRandom().nextFloat() < bonusChance) {
                ItemEntity entity = new ItemEntity(player.level(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, bonusDrop);
                entity.setDefaultPickUpDelay();
                player.level().addFreshEntity(entity);

                // Эффект (звук)
                player.level().playSound(null, pos, net.minecraft.sounds.SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.2f, 1.5f);
            }
        }
    }
}
