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

        // Music Disc 13
        if (stack.getItem() == Items.MUSIC_DISC_13) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_13.1"));
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_13.2"));
        }

        // Music Disc Cat
        if (stack.getItem() == Items.MUSIC_DISC_CAT) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_cat.1"));
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_cat.2"));
        }

        // Music Disc Blocks
        if (stack.getItem() == Items.MUSIC_DISC_BLOCKS) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_blocks.1"));
        }

        // Music Disc Chirp
        if (stack.getItem() == Items.MUSIC_DISC_CHIRP) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_chirp.1"));
        }

        // Music Disc Far
        if (stack.getItem() == Items.MUSIC_DISC_FAR) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_far.1"));
        }

        // Music Disc Mall
        if (stack.getItem() == Items.MUSIC_DISC_MALL) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_mall.1"));
        }

        // Music Disc Mellohi
        if (stack.getItem() == Items.MUSIC_DISC_MELLOHI) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_mellohi.1"));
        }

        // Music Disc Stal
        if (stack.getItem() == Items.MUSIC_DISC_STAL) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_stal.1"));
        }

        // Music Disc Strad
        if (stack.getItem() == Items.MUSIC_DISC_STRAD) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_strad.1"));
        }

        // Music Disc Ward
        if (stack.getItem() == Items.MUSIC_DISC_WARD) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_ward.1"));
        }

        // Music Disc 11
        if (stack.getItem() == Items.MUSIC_DISC_11) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_11.1"));
        }

        // Music Disc Wait
        if (stack.getItem() == Items.MUSIC_DISC_WAIT) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_wait.1"));
        }

        // Music Disc Creator (Music Box)
        if (stack.getItem() == Items.MUSIC_DISC_CREATOR_MUSIC_BOX) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_creator_music_box.1"));
        }

        // Music Disc Pigstep
        if (stack.getItem() == Items.MUSIC_DISC_PIGSTEP) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_pigstep.1"));
        }

        // Music Disc Creator
        if (stack.getItem() == Items.MUSIC_DISC_CREATOR) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_creator.1"));
        }

        // Music Disc Precipice
        if (stack.getItem() == Items.MUSIC_DISC_PRECIPICE) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_precipice.1"));
        }

        // Music Disc Otherside
        if (stack.getItem() == Items.MUSIC_DISC_OTHERSIDE) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_otherside.1"));
        }

        // Music Disc Relic
        if (stack.getItem() == Items.MUSIC_DISC_RELIC) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_relic.1"));
        }

        // Music Disc 5
        if (stack.getItem() == Items.MUSIC_DISC_5) {
            event.getToolTip().add(Component.translatable("tooltip.minecraft.music_disc_5.1"));
        }

    }
}
