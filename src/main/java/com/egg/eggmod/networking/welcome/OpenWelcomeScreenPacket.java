package com.egg.eggmod.networking.welcome;

import com.egg.eggmod.Client.gui.WelcomeScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Пакет для открытия экрана приветствия на клиенте.
 */
public record OpenWelcomeScreenPacket() implements CustomPacketPayload {

    public static final Type<OpenWelcomeScreenPacket> TYPE = 
            new Type<>(ResourceLocation.fromNamespaceAndPath("eggaddons", "open_welcome_screen"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenWelcomeScreenPacket> STREAM_CODEC = 
            StreamCodec.unit(new OpenWelcomeScreenPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final OpenWelcomeScreenPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft.getInstance().setScreen(new WelcomeScreen());
        });
    }
}

