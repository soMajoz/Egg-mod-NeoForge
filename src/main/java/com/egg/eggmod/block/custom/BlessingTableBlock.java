package com.egg.eggmod.block.custom;

import com.egg.eggmod.advancements.EggCriteriaTriggers;
import com.egg.eggmod.block.ModBlocksEntity;
import com.egg.eggmod.block.menu.BlessingTableMenu;
import com.egg.eggmod.networking.blessing.PacketSyncBlessingTablePos;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class BlessingTableBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 12, 16);

    public BlessingTableBlock(Properties properties) {
        super(properties.sound(SoundType.STONE));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlocksEntity.BLESSING_TABLE_ENTITY.get().create(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type == ModBlocksEntity.BLESSING_TABLE_ENTITY.get()
                ? (lvl, pos, st, entity) -> BlessingTableBlockEntity.tick(lvl, pos, st, (BlessingTableBlockEntity) entity)
                : null;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                            Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof BlessingTableBlockEntity)) {
            return InteractionResult.CONSUME;
        }

        player.openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return Component.translatable("block.eggaddons.blessing_table");
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
                // ВАЖНО: сигнатура совпадает с BlessingTableMenu(int, Inventory, BlockPos, Level, Player)
                AbstractContainerMenu menu = new BlessingTableMenu(id, inv, pos, level, p);
                
                // Отправляем BlockPos клиенту для синхронизации
                if (p instanceof ServerPlayer serverPlayer) {
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(serverPlayer, new PacketSyncBlessingTablePos(pos));
                }
                
                return menu;
            }
        });

        // Триггер достижения
        if (player instanceof ServerPlayer serverPlayer) {
            EggCriteriaTriggers.USE_BLESSING_TABLE.get().trigger(serverPlayer);
        }

        return InteractionResult.CONSUME;
    }



}
