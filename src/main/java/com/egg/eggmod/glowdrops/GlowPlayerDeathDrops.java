package com.egg.eggmod.glowdrops;

import com.egg.eggmod.Eggaddons;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

import java.util.Collection;
import java.util.Random;

@EventBusSubscriber(modid= Eggaddons.MODID)
public class GlowPlayerDeathDrops {
    private static final Random RAND = new Random();

    @SubscribeEvent
    public static void LivingDropsEvent(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Player)) {
            return;
        }

        Collection<ItemEntity> items = event.getDrops();
        for (ItemEntity item : items) {
            item.setGlowingTag(true);
            item.setDeltaMovement(-0.2 + 0.4 * RAND.nextDouble(), 0.2, -0.2 + 0.4 * RAND.nextDouble());
        }
    }
}
