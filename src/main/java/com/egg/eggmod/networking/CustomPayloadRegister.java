package com.egg.eggmod.networking;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.networking.items.true_totem.ClientTotemAnimPayloadHandler;
import com.egg.eggmod.networking.items.true_totem.ServerTotemAnimPayloadHandler;
import com.egg.eggmod.networking.shop.OpenShopScreenPacket;
import com.egg.eggmod.networking.shop.ShopBuyPacket;
import com.egg.eggmod.networking.shop.SyncShopPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = Eggaddons.MODID) // ВАЖНО: bus = Bus.MOD
public class CustomPayloadRegister {

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1"); // Версия протокола

        // --- ТОТЕМ (Ваш существующий код) ---
        registrar.playToClient(
                TotemData.TYPE,
                TotemData.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientTotemAnimPayloadHandler::handleDataOnMain,
                        ServerTotemAnimPayloadHandler::handleDataOnMain
                )
        );

        // --- МАГАЗИН: ПОКУПКА (Клиент -> Сервер) ---
        // Используем playToServer, так как пакет идет только на сервер
        registrar.playToServer(
                ShopBuyPacket.TYPE,
                ShopBuyPacket.STREAM_CODEC,
                ShopBuyPacket::handle
        );

        // --- МАГАЗИН: ОТКРЫТИЕ GUI (Сервер -> Клиент) ---
        // Используем playToClient, так как пакет идет только на клиент
        registrar.playToClient(
                OpenShopScreenPacket.TYPE,
                OpenShopScreenPacket.STREAM_CODEC,
                OpenShopScreenPacket::handle
        );

        // Если вы добавили SyncShopPacket, его тоже регистрируем как playToClient
         registrar.playToClient(
              SyncShopPacket.TYPE,
              SyncShopPacket.STREAM_CODEC,
              SyncShopPacket::handle
         );
    }
}
