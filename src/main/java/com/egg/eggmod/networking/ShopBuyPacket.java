package com.egg.eggmod.networking;

import com.egg.eggmod.commands.shop.utils.CurrencyHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// 1. В 1.21 пакеты делаются через record и имплементируют CustomPacketPayload
public record ShopBuyPacket(int tradeId) implements CustomPacketPayload {

    // 2. Уникальный ID пакета (замените "eggaddons" на ваш MODID, если он другой)
    public static final Type<ShopBuyPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "shop_buy"));

    // 3. Стрим-кодек заменяет старые конструкторы и методы toBytes/fromBytes.
    // Он автоматически понимает, как записать и прочитать int.
    public static final StreamCodec<ByteBuf, ShopBuyPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, // Тип данных (int)
            ShopBuyPacket::tradeId, // Геттер
            ShopBuyPacket::new      // Конструктор
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // 4. Метод обработки (логика на сервере)
    public static void handle(final ShopBuyPacket payload, final IPayloadContext context) {
        // enqueueWork теперь вызывается у context
        context.enqueueWork(() -> {
            // В 1.21 игрок получается так:
            if (!(context.player() instanceof ServerPlayer player)) return;

            // ВАША ЛОГИКА ПОКУПКИ
            // (Убедитесь, что CurrencyHandler создан и импортирован)

            // Пример логики (как было у вас):
            if (payload.tradeId < 0 || payload.tradeId > 100) return;

            ItemStack itemToBuy = new ItemStack(Items.DIAMOND, payload.tradeId + 1);
            int cost = (payload.tradeId + 1) * 5;

            if (CurrencyHandler.tryPurchase(player, cost)) {
                if (!player.getInventory().add(itemToBuy)) {
                    player.drop(itemToBuy, false);
                }
                player.sendSystemMessage(Component.literal("§aПокупка успешна!"));
            } else {
                player.sendSystemMessage(Component.literal("§cНедостаточно средств!"));
            }
        });
    }
}
