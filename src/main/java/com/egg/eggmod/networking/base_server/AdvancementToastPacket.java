package com.egg.eggmod.networking.base_server;

import com.egg.eggmod.Eggaddons;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AdvancementToastPacket(Component title, ItemStack icon, AdvancementType advType, String earnerName) implements CustomPacketPayload {

    public static final Type<AdvancementToastPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "advancement_toast"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AdvancementToastPacket> STREAM_CODEC = StreamCodec.composite(
            // 1. Title (Component) - Требует RegistryFriendlyByteBuf
            ComponentSerialization.STREAM_CODEC,
            AdvancementToastPacket::title,

            // 2. Icon (ItemStack) - Требует RegistryFriendlyByteBuf
            ItemStack.STREAM_CODEC,
            AdvancementToastPacket::icon,

            // 3. Type (Enum) - ByteBuf -> RegistryFriendlyByteBuf (Cast)
            ByteBufCodecs.INT.map(
                    ordinal -> AdvancementType.values()[ordinal],
                    AdvancementType::ordinal
            ).cast(),
            AdvancementToastPacket::advType,

            // 4. EarnerName (String) - ByteBuf -> RegistryFriendlyByteBuf (Cast)
            ByteBufCodecs.STRING_UTF8.cast(),
            AdvancementToastPacket::earnerName,

            // Конструктор
            AdvancementToastPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AdvancementToastPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientHandler.showToast(payload);
        });
    }

    @OnlyIn(Dist.CLIENT)
    private static class ClientHandler {
        public static void showToast(AdvancementToastPacket p) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getToasts() == null) return;

            Component line1 = Component.literal(p.earnerName + " получил:");

            net.minecraft.ChatFormatting color = (p.advType == AdvancementType.CHALLENGE)
                    ? net.minecraft.ChatFormatting.DARK_PURPLE
                    : net.minecraft.ChatFormatting.GREEN;

            Component line2 = p.title.copy().withStyle(color);

            SystemToast.add(
                    mc.getToasts(),
                    SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                    line1,
                    line2
            );
        }
    }
}
