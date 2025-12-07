package com.egg.eggmod.networking.shop;

import com.egg.eggmod.Client.gui.ShopScreen;
import com.egg.eggmod.commands.shop.config.ShopTrade;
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

public record SyncShopPacket(List<ShopTrade> trades) implements CustomPacketPayload {
    public static final Type<SyncShopPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "sync_shop"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncShopPacket> STREAM_CODEC = StreamCodec.composite(
            new StreamCodec<RegistryFriendlyByteBuf, List<ShopTrade>>() {
                @Override
                public List<ShopTrade> decode(RegistryFriendlyByteBuf buf) {
                    int size = buf.readInt();
                    List<ShopTrade> list = new ArrayList<>(size);
                    for (int i = 0; i < size; i++) {
                        ItemStack item = ItemStack.STREAM_CODEC.decode(buf);
                        int cost = buf.readInt();
                        // Читаем новые поля
                        boolean isEvent = buf.readBoolean();

                        // Читаем список описания
                        int descSize = buf.readInt();
                        List<Component> description = new ArrayList<>(descSize);
                        for (int j = 0; j < descSize; j++) {
                            description.add(ComponentSerialization.STREAM_CODEC.decode(buf));
                        }

                        // Используем полный конструктор
                        list.add(new ShopTrade(item, cost, isEvent, description));
                    }
                    return list;
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, List<ShopTrade> val) {
                    buf.writeInt(val.size());
                    for (ShopTrade trade : val) {
                        ItemStack.STREAM_CODEC.encode(buf, trade.item);
                        buf.writeInt(trade.cost);
                        // Пишем новые поля
                        buf.writeBoolean(trade.isEventCurrency);

                        // Пишем список описания
                        if (trade.description == null) {
                            buf.writeInt(0);
                        } else {
                            buf.writeInt(trade.description.size());
                            for (Component line : trade.description) {
                                ComponentSerialization.STREAM_CODEC.encode(buf, line);
                            }
                        }
                    }
                }
            },
            SyncShopPacket::trades,
            SyncShopPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(final SyncShopPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            ShopScreen.setClientTrades(payload.trades);
        });
    }
}
