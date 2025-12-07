package com.egg.eggmod.networking.shop;

import com.egg.eggmod.Client.gui.ShopScreen;
import com.egg.eggmod.commands.shop.config.ShopTrade;
import net.minecraft.network.RegistryFriendlyByteBuf; // Важный импорт!
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.ArrayList;
import java.util.List;

public record SyncShopPacket(List<ShopTrade> trades) implements CustomPacketPayload {
    public static final Type<SyncShopPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "sync_shop"));

    // Кодек для списка товаров (ItemStack + int cost)
    // ИСПОЛЬЗУЕМ RegistryFriendlyByteBuf ВМЕСТО ByteBuf
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncShopPacket> STREAM_CODEC = StreamCodec.composite(
            new StreamCodec<RegistryFriendlyByteBuf, List<ShopTrade>>() {
                @Override
                public List<ShopTrade> decode(RegistryFriendlyByteBuf buf) {
                    int size = buf.readInt();
                    List<ShopTrade> list = new ArrayList<>(size);
                    for (int i = 0; i < size; i++) {
                        // Теперь это работает, так как buf имеет правильный тип
                        ItemStack item = ItemStack.STREAM_CODEC.decode(buf);
                        int cost = buf.readInt();
                        list.add(new ShopTrade(item, cost));
                    }
                    return list;
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, List<ShopTrade> val) {
                    buf.writeInt(val.size());
                    for (ShopTrade trade : val) {
                        ItemStack.STREAM_CODEC.encode(buf, trade.item);
                        buf.writeInt(trade.cost);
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
