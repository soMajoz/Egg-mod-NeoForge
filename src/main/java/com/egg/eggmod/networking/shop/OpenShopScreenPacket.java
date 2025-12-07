package com.egg.eggmod.networking.shop;

import com.egg.eggmod.Client.gui.ShopScreen;
import com.egg.eggmod.commands.shop.config.ShopTrade;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record OpenShopScreenPacket(List<ShopTrade> trades) implements CustomPacketPayload {

    public static final Type<OpenShopScreenPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "open_shop_screen"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenShopScreenPacket> STREAM_CODEC = StreamCodec.composite(
            new StreamCodec<RegistryFriendlyByteBuf, List<ShopTrade>>() {
                @Override
                public List<ShopTrade> decode(RegistryFriendlyByteBuf buf) {
                    int size = buf.readInt();
                    List<ShopTrade> list = new ArrayList<>(size);
                    for (int i = 0; i < size; i++) {
                        // 1. Предмет
                        ItemStack item = ItemStack.STREAM_CODEC.decode(buf);
                        // 2. Цена
                        int cost = buf.readInt();
                        // 3. Флаг ивентовой валюты (читаем boolean)
                        boolean isEvent = buf.readBoolean();

                        list.add(new ShopTrade(item, cost, isEvent));
                    }
                    return list;
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, List<ShopTrade> val) {
                    buf.writeInt(val.size());
                    for (ShopTrade trade : val) {
                        // 1. Предмет
                        ItemStack.STREAM_CODEC.encode(buf, trade.item);
                        // 2. Цена
                        buf.writeInt(trade.cost);
                        // 3. Флаг ивентовой валюты (пишем boolean)
                        buf.writeBoolean(trade.isEventCurrency);
                    }
                }
            },
            OpenShopScreenPacket::trades,
            OpenShopScreenPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final OpenShopScreenPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            ShopScreen.setClientTrades(payload.trades);
            Minecraft.getInstance().setScreen(new ShopScreen());
        });
    }
}
