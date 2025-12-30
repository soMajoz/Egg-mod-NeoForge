package com.egg.eggmod.networking.welcome;

import com.egg.eggmod.Client.ClientHooks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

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
            // Важно: Проверяем, что пакет пришел на клиент, так как пакеты могут быть зарегистрированы как двунаправленные
            // или просто для безопасности.
            if (context.flow().isClientbound()) {
                // Делегируем выполнение в класс ClientHooks.
                // JVM не будет загружать класс ClientHooks (и его импорты Minecraft),
                // пока этот метод реально не вызовется.
                // На сервере isClientbound() вернет false (для серверного обработчика это impossible, но для безопасности полезно)
                // или сам пакет просто не придет на сервер.
                // Но даже если бы пришел - мы защищены.
                ClientHooks.openWelcomeScreen();
            }
        });
    }
}
