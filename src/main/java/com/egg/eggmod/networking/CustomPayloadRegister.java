package com.egg.eggmod.networking;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.networking.items.true_totem.ClientTotemAnimPayloadHandler;
import com.egg.eggmod.networking.items.true_totem.ServerTotemAnimPayloadHandler;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.registration.HandlerThread;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid= Eggaddons.MODID)
public class CustomPayloadRegister {
    @SubscribeEvent // on the mod event bus
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1")
                .executesOn(HandlerThread.NETWORK);
        registrar.playToClient(
                TotemData.TYPE,
                TotemData.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientTotemAnimPayloadHandler::handleDataOnMain,
                        ServerTotemAnimPayloadHandler::handleDataOnMain
                )
        );
        registrar.playBidirectional(
                ShopBuyPacket.TYPE,
                ShopBuyPacket.STREAM_CODEC,
                ShopBuyPacket::handle
        );
        registrar.playToClient(
                OpenShopScreenPacket.TYPE,
                OpenShopScreenPacket.STREAM_CODEC,
                OpenShopScreenPacket::handle
        );
    }
}