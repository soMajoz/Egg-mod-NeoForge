package com.egg.eggmod.networking;

import com.egg.eggmod.Client.gui.ShopScreen;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenShopScreenPacket() implements CustomPacketPayload {

    public static final Type<OpenShopScreenPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "open_shop_screen"));

    // Пустой пакет, данных не передаем
    public static final StreamCodec<ByteBuf, OpenShopScreenPacket> STREAM_CODEC = StreamCodec.unit(new OpenShopScreenPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final OpenShopScreenPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            // Этот код выполняется на КЛИЕНТЕ
            // Открываем наш экран
            Minecraft.getInstance().setScreen(new ShopScreen());
        });
    }
}
