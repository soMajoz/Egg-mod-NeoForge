package com.egg.eggmod.Client;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.Client.renderer.BlessingTableRenderer;
import com.egg.eggmod.block.ModBlocksEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = Eggaddons.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class ClientModBlockEntities {

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlocksEntity.BLESSING_TABLE_ENTITY.get(), BlessingTableRenderer::new);
    }
}

