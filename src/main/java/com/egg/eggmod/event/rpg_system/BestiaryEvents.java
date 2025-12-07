package com.egg.eggmod.event.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.item.ModItems;
import com.egg.eggmod.networking.rpg_system.LevelUpPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class BestiaryEvents {

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {

            var progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            String mobId = EntityType.getKey(event.getEntity().getType()).toString();

            // 1. Первая Кровь
            if (!progression.hasClaimedFirstKill(mobId)) {
                progression.setClaimedFirstKill(mobId);
                ItemStack coin = new ItemStack(ModItems.IRON_COIN.get());
                if (!player.getInventory().add(coin)) player.drop(coin, false);

                player.sendSystemMessage(Component.literal("§6Первая Кровь! Вы получили монету за " + mobId));
            }

            // 2. Начисление Опыта и Киллов
            progression.addKill(mobId);
            long oldLevel = progression.getEggXp() / 100; // Простая формула уровней (каждые 100 xp)
            progression.addEggXp(15); // +15 XP за убийство
            long newLevel = progression.getEggXp() / 100;

            // 3. Action Bar Уведомление
            Component msg = Component.literal("+15 XP ")
                    .withStyle(ChatFormatting.GOLD)
                    .append(Component.literal("(" + progression.getEggXp() + ")").withStyle(ChatFormatting.GRAY));
            player.displayClientMessage(msg, true);

            // 4. Проверка Level Up
            if (newLevel > oldLevel) {
                PacketDistributor.sendToPlayer(player, new LevelUpPayload((int)newLevel, "Награда: Больше лута!"));
            }
        }
    }
}
