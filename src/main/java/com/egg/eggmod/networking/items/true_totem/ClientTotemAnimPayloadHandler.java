package com.egg.eggmod.networking.items.true_totem;

import com.egg.eggmod.networking.TotemData;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.client.Minecraft;

public class ClientTotemAnimPayloadHandler {
    final private static Minecraft minecraft = Minecraft.getInstance();

    private static Entity getEntByIdOnClient(int entid) {
        ClientLevel clientLevel = minecraft.level;
        if (clientLevel != null) {
            return clientLevel.getEntity(entid);
        }

        return null;
    }

    public static void handleDataOnMain(final TotemData data, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Item totem = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(data.namespace(), data.path()));
            Entity ent = getEntByIdOnClient(data.entid());
            if (ent == null) return;

            minecraft.particleEngine.createTrackingEmitter(ent, ParticleTypes.TOTEM_OF_UNDYING, 30);
            minecraft.level.playLocalSound(ent.getX(), ent.getY(), ent.getZ(), SoundEvents.TOTEM_USE, ent.getSoundSource(), 1.0F, 1.0F, false);
            if (ent == minecraft.player) {
                minecraft.gameRenderer.displayItemActivation(new ItemStack(totem));
            }
        });
    }
}
