package com.egg.eggmod.networking.shop;

import com.egg.eggmod.advancements.EggCriteriaTriggers;
import com.egg.eggmod.commands.shop.config.PlayerShopData;
import com.egg.eggmod.commands.shop.config.PlayerShopData.PlayerShop;
import com.egg.eggmod.commands.shop.config.PlayerShopData.ShopLot;
import com.egg.eggmod.commands.shop.config.ShopConfigData;
import com.egg.eggmod.commands.shop.config.ShopConfigData.ShopCuboid;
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

import java.util.Iterator;

public record ShopBuyPlayerPacket(String ownerName, String lotName) implements CustomPacketPayload {

    public static final Type<ShopBuyPlayerPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "shopbuy_player"));

    public static final StreamCodec<ByteBuf, ShopBuyPlayerPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, ShopBuyPlayerPacket::ownerName,
                    ByteBufCodecs.STRING_UTF8, ShopBuyPlayerPacket::lotName,
                    ShopBuyPlayerPacket::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final ShopBuyPlayerPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer buyer)) return;

            String ownerName = payload.ownerName();
            String lotName = payload.lotName();

            // ищем магазин владельца (во всех домах), в котором ЕСТЬ этот лот
            PlayerShopData data = PlayerShopData.get(buyer.serverLevel());
            PlayerShop shop = null;
            for (PlayerShop s : data.getAllShops()) {
                if (s.ownerName.equalsIgnoreCase(ownerName) && s.lots.containsKey(lotName)) {
                    shop = s;
                    break;
                }
            }

            if (shop == null) {
                buyer.sendSystemMessage(Component.literal("§cМагазин игрока не найден."));
                return;
            }
            if (!shop.lots.containsKey(lotName)) {
                buyer.sendSystemMessage(Component.literal("§cУ продавца нет такого лота."));
                return;
            }

            ShopLot lot = shop.lots.get(lotName);
            int neededCount = lot.sampleItem.getCount();
            int stockCount = lot.getStockCount();

            // пустой либо недостаточно товара
            if (stockCount <= 0 || stockCount < neededCount) {
                buyer.sendSystemMessage(Component.literal("§cЭтот лот временно пуст. Покупка невозможна."));
                return;
            }

            int price = lot.price;

            // пытаемся списать валюту
            if (!CurrencyHandler.tryPurchase(buyer, price)) {
                buyer.sendSystemMessage(Component.literal("§cНедостаточно денег для покупки."));
                return;
            }

            // комиссия дома (по cuboidId магазина)
            ShopConfigData cfg = ShopConfigData.get(buyer.serverLevel());
            ShopCuboid cuboid = cfg.getById(shop.cuboidId);
            int tax = 0;
            if (cuboid != null && cuboid.taxPercent > 0) {
                tax = (price * cuboid.taxPercent) / 100;
                cuboid.houseRevenue += tax;
                cfg.setDirty();
            }

            int sellerRevenue = price - tax;
            if (sellerRevenue < 0) sellerRevenue = 0; // на всякий случай

            shop.collectedRevenue += sellerRevenue;
            data.setDirty();

            // выдача предмета покупателю и списание со склада
            ItemStack itemToGive = lot.sampleItem.copy();
            itemToGive.setCount(0);

            int remainingToTake = neededCount;
            Iterator<ItemStack> it = lot.stock.iterator();
            while (it.hasNext() && remainingToTake > 0) {
                ItemStack stackInStock = it.next();
                int takeFromThis = Math.min(stackInStock.getCount(), remainingToTake);
                ItemStack split = stackInStock.split(takeFromThis);
                if (stackInStock.isEmpty()) it.remove();
                if (itemToGive.isEmpty()) {
                    itemToGive = split.copy();
                } else {
                    itemToGive.grow(split.getCount());
                }
                remainingToTake -= takeFromThis;
            }

            if (!buyer.getInventory().add(itemToGive)) {
                buyer.drop(itemToGive, false);
            }

            buyer.sendSystemMessage(Component.literal("§aПокупка успешна."));

            // Триггер достижения
            EggCriteriaTriggers.SHOP_PURCHASE.get().trigger(buyer);
        });
    }
}
