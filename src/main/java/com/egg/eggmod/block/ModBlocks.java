package com.egg.eggmod.block;

import com.egg.eggmod.Eggaddons;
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

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Eggaddons.MODID);

    public static class EnchantedLightningRodBlock extends Block {
        private static final VoxelShape SHAPE = Block.box(6, 0, 6, 10, 16, 10); // 6..10 x 0..16 x 6..10

        public EnchantedLightningRodBlock() {
            super(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)          // mapColor('color_gray')
                    .strength(2.0F, 6.0F)                   // hardness/resistance
                    .sound(SoundType.COPPER)                // soundType('copper')
                    .noOcclusion()                          // transparent(true) / notSolid()
                    .requiresCorrectToolForDrops()          // requiresTool(true)
                    // поведенческие предикаты:
                    .isSuffocating((s, l, p) -> false)      // suffocating(false)
                    .isViewBlocking((s, l, p) -> false)     // viewBlocking(false)
                    .isRedstoneConductor((s, l, p) -> false)// redstoneConductor(false)
            );
        }

        // Очертание (выделение/лучевой тест)
        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return SHAPE;
        }

        // Коллизия (столкновения). Если нужна коллизия как у формы — оставьте SHAPE.
        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return SHAPE; // .noCollision() в KubeJS был выключен — здесь коллизия включена
        }
    }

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

    public static final DeferredBlock<Block> ENCHANTED_LIGHTNING_ROD = BLOCKS.register("enchanted_lightning_rod",
            EnchantedLightningRodBlock::new);

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
