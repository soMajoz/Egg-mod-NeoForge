package com.egg.eggmod.entities;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.item.custom.mjolnir.HammerEntity;
import com.egg.eggmod.item.custom.staffs.StaffEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Eggaddons.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<StaffEntity>> STAFF_ENTITY =
            ENTITIES.register("staff",
                    () -> EntityType.Builder.of(StaffEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .build("staff"));

    public static final DeferredHolder<EntityType<?>, EntityType<HammerEntity>> HAMMER_ENTITY =
            ENTITIES.register("hammer",
                    () -> EntityType.Builder.<HammerEntity>of((type, level) -> new HammerEntity(type, level), MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .build("hammer"));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
