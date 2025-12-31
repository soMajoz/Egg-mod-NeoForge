package com.egg.eggmod.networking.blessing;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.block.custom.BlessingTableBlockEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketBlessingTableAction(BlockPos pos) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PacketBlessingTableAction> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "blessing_table_action"));

    public static final StreamCodec<ByteBuf, PacketBlessingTableAction> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, PacketBlessingTableAction::pos,
                    PacketBlessingTableAction::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketBlessingTableAction payload, IPayloadContext context) {
        System.out.println("SERVER NETWORK: Received PacketBlessingTableAction");
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            
            // Просто берем BlockEntity из открытого меню игрока
            if (player.containerMenu instanceof com.egg.eggmod.block.menu.BlessingTableMenu menu) {
                if (menu.getContainer() instanceof BlessingTableBlockEntity be) {
                    System.out.println("SERVER NETWORK: Found BlockEntity, calling craft()...");
                    be.craft(player);
                } else {
                    System.out.println("SERVER NETWORK: Container is not BlessingTableBlockEntity!");
                }
            } else {
                System.out.println("SERVER NETWORK: Player menu is not BlessingTableMenu!");
            }
        });
    }
}

