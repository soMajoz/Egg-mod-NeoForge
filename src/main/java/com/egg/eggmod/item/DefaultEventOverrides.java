package com.egg.eggmod.item;

import com.egg.eggmod.ServerConfig;
import com.egg.eggmod.Eggaddons;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.minecraft.network.chat.Component;

import java.util.Random;

import static com.egg.eggmod.item.ModItems.TRUE_TOTEM;

@EventBusSubscriber(modid= Eggaddons.MODID)
public class DefaultEventOverrides {
    public static final Random RAND = new Random();

    @SubscribeEvent
    static public void LivingUseTotemEvent(LivingUseTotemEvent event) {
        int rnd = RAND.nextInt() % 100;
        int chance = ServerConfig.FAULTY_TOTEM_CHANCE_VALUE;

        ServerPlayer ply = (ServerPlayer)event.getEntity();
        if (rnd < chance || event.getTotem().is(TRUE_TOTEM)) {
            Component chatComponent = Component.translatable("title.eggaddons.totem_of_undying.worked");
            ply.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
            ply.connection.send(new ClientboundSetTitleTextPacket(chatComponent));
        } else {
            event.setCanceled(true);
            Component chatComponent = Component.translatable("title.eggaddons.totem_of_undying.didntwork");
            ply.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
            ply.connection.send(new ClientboundSetTitleTextPacket(chatComponent));
        }
    }
}
