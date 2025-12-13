package com.egg.eggmod.networking.shop;

import com.egg.eggmod.commands.shop.ShopCommands;
import com.egg.eggmod.commands.shop.config.PlayerShopData;
import com.egg.eggmod.commands.shop.config.ShopTrade;
import com.egg.eggmod.networking.shop.OpenShopScreenPacket;
import com.egg.eggmod.commands.shop.utils.CurrencyHandler;
import com.egg.eggmod.event.rpg_system.TradingSkillHandler; // ИМПОРТ НАШЕГО ХЕНДЛЕРА
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Iterator;
import java.util.List;

public record ShopBuyPlayerPacket(String ownerName, String lotName) implements CustomPacketPayload {
    public static final Type<ShopBuyPlayerPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "shop_buy_player"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShopBuyPlayerPacket> STREAM_CODEC = StreamCodec.of(
            (buf, val) -> {
                buf.writeUtf(val.ownerName);
                buf.writeUtf(val.lotName);
            },
            buf -> new ShopBuyPlayerPacket(buf.readUtf(), buf.readUtf())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(final ShopBuyPlayerPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer buyer)) return;

            PlayerShopData data = PlayerShopData.get(buyer.serverLevel());
            PlayerShopData.PlayerShop shop = data.getShopByName(payload.ownerName);

            if (shop == null || !shop.lots.containsKey(payload.lotName)) {
                buyer.sendSystemMessage(Component.literal("§cЭтот лот больше не существует."));
                return;
            }

            PlayerShopData.ShopLot lot = shop.lots.get(payload.lotName);
            int neededCount = lot.sampleItem.getCount(); // Сколько предметов в одном лоте

            // 1. Проверяем, хватает ли общего количества на складе
            if (lot.getStockCount() < neededCount) {
                buyer.sendSystemMessage(Component.literal("§cТовара недостаточно на складе продавца!"));
                return;
            }

            // 2. Списываем деньги
            if (CurrencyHandler.tryPurchase(buyer, lot.price)) {

                // 3. Собираем предметы из стока
                ItemStack itemToGive = lot.sampleItem.copy();
                itemToGive.setCount(0); // Начинаем с нуля, будем наполнять

                int remainingToTake = neededCount;
                Iterator<ItemStack> iterator = lot.stock.iterator();

                while (iterator.hasNext() && remainingToTake > 0) {
                    ItemStack stackInStock = iterator.next();

                    int takeFromThisStack = Math.min(stackInStock.getCount(), remainingToTake);
                    ItemStack split = stackInStock.split(takeFromThisStack);

                    // Добавляем к выдаче (мержим, если стекуются)
                    if (itemToGive.isEmpty()) {
                        itemToGive = split; // Первый кусок
                    } else {
                        itemToGive.grow(split.getCount()); // Последующие куски
                    }

                    remainingToTake -= takeFromThisStack;

                    // Если стек в стоке опустел — удаляем его
                    if (stackInStock.isEmpty()) {
                        iterator.remove();
                    }
                }

                // Копия для чата
                ItemStack chatItem = itemToGive.copy();

                if (!buyer.getInventory().add(itemToGive)) {
                    buyer.drop(itemToGive, false);
                }

                // 4. Начисляем выручку
                shop.collectedRevenue += lot.price;
                data.setDirty();

                buyer.sendSystemMessage(Component.literal("§aВы купили " + chatItem.getCount() + "x " + chatItem.getHoverName().getString()));

                // --- INTEGRATION START: TRADING SKILL & NOTIFICATION ---
                // Ищем продавца по UUID, чтобы выдать опыт, если он онлайн
                ServerPlayer seller = buyer.serverLevel().getServer().getPlayerList().getPlayer(shop.ownerId);

                if (seller != null) {
                    // Уведомление продавцу
                    seller.sendSystemMessage(Component.literal("§aИгрок " + buyer.getName().getString() + " купил у вас " + payload.lotName + " за " + lot.price + " монет!"));

                    // Выдача опыта (Используем наш TradingSkillHandler)
                    // Метод onTransaction проверит защиту от накрутки (seller != buyer) и выдаст опыт
                    TradingSkillHandler.onTransaction(seller, buyer, lot.price);
                }
                // --- INTEGRATION END ---

                // 5. ОБНОВЛЕНИЕ ИНТЕРФЕЙСА
                // Генерируем и отправляем обновленный список товаров
                List<ShopTrade> updatedTrades = ShopCommands.getPlayerShopTrades(shop);
                PacketDistributor.sendToPlayer(buyer, new OpenShopScreenPacket(updatedTrades, payload.ownerName));

            } else {
                buyer.sendSystemMessage(Component.literal("§cНедостаточно средств!"));
            }
        });
    }
}
