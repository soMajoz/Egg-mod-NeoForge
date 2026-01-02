package com.egg.eggmod.networking.blessing;

import com.egg.eggmod.Eggaddons;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketSyncBlessingTablePos(BlockPos pos) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PacketSyncBlessingTablePos> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "blessing_table_sync_pos"));

    public static final StreamCodec<ByteBuf, PacketSyncBlessingTablePos> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, PacketSyncBlessingTablePos::pos,
                    PacketSyncBlessingTablePos::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketSyncBlessingTablePos payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            // Сохраняем BlockPos в меню, если оно открыто
            if (context.player().containerMenu instanceof com.egg.eggmod.block.menu.BlessingTableMenu menu) {
                menu.setBlockPos(payload.pos());
            }
        });
    }
}



