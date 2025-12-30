package com.egg.eggmod.Client;

import com.egg.eggmod.Eggaddons;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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

        // Пример импортов, которые могут понадобиться
// import net.minecraft.network.chat.Component;
// import net.minecraft.core.registries.BuiltInRegistries;
// import net.minecraft.resources.ResourceLocation;

// Вспомогательный метод для получения предмета по ID (для сокращения кода)
// Item getModItem(String id) { return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", id)); }

// --- Начало генерации тултипов ---

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_test"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_test.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_tall"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_tall.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_omen"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_omen.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_silence"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_silence.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_rain"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_rain.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_activate"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_activate.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_shroom"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_shroom.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_soul"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_soul.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_droopylovesjean"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_droopylovesjean.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_jungle"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_jungle.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_chorus"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_chorus.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_squiggles"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_squiggles.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_shallow"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_shallow.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_aggressionegression"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_aggressionegression.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_nostalg"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_nostalg.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_mesa_depth"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_mesa_depth.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_clouds"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_clouds.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_anti"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_anti.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_chop"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_chop.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_range"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_range.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_hue"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_hue.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_antiremake"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_antiremake.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_potion_of_swiftness"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_potion_of_swiftness.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_aether"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_aether.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_jungler"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_jungler.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_42"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_42.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_planettech"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_planettech.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_desert"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_desert.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_ancientruins"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_ancientruins.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_castle"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_castle.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_alternatedimension"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_alternatedimension.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_sky"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_sky.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_sand"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_sand.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_reloaded"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_reloaded.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_scopophobia"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_scopophobia.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_blazetrap"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_blazetrap.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_witherdance"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_witherdance.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_stridehop"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_stridehop.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_avian"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_avian.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_before"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_before.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_chill"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_chill.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_disc"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_disc.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_dive"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_dive.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_dreams"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_dreams.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_raid"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_raid.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_sound"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_sound.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_victory"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_victory.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_justyhebeginning"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_justyhebeginning.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_ravage"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_ravage.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_seeds"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_seeds.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_tide"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_tide.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_vengeful"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_vengeful.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_warden"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_warden.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_mangrove_swamp"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_mangrove_swamp.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_passion"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_passion.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_void"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_void.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_warped_forest"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_warped_forest.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_flight_of_the_voids_ship"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_flight_of_the_voids_ship.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_dear_diary"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_dear_diary.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_drowned_anthem"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_drowned_anthem.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_left_shift"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_left_shift.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_mush_roam"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_mush_roam.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_rainbows"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_rainbows.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_spiral"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_spiral.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_submerge"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_submerge.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_scorched"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_scorched.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_lgm"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_lgm.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_retri"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_retri.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_thelostsoul"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_thelostsoul.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_flyingship"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_flyingship.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_thedarkside"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_thedarkside.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_thebrightside"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_thebrightside.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_amethyzied"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_amethyzied.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_intothejungle"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_intothejungle.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_forest"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_forest.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_waves"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_waves.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_technobladeneverdiesatleastinourhearts"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_technobladeneverdiesatleastinourhearts.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_tearsofjoy"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_tearsofjoy.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_enderwalk"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_enderwalk.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_thesyndicate"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_thesyndicate.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_weepingsouls"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_weepingsouls.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_strikethemdown"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_strikethemdown.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_thespeedrunner"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_thespeedrunner.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_theunfinishedsymphony"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_theunfinishedsymphony.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_wardensprize"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_wardensprize.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_krushearz"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_krushearz.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_anchores"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_anchores.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_azometrall"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_azometrall.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_becomeadestructor"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_becomeadestructor.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_corrupte"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_corrupte.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_dropclouds"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_dropclouds.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_extrauosert"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_extrauosert.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_extrauoser"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_extrauoser.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_galacticloose"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_galacticloose.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_glitshymonum"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_glitshymonum.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_quithere"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_quithere.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_sleepz"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_sleepz.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_turfufact"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_turfufact.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_ucrism"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_ucrism.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_xziniron"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_xziniron.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_yarona"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_yarona.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_zayz"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_zayz.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_usbefore"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_usbefore.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_wuird"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_wuird.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_ancienttheme"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_ancienttheme.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_krushearzt"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_krushearzt.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("morediscs", "music_disc_stowchip"))) {
            event.getToolTip().add(Component.translatable("tooltip.morediscs.music_disc_stowchip.1"));
        }
        
        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "black_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.black_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "cold_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.cold_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "old_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.old_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "nether_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.nether_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "rogue_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.rogue_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "magical_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.magical_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "lost_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.lost_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "corrupted_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.corrupted_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "wither_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.wither_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "guardian_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.guardian_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "witch_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.witch_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "cursed_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.cursed_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "exotic_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.exotic_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "evil_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.evil_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "undead_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.undead_eye.1"));
        }

        if (stack.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("endrem", "cryptic_eye"))) {
            event.getToolTip().add(Component.translatable("tooltip.endrem.cryptic_eye.1"));
        }

    }
}
