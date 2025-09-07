package com.egg.eggmod.items;

import com.egg.eggmod.Eggaddons;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class Items {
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
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> EVENT_COIN = ITEMS.register("event_coin",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> TRUE_TOTEM = ITEMS.register("true_totem",
            () -> new Item(new Item.Properties()
                    .rarity(Rarity.EPIC)
                    .stacksTo(1)));

    public static final DeferredItem<Item> ENCHANTMENT_SAMPLE = ITEMS.register("enchantment_sample",
            () -> new GlowingItem(new Item.Properties()
                    .rarity(Rarity.UNCOMMON)
                    .stacksTo(1)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
