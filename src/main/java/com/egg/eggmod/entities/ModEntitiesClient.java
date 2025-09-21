package com.egg.eggmod.entities;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.item.custom.timestafftotem.TimeStaffEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import static com.egg.eggmod.entities.ModEntities.TIMESTAFF_ENTITY;

@EventBusSubscriber(modid = Eggaddons.MODID, value = Dist.CLIENT)
public class ModEntitiesClient {
    @SubscribeEvent // on the mod event bus only on the physical client
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TIMESTAFF_ENTITY.get(), TimeStaffEntityRenderer::new);
    }
}
