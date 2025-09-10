package com.egg.eggmod.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Properties;

import static com.egg.eggmod.block.ModBlocksEntity.ENCHANTED_LIGHTNING_ROD_ENTITY;

public class enchanted_lightning_rod_entity extends BlockEntity {
    public enchanted_lightning_rod_entity(BlockPos pos, BlockState state) {
        super(ENCHANTED_LIGHTNING_ROD_ENTITY.get(), pos, state);
    }

    private int tickCounter = 0;

    public static void tick(Level level, BlockPos pos, BlockState state, enchanted_lightning_rod_entity blockentity) {
        if (!level.isClientSide()) {
            blockentity.tickCounter++;

            ServerLevel server = (ServerLevel) level;

            if (blockentity.tickCounter % 10 == 0) {
                int x = pos.getX();
                int y = pos.getY();
                int z = pos.getZ();

                server.sendParticles(ParticleTypes.FIREWORK, x + 0.5, y + 1, z + 0.5, 30, 0.5, 0.5, 0.5, 0.1);
                server.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.MASTER, 1, 1);
            }

            if (blockentity.tickCounter >= 200) {
                LightningBolt lightning = new LightningBolt(EntityType.LIGHTNING_BOLT, server);

                lightning.setPos(pos.getCenter());

                server.addFreshEntity(lightning);

                server.removeBlock(pos, false);
            }
        }
    }
}
