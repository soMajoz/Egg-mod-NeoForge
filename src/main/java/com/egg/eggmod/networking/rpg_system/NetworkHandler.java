package com.egg.eggmod.networking.rpg_system;

import com.egg.eggmod.Eggaddons;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class NetworkHandler {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                LevelUpPayload.TYPE,
                LevelUpPayload.STREAM_CODEC,
                ClientPayloadHandler::handleLevelUp
        );
    }
}
