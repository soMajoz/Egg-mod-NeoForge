package com.egg.eggmod.item;

import com.egg.eggmod.Config;
import com.egg.eggmod.Eggaddons;
import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

import java.util.Random;

import static com.egg.eggmod.item.ModItems.TRUE_TOTEM;

@EventBusSubscriber(modid= Eggaddons.MODID)
public class DefaultEventOverrides {
    public static final Random RAND = new Random();
    public static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    static public void LivingUseTotemEvent(LivingUseTotemEvent event) {
        int rnd = RAND.nextInt() % 100;
        int chance = Config.FAULTY_TOTEM_CHANCE.getAsInt();

        ServerPlayer ply = (ServerPlayer)event.getEntity();
        if (rnd < chance || event.getTotem().is(TRUE_TOTEM)) {
            Component chatComponent = Component.translatable("title.eggaddons.totem_of_undying.worked");
            ply.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
            ply.connection.send(new ClientboundSetTitleTextPacket(chatComponent));
        } else {
            event.setCanceled(true);
            Component chatComponent = Component.literal("title.eggaddons.totem_of_undying.didntwork");
            ply.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
            ply.connection.send(new ClientboundSetTitleTextPacket(chatComponent));
        }
    }
}
