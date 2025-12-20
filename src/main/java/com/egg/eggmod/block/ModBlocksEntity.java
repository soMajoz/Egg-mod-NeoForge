package com.egg.eggmod.block;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.block.custom.BlessingTableBlockEntity;
import com.egg.eggmod.block.custom.enchanted_lightning_rod_entity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocksEntity {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Eggaddons.MODID);

    public static final Supplier<BlockEntityType<enchanted_lightning_rod_entity>> ENCHANTED_LIGHTNING_ROD_ENTITY = BLOCK_ENTITY_TYPES.register(
            "enchanted_lightning_rod_entity",
            () -> BlockEntityType.Builder.of(
                            enchanted_lightning_rod_entity::new,
                            ModBlocks.ENCHANTED_LIGHTNING_ROD.get()
                    )
                    .build(null)
    );

    public static final Supplier<BlockEntityType<BlessingTableBlockEntity>> BLESSING_TABLE_ENTITY =
            BLOCK_ENTITY_TYPES.register("blessing_table",
                    () -> BlockEntityType.Builder.of(BlessingTableBlockEntity::new,
                            ModBlocks.BLESSING_TABLE.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITY_TYPES.register(eventBus);
    }
}
