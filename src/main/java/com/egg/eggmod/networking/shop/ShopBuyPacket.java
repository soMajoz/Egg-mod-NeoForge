package com.egg.eggmod.networking.shop;

import com.egg.eggmod.commands.shop.config.ShopManager;
import com.egg.eggmod.commands.shop.config.ShopTrade;
import com.egg.eggmod.commands.shop.utils.CurrencyHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record ShopBuyPacket(int tradeId) implements CustomPacketPayload {

    public static final Type<ShopBuyPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "shop_buy"));

    public static final StreamCodec<ByteBuf, ShopBuyPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ShopBuyPacket::tradeId,
            ShopBuyPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final ShopBuyPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;

            // 1. Получаем список товаров
            List<ShopTrade> trades = ShopManager.getTrades();

            // 2. Валидация
            if (payload.tradeId < 0 || payload.tradeId >= trades.size()) return;

            // 3. Получаем данные о сделке
            ShopTrade trade = trades.get(payload.tradeId);
            ItemStack itemToBuy = trade.item.copy();
            int cost = trade.cost;

            boolean success;

            // 4. Выбор типа оплаты
            if (trade.isEventCurrency) {
                success = CurrencyHandler.tryPurchaseEventCurrency(player, cost);
            } else {
                success = CurrencyHandler.tryPurchase(player, cost);
            }

            // 5. Результат
            if (success) {
                if (!player.getInventory().add(itemToBuy)) {
                    player.drop(itemToBuy, false);
                }
                player.sendSystemMessage(Component.literal("§aПокупка успешна!"));

                // Звук (опционально)
                // player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.5f, 1.0f);
            } else {
                String currencyName = trade.isEventCurrency ? "ивентовых монет" : "средств";
                player.sendSystemMessage(Component.literal("§cНедостаточно " + currencyName + "!"));
            }
        });
    }
}
