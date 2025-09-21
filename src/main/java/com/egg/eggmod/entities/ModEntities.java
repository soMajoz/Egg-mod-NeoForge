package com.egg.eggmod.entities;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.item.custom.timestafftotem.TimeStaffEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Eggaddons.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<TimeStaffEntity>> TIMESTAFF_ENTITY =
            ENTITIES.register("timestaff",
                    () -> EntityType.Builder.of(TimeStaffEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .build("timestaff"));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
