package com.egg.eggmod.networking;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.networking.items.true_totem.ClientTotemAnimPayloadHandler;
import com.egg.eggmod.networking.items.true_totem.ServerTotemAnimPayloadHandler;
import com.egg.eggmod.networking.shop.OpenShopScreenPacket;
import com.egg.eggmod.networking.shop.ShopBuyPacket;
import com.egg.eggmod.networking.shop.ShopBuyPlayerPacket; // Не забудьте импорт!
import com.egg.eggmod.networking.shop.SyncShopPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

// ВАЖНО: Добавлено bus = EventBusSubscriber.Bus.MOD
@EventBusSubscriber(modid = Eggaddons.MODID)
public class CustomPayloadRegister {

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1"); // Версия протокола

        // --- ТОТЕМ ---
        registrar.playToClient(
                TotemData.TYPE,
                TotemData.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientTotemAnimPayloadHandler::handleDataOnMain,
                        ServerTotemAnimPayloadHandler::handleDataOnMain
                )
        );

        // --- МАГАЗИН: ПОКУПКА АДМИНСКАЯ (Клиент -> Сервер) ---
        registrar.playToServer(
                ShopBuyPacket.TYPE,
                ShopBuyPacket.STREAM_CODEC,
                ShopBuyPacket::handle
        );

        // --- МАГАЗИН: ПОКУПКА У ИГРОКА (Клиент -> Сервер) ---
        // Новый пакет для магазинов игроков
        registrar.playToServer(
                ShopBuyPlayerPacket.TYPE,
                ShopBuyPlayerPacket.STREAM_CODEC,
                ShopBuyPlayerPacket::handle
        );

        // --- МАГАЗИН: ОТКРЫТИЕ GUI (Сервер -> Клиент) ---
        registrar.playToClient(
                OpenShopScreenPacket.TYPE,
                OpenShopScreenPacket.STREAM_CODEC,
                OpenShopScreenPacket::handle
        );

        // --- МАГАЗИН: СИНХРОНИЗАЦИЯ (Сервер -> Клиент) ---
        // Если вы используете SyncShopPacket параллельно с OpenShopScreenPacket
        registrar.playToClient(
                SyncShopPacket.TYPE,
                SyncShopPacket.STREAM_CODEC,
                SyncShopPacket::handle
        );
    }
}
