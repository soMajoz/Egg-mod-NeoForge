package com.egg.eggmod.villager;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class VillagerTradeHandler {

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        // Удаляем нежелательные торговые предложения
        removeUnwantedTrades(event);

        // Добавляем кастомные торговые предложения
        addCustomTrades(event);
    }

    private static void removeUnwantedTrades(VillagerTradesEvent event) {
        VillagerProfession profession = event.getType();

        // Удаляем торговые предложения для кузнеца (armorer)
        if (profession == VillagerProfession.ARMORER) {
            removeTradesWithItems(event, Arrays.asList(
                    Items.DIAMOND_HELMET,
                    Items.DIAMOND_CHESTPLATE,
                    Items.DIAMOND_LEGGINGS,
                    Items.DIAMOND_BOOTS
            ));
        }

        // Удаляем торговые предложения для фермера
        if (profession == VillagerProfession.FARMER) {
            removeTradesWithItems(event, Arrays.asList(Items.GOLDEN_CARROT));
        }

        // Удаляем торговые предложения для инструментальщика
        if (profession == VillagerProfession.TOOLSMITH) {
            removeTradesWithItems(event, Arrays.asList(
                    Items.DIAMOND_PICKAXE,
                    Items.DIAMOND_AXE,
                    Items.DIAMOND_SHOVEL,
                    Items.DIAMOND_HOE
            ));
        }

        // Удаляем торговые предложения для оружейника
        if (profession == VillagerProfession.WEAPONSMITH) {
            removeTradesWithItems(event, Arrays.asList(
                    Items.DIAMOND_SWORD,
                    Items.DIAMOND_AXE
            ));
        }
    }

    private static void removeTradesWithItems(VillagerTradesEvent event, List<net.minecraft.world.item.Item> itemsToRemove) {
        for (int level = 1; level <= 5; level++) {
            List<VillagerTrades.ItemListing> trades = event.getTrades().get(level);
            if (trades != null) {
                trades.removeIf(trade -> {
                    try {
                        // Безопасно создаем предложение с проверкой на null
                        MerchantOffer offer = trade.getOffer(null, RandomSource.create());
                        if (offer != null) {
                            ItemStack result = offer.getResult();
                            return itemsToRemove.contains(result.getItem());
                        }
                    } catch (Exception e) {
                        // Если торговое предложение не может быть создано с null trader,
                        // пропускаем его (не удаляем)
                        return false;
                    }
                    return false;
                });
            }
        }
    }

    private static void addCustomTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.LIBRARIAN) {
            // Добавляем кастомные торговые предложения для библиотекаря 5 уровня
            List<VillagerTrades.ItemListing> level5Trades = event.getTrades().get(5);
            if (level5Trades == null) {
                level5Trades = new ArrayList<>();
                event.getTrades().put(5, level5Trades);
            }

            // Добавляем торговые предложения с шаблонами зачарований
            level5Trades.add(new EnchantmentSampleTrade());
        }
    }

    private static class EnchantmentSampleTrade implements VillagerTrades.ItemListing {
        private static final List<EnchantmentSampleItem> ENCHANTMENT_SAMPLES = Arrays.asList(
                new EnchantmentSampleItem("Шаблон зачарования Острота V", "minecraft:sharpness", 5),
                new EnchantmentSampleItem("Шаблон зачарования Сила V", "minecraft:power", 5),
                new EnchantmentSampleItem("Шаблон зачарования Эффективность V", "minecraft:efficiency", 5),
                new EnchantmentSampleItem("Шаблон зачарования Защита IV", "minecraft:protection", 4),
                new EnchantmentSampleItem("Шаблон зачарования Добыча III", "minecraft:looting", 3),
                new EnchantmentSampleItem("Шаблон зачарования Прочность III", "minecraft:unbreaking", 3),
                new EnchantmentSampleItem("Шаблон зачарования Удача III", "minecraft:fortune", 3),
                new EnchantmentSampleItem("Шаблон зачарования Починка", "minecraft:mending", 1),
                new EnchantmentSampleItem("Шаблон зачарования Бесконечность", "minecraft:infinity", 1)
        );

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            if (random.nextDouble() < 0.4) { // 40% шанс
                EnchantmentSampleItem sample = ENCHANTMENT_SAMPLES.get(random.nextInt(ENCHANTMENT_SAMPLES.size()));

                // Создаем кастомный предмет (замените на ваш кастомный предмет)
                ItemStack result = new ItemStack(Items.PAPER); // Временно используем бумагу
                result.set(DataComponents.ITEM_NAME, Component.literal(sample.name));
                // Здесь можно добавить кастомные данные через DataComponents

                // Создаем стоимость торговли
                ItemCost emeraldCost = new ItemCost(Items.EMERALD, random.nextInt(35) + 30); // 30-64 изумруда
                Optional<ItemCost> paperCost = Optional.of(new ItemCost(Items.PAPER)); // special_paper - замените на ваш предмет

                return new MerchantOffer(
                        emeraldCost,
                        paperCost,
                        result,
                        10, // maxUses
                        5,  // villagerXp
                        0.2f // priceMultiplier
                );
            }
            return null;
        }
    }

    private static class EnchantmentSampleItem {
        final String name;
        final String enchantId;
        final int level;

        EnchantmentSampleItem(String name, String enchantId, int level) {
            this.name = name;
            this.enchantId = enchantId;
            this.level = level;
        }
    }
}
