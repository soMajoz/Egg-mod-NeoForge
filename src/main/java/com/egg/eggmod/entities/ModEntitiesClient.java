package com.egg.eggmod.entities;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.item.custom.mjolnir.HammerEntityRenderer;
import com.egg.eggmod.item.custom.staffs.StaffEntityRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import static com.egg.eggmod.entities.ModEntities.HAMMER_ENTITY;
import static com.egg.eggmod.entities.ModEntities.STAFF_ENTITY;

@EventBusSubscriber(modid = Eggaddons.MODID, value = Dist.CLIENT)
public class ModEntitiesClient {
    @SubscribeEvent // on the mod event bus only on the physical client
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(STAFF_ENTITY.get(), StaffEntityRenderer::new);
        event.registerEntityRenderer(HAMMER_ENTITY.get(), HammerEntityRenderer::new);
    }
}
