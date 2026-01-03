package com.egg.eggmod.item;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.block.ModBlocks;
import com.egg.eggmod.item.custom.CodexBook;
import com.egg.eggmod.item.custom.mjolnir.Broken_mace;
import com.egg.eggmod.item.custom.mjolnir.Custom_mace;
import com.egg.eggmod.item.custom.TrueTotem;
import com.egg.eggmod.item.custom.staffs.TimeStaffItem;
import com.egg.eggmod.item.custom.staffs.WeatherStaffItem;
import com.egg.eggmod.item.tooltip.netherite_sample;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Eggaddons.MODID);

    public static class GlowingItem extends Item {

        public GlowingItem(Properties pProperties) {
            super(pProperties);
        }

        @Override
        public boolean isFoil(ItemStack pStack) {
            // Просто возвращаем true, чтобы эффект был всегда
            return true;
        }
    }

    public static final DeferredItem<Item> SPECIAL_PAPER = ITEMS.register("special_paper",
            () -> new Item(new Item.Properties()
                    .rarity(Rarity.RARE)
                    .stacksTo(64)));

    public static final DeferredItem<Item> NETHERITE_DUST = ITEMS.register("netherite_dust",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> RAW_NETHERITE = ITEMS.register("raw_netherite",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> METHERITEMIXTURE = ITEMS.register("netheritemixture",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> IRON_COIN = ITEMS.register("iron_coin",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> GOLD_COIN = ITEMS.register("gold_coin",
            () -> new Item(new Item.Properties()
                    .rarity(Rarity.RARE)));

    public static final DeferredItem<Item> EVENT_COIN = ITEMS.register("event_coin",
            () -> new Item(new Item.Properties()
                    .rarity(Rarity.EPIC)));

    public static final DeferredItem<Item> TRUE_TOTEM = ITEMS.register("true_totem",
            () -> new TrueTotem(new Item.Properties()
                    .rarity(Rarity.EPIC)
                    .stacksTo(1)));

    public static final DeferredItem<Item> CUSTOM_SAMPLE = ITEMS.register("custom_sample",
            () -> new GlowingItem(new Item.Properties()
                    .rarity(Rarity.UNCOMMON)
                    .stacksTo(1)));

    public static final DeferredItem<Item> CUSTOM_SAMPLE_2 = ITEMS.register("custom_sample_2",
            () -> new GlowingItem(new Item.Properties()
                    .rarity(Rarity.UNCOMMON)
                    .stacksTo(1)));

    public static final DeferredItem<Item> CUSTOM_SAMPLE_3 = ITEMS.register("custom_sample_3",
            () -> new GlowingItem(new Item.Properties()
                    .rarity(Rarity.UNCOMMON)
                    .stacksTo(1)));

    public static final DeferredItem<Item> CUSTOM_SAMPLE_4 = ITEMS.register("custom_sample_4",
            () -> new GlowingItem(new Item.Properties()
                    .rarity(Rarity.RARE)
                    .stacksTo(1)));

    public static final DeferredItem<Item> CUSTOM_SAMPLE_5 = ITEMS.register("custom_sample_5",
            () -> new GlowingItem(new Item.Properties()
                    .rarity(Rarity.EPIC)
                    .stacksTo(1)));

    public static final DeferredItem<Item> NETHERITE_SAMPLE = ITEMS.register("netherite_sample",
            () -> new netherite_sample(new Item.Properties()
                    .rarity(Rarity.EPIC)
                    .stacksTo(64)));

    public static final DeferredItem<Item> EGG_CODEX = ITEMS.register("egg_codex",
            () -> new CodexBook(new Item.Properties()));

    public static final DeferredItem<Item> SUPER_ALLOY = ITEMS.register("super_alloy",
            () -> new Item(new Item.Properties()
                    .rarity(Rarity.RARE)
                    .stacksTo(64)));

    public static final DeferredItem<Item> WEATHER_STAFF = ITEMS.register("weather_staff",
            () -> new WeatherStaffItem(new Item.Properties()
                    .rarity(Rarity.EPIC)
                    .durability(20)
                    .setNoRepair()
                    .stacksTo(1)));

    public static final DeferredItem<Item> TIME_STAFF = ITEMS.register("time_staff",
            () -> new TimeStaffItem(new Item.Properties()
                    .rarity(Rarity.EPIC)
                    .durability(20)
                    .setNoRepair()
                    .stacksTo(1)));

    public static final DeferredItem<BlockItem> SPRESSED_GOLD_BLOCK = ITEMS.register("spressed_gold_block",
            () -> new BlockItem(ModBlocks.SPRESSED_GOLD_BLOCK.get(),
                    new Item.Properties()));

    public static final DeferredItem<BlockItem> SPRESSED_DIAMOND_BLOCK = ITEMS.register("spressed_diamond_block",
            () -> new BlockItem(ModBlocks.SPRESSED_DIAMOND_BLOCK.get(),
                    new Item.Properties()));

    public static final DeferredItem<BlockItem> SPRESSED_EMERALD_BLOCK = ITEMS.register("spressed_emerald_block",
            () -> new BlockItem(ModBlocks.SPRESSED_EMERALD_BLOCK.get(),
                    new Item.Properties()));

    public static final DeferredItem<BlockItem> LOW_GRADE_DIAMOND_ORE = ITEMS.register("low_grade_diamond_ore",
            () -> new BlockItem(ModBlocks.LOW_GRADE_DIAMOND_ORE.get(),
                    new Item.Properties()));

    public static final DeferredItem<BlockItem> LOW_GRADE_DEEPSLATE_DIAMOND_ORE = ITEMS.register("low_grade_deepslate_diamond_ore",
            () -> new BlockItem(ModBlocks.LOW_GRADE_DEEPSLATE_DIAMOND_ORE.get(),
                    new Item.Properties()));

    public static final DeferredItem<BlockItem> LOW_GRADE_IRON_ORE = ITEMS.register("low_grade_iron_ore",
            () -> new BlockItem(ModBlocks.LOW_GRADE_IRON_ORE.get(),
                    new Item.Properties()));

    public static final DeferredItem<BlockItem> LOW_GRADE_DEEPSLATE_IRON_ORE = ITEMS.register("low_grade_deepslate_iron_ore",
            () -> new BlockItem(ModBlocks.LOW_GRADE_DEEPSLATE_IRON_ORE.get(),
                    new Item.Properties()));


    public static final DeferredItem<BlockItem> LOW_GRADE_GOLD_ORE = ITEMS.register("low_grade_gold_ore",
            () -> new BlockItem(ModBlocks.LOW_GRADE_GOLD_ORE.get(),
                    new Item.Properties()));

    public static final DeferredItem<BlockItem> LOW_GRADE_DEEPSLATE_GOLD_ORE = ITEMS.register("low_grade_deepslate_gold_ore",
            () -> new BlockItem(ModBlocks.LOW_GRADE_DEEPSLATE_GOLD_ORE.get(),
                    new Item.Properties()));

    public static final DeferredItem<BlockItem> ENCHANTED_LIGHTNING_ROD = ITEMS.register("enchanted_lightning_rod",
            () -> new BlockItem(ModBlocks.ENCHANTED_LIGHTNING_ROD.get(),
                    new Item.Properties()));

    public static final DeferredItem<Item> CUSTOM_MACE = ITEMS.register("custom_mace",
            () -> new Custom_mace(new Item.Properties()));

    public static final DeferredItem<Item> BROKEN_MACE = ITEMS.register("broken_mace",
            () -> new Broken_mace(new Item.Properties()));

    public static final DeferredItem<Item> COKE = ITEMS.register("coke",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> COKE_POWDER = ITEMS.register("coke_powder",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> RAW_HEMATITE = ITEMS.register("raw_hematite",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> HEMATITE_POWDER = ITEMS.register("hematite_powder",
            () -> new Item(new Item.Properties()));


    public static final DeferredItem<Item> IRON_POWDER = ITEMS.register("iron_powder",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> IRON_MIX = ITEMS.register("iron_mix",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<BlockItem> BLESSING_TABLE_ITEM =
            ITEMS.registerSimpleBlockItem("blessing_table", ModBlocks.BLESSING_TABLE);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
