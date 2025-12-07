package com.egg.eggmod.networking.shop;

import com.egg.eggmod.Client.gui.ShopScreen;
import com.egg.eggmod.commands.shop.config.ShopTrade;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record OpenShopScreenPacket(List<ShopTrade> trades, String shopOwner) implements CustomPacketPayload {

    public static final Type<OpenShopScreenPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "open_shop_screen"));

    // Конструктор для совместимости
    public OpenShopScreenPacket(List<ShopTrade> trades) {
        this(trades, "");
    }

    // Ручной StreamCodec для всего пакета
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenShopScreenPacket> STREAM_CODEC = StreamCodec.of(
            // ENCODER (Запись)
            (buf, packet) -> {
                // 1. Пишем размер списка
                buf.writeInt(packet.trades.size());

                // 2. Пишем каждый элемент
                for (ShopTrade trade : packet.trades) {
                    ItemStack.STREAM_CODEC.encode(buf, trade.item);
                    buf.writeInt(trade.cost);
                    buf.writeBoolean(trade.isEventCurrency);

                    // Описание
                    if (trade.description == null) {
                        buf.writeInt(0);
                    } else {
                        buf.writeInt(trade.description.size());
                        for (Component line : trade.description) {
                            ComponentSerialization.STREAM_CODEC.encode(buf, line);
                        }
                    }

                    // ID Лота (для магазинов игроков)
                    if (trade.lotId != null) {
                        buf.writeBoolean(true);
                        buf.writeUtf(trade.lotId);
                    } else {
                        buf.writeBoolean(false);
                    }
                }

                // 3. Пишем владельца магазина
                buf.writeUtf(packet.shopOwner);
            },

            // DECODER (Чтение)
            (buf) -> {
                // 1. Читаем список
                int size = buf.readInt();
                List<ShopTrade> list = new ArrayList<>(size);
                for (int i = 0; i < size; i++) {
                    ItemStack item = ItemStack.STREAM_CODEC.decode(buf);
                    int cost = buf.readInt();
                    boolean isEvent = buf.readBoolean();

                    // Описание
                    int descSize = buf.readInt();
                    List<Component> description = new ArrayList<>(descSize);
                    for (int j = 0; j < descSize; j++) {
                        description.add(ComponentSerialization.STREAM_CODEC.decode(buf));
                    }

                    // ID Лота
                    String lotId = null;
                    if (buf.readBoolean()) {
                        lotId = buf.readUtf();
                    }

                    list.add(new ShopTrade(item, cost, isEvent, description, lotId));
                }

                // 2. Читаем владельца
                String owner = buf.readUtf();

                return new OpenShopScreenPacket(list, owner);
            }
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final OpenShopScreenPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            ShopScreen.open(payload.trades, payload.shopOwner);
        });
    }
}
