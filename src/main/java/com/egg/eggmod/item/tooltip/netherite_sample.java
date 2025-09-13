package com.egg.eggmod.item.tooltip;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class netherite_sample extends Item {
    public netherite_sample(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.eggaddons.netherite_sample"));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
