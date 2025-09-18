package com.egg.eggmod.item.custom;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.item.ModItems;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.common.EventBusSubscriber;

import javax.annotation.ParametersAreNonnullByDefault;

public class TimeStaffItem extends ModItems.GlowingItem {
    public TimeStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    @MethodsReturnNonnullByDefault
    @ParametersAreNonnullByDefault
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            return super.use(level, player, hand);
        }

        ItemStack itemStack = hand == InteractionHand.MAIN_HAND ? player.getMainHandItem() : player.getOffhandItem();
        itemStack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);

        if (level.isDay()) {
            for (ServerLevel serverlevel : level.getServer().getAllLevels()) {
                serverlevel.setDayTime((long)13000);
            }
        } else {
            for (ServerLevel serverlevel : level.getServer().getAllLevels()) {
                serverlevel.setDayTime((long)1000);
            }
        }

        return new InteractionResultHolder<ItemStack>(InteractionResult.FAIL, itemStack);
    }
}
