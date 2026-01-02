package com.egg.eggmod.block;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.block.custom.BlessingTableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.egg.eggmod.block.custom.enchanted_lightning_rod;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Eggaddons.MODID);

    public static final DeferredBlock<Block> SPRESSED_GOLD_BLOCK = BLOCKS.register("spressed_gold_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .sound(SoundType.METAL)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
            ));

    public static final DeferredBlock<Block> SPRESSED_EMERALD_BLOCK = BLOCKS.register("spressed_emerald_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .sound(SoundType.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
            ));

    public static final DeferredBlock<Block> SPRESSED_DIAMOND_BLOCK = BLOCKS.register("spressed_diamond_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .sound(SoundType.METAL)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
            ));

    public static final DeferredBlock<Block> LOW_GRADE_DIAMOND_ORE = BLOCKS.register("low_grade_diamond_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .sound(SoundType.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
            ));

    public static final DeferredBlock<Block> LOW_GRADE_DEEPSLATE_DIAMOND_ORE = BLOCKS.register("low_grade_deepslate_diamond_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .sound(SoundType.STONE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
            ));

    public static final DeferredBlock<Block> LOW_GRADE_IRON_ORE = BLOCKS.register("low_grade_iron_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .sound(SoundType.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
            ));

    public static final DeferredBlock<Block> LOW_GRADE_DEEPSLATE_IRON_ORE = BLOCKS.register("low_grade_deepslate_iron_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .sound(SoundType.STONE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
            ));

    public static final DeferredBlock<Block> LOW_GRADE_GOLD_ORE = BLOCKS.register("low_grade_gold_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .sound(SoundType.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
            ));

    public static final DeferredBlock<Block> LOW_GRADE_DEEPSLATE_GOLD_ORE = BLOCKS.register("low_grade_deepslate_gold_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .sound(SoundType.STONE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
            ));

    public static final DeferredBlock<Block> ENCHANTED_LIGHTNING_ROD = BLOCKS.register("enchanted_lightning_rod",
            () -> new enchanted_lightning_rod(BlockBehaviour.Properties.of()));

    public static final DeferredBlock<Block> BLESSING_TABLE = BLOCKS.register("blessing_table",
            () -> new BlessingTableBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_GRAY)
                            .strength(3.0F, 6.0F)
                            .sound(SoundType.STONE)
                            .lightLevel(state -> 7)
                            .noOcclusion()
            ));


    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
