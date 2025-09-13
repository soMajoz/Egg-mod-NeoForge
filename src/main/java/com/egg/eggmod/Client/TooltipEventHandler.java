package com.egg.eggmod.Client;

import com.egg.eggmod.Eggaddons;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = Eggaddons.MODID, value = Dist.CLIENT)
public class TooltipEventHandler {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        if (stack.getItem() == Items.DIAMOND) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.diamond.1"));
            event.getToolTip().add(Component.translatable("tooltip.minecraft.diamond.2"));
        }

        if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.totem_of_undying.1"));
            event.getToolTip().add(Component.translatable("tooltip.minecraft.totem_of_undying.2"));
        }
    }
}
