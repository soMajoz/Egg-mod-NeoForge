package com.egg.eggmod.networking;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.networking.base_server.AdvancementToastPacket;
import com.egg.eggmod.networking.blessing.PacketBlessingTableAction;
import com.egg.eggmod.networking.blessing.PacketSyncBlessingTablePos;
import com.egg.eggmod.networking.items.true_totem.ClientTotemAnimPayloadHandler;
import com.egg.eggmod.networking.rpg_system.*;
import com.egg.eggmod.networking.shop.OpenShopScreenPacket;
import com.egg.eggmod.networking.shop.ShopBuyPacket;
import com.egg.eggmod.networking.shop.ShopBuyPlayerPacket; // Не забудьте импорт!
import com.egg.eggmod.networking.shop.SyncShopPacket;
import com.egg.eggmod.networking.update.UpdateNotificationPacket;
import com.egg.eggmod.networking.welcome.OpenWelcomeScreenPacket;
import com.egg.eggmod.utils.DebugUtils;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class CustomPayloadRegister {

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        DebugUtils.serverDebugInfo("Registering network payload handlers");
        final PayloadRegistrar registrar = event.registrar("1").optional(); // Версия протокола

        // --- ТОТЕМ ---
        DebugUtils.serverDebug("Registering TotemData packet");
        registrar.playToClient(
                TotemData.TYPE,
                TotemData.STREAM_CODEC,
                ClientTotemAnimPayloadHandler::handleDataOnMain // Прямая ссылка на метод
        );


        // --- МАГАЗИН: ПОКУПКА АДМИНСКАЯ (Клиент -> Сервер) ---
        DebugUtils.serverDebug("Registering ShopBuyPacket");
        registrar.playToServer(
                ShopBuyPacket.TYPE,
                ShopBuyPacket.STREAM_CODEC,
                ShopBuyPacket::handle
        );

        // --- МАГАЗИН: ПОКУПКА У ИГРОКА (Клиент -> Сервер) ---
        // Новый пакет для магазинов игроков
        DebugUtils.serverDebug("Registering ShopBuyPlayerPacket");
        registrar.playToServer(
                ShopBuyPlayerPacket.TYPE,
                ShopBuyPlayerPacket.STREAM_CODEC,
                ShopBuyPlayerPacket::handle
        );

        // --- МАГАЗИН: ОТКРЫТИЕ GUI (Сервер -> Клиент) ---
        DebugUtils.serverDebug("Registering OpenShopScreenPacket");
        registrar.playToClient(
                OpenShopScreenPacket.TYPE,
                OpenShopScreenPacket.STREAM_CODEC,
                OpenShopScreenPacket::handle
        );

        // --- МАГАЗИН: СИНХРОНИЗАЦИЯ (Сервер -> Клиент) ---
        // Если вы используете SyncShopPacket параллельно с OpenShopScreenPacket
        DebugUtils.serverDebug("Registering SyncShopPacket");
        registrar.playToClient(
                SyncShopPacket.TYPE,
                SyncShopPacket.STREAM_CODEC,
                SyncShopPacket::handle
        );

        // 1. Визуал получения опыта
        DebugUtils.serverDebug("Registering XpGainPayload");
        registrar.playToClient(
                XpGainPayload.TYPE,
                XpGainPayload.STREAM_CODEC,
                ClientPayloadHandler::handleXpGain
        );

        // 2. Синхронизация (Уровень, Скиллы, Бестиарий)
        DebugUtils.serverDebug("Registering SyncDataPayload");
        registrar.playToClient(
                SyncDataPayload.TYPE,
                SyncDataPayload.STREAM_CODEC,
                ClientPayloadHandler::handleSyncData
        );

        // 3. Повышение уровня (Тосты) - ТЫ ЕГО ЗАБЫЛ В ПРОШЛЫЙ РАЗ
        DebugUtils.serverDebug("Registering LevelUpPayload");
        registrar.playToClient(
                LevelUpPayload.TYPE,
                LevelUpPayload.STREAM_CODEC,
                ClientPayloadHandler::handleLevelUp
        );

        DebugUtils.serverDebug("Registering AdvancementToastPacket");
        registrar.playToClient(
                AdvancementToastPacket.TYPE,
                AdvancementToastPacket.STREAM_CODEC,
                AdvancementToastPacket::handle
        );

        DebugUtils.serverDebug("Registering SyncEggLevelPacket");
        registrar.playToClient(
                SyncEggLevelPacket.TYPE,
                SyncEggLevelPacket.STREAM_CODEC,
                SyncEggLevelPacket::handle
        );

        // --- ПРИВЕТСТВЕННЫЙ ЭКРАН (Сервер -> Клиент) ---
        DebugUtils.serverDebug("Registering OpenWelcomeScreenPacket");
        registrar.playToClient(
                OpenWelcomeScreenPacket.TYPE,
                OpenWelcomeScreenPacket.STREAM_CODEC,
                OpenWelcomeScreenPacket::handle
        );

        // --- УВЕДОМЛЕНИЕ ОБ ОБНОВЛЕНИИ (Сервер -> Клиент) ---
        DebugUtils.serverDebug("Registering UpdateNotificationPacket");
        registrar.playToClient(
                UpdateNotificationPacket.TYPE,
                UpdateNotificationPacket.STREAM_CODEC,
                UpdateNotificationPacket::handle
        );

        // --- BLESSING TABLE ACTION (Client -> Server) ---
        DebugUtils.serverDebug("Registering PacketBlessingTableAction");
        registrar.playToServer(
                PacketBlessingTableAction.TYPE,
                PacketBlessingTableAction.STREAM_CODEC,
                PacketBlessingTableAction::handle
        );

        // --- BLESSING TABLE SYNC POS (Server -> Client) ---
        DebugUtils.serverDebug("Registering PacketSyncBlessingTablePos");
        registrar.playToClient(
                PacketSyncBlessingTablePos.TYPE,
                PacketSyncBlessingTablePos.STREAM_CODEC,
                PacketSyncBlessingTablePos::handle
        );

        DebugUtils.serverDebugInfo("All network payload handlers registered successfully");
    }
}
