package com.egg.eggmod.item.custom;

import com.egg.eggmod.Client.gui.CodexScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public class CodexBook extends Item {
    public CodexBook(Properties properties) {
        super(properties
                .rarity(Rarity.EPIC)
                .stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            Minecraft.getInstance().setScreen(new CodexScreen());
            ItemStack itemStack = hand == InteractionHand.MAIN_HAND ? player.getMainHandItem() : player.getOffhandItem();
            return new InteractionResultHolder<ItemStack>(InteractionResult.FAIL, itemStack);
        }
        else {
            return super.use(level, player, hand);
        }
    }
}
