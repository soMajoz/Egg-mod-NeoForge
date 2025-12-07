package com.egg.eggmod.commands.shop.utils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CurrencyHandler {
    private static final Item GOLD_COIN = BuiltInRegistries.ITEM.get(ResourceLocation.parse("eggaddons:gold_coin"));
    private static final Item IRON_COIN = BuiltInRegistries.ITEM.get(ResourceLocation.parse("eggaddons:iron_coin"));
    // Ивентовая монета (проверьте ID, если он отличается)
    private static final Item EVENT_COIN = BuiltInRegistries.ITEM.get(ResourceLocation.parse("eggaddons:event_coin"));

    private static final int RATE = 10; // 1 Gold = 10 Iron

    /**
     * Покупка за ОБЫЧНУЮ валюту (Серебро/Золото) с авто-конвертацией.
     */
    public static boolean tryPurchase(Player player, int costInSilver) {
        // 1. Считаем баланс
        int totalSilverValue = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == IRON_COIN) totalSilverValue += stack.getCount();
            if (stack.getItem() == GOLD_COIN) totalSilverValue += stack.getCount() * RATE;
        }

        if (totalSilverValue < costInSilver) return false;

        // 2. Списываем Серебро
        int remainingCost = costInSilver;
        for (ItemStack stack : player.getInventory().items) {
            if (remainingCost <= 0) break;

            if (stack.getItem() == IRON_COIN) {
                int count = stack.getCount();
                int toTake = Math.min(count, remainingCost);
                stack.shrink(toTake);
                remainingCost -= toTake;
            }
        }

        // 3. Списываем Золото (если нужно)
        if (remainingCost > 0) {
            for (ItemStack stack : player.getInventory().items) {
                if (remainingCost <= 0) break;

                if (stack.getItem() == GOLD_COIN) {
                    int goldNeeded = (int) Math.ceil((double) remainingCost / RATE);
                    int count = stack.getCount();
                    int goldToTake = Math.min(count, goldNeeded);
                    int valueTaken = goldToTake * RATE;

                    stack.shrink(goldToTake);
                    remainingCost -= valueTaken;
                }
            }
        }

        // 4. Сдача
        if (remainingCost < 0) {
            int change = Math.abs(remainingCost);
            giveItem(player, new ItemStack(IRON_COIN, change));
        }

        return true;
    }

    /**
     * Покупка за ИВЕНТОВУЮ валюту (Без конвертации).
     */
    public static boolean tryPurchaseEventCurrency(Player player, int cost) {
        int totalEventCoins = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == EVENT_COIN) {
                totalEventCoins += stack.getCount();
            }
        }

        if (totalEventCoins < cost) return false;

        int remainingCost = cost;
        for (ItemStack stack : player.getInventory().items) {
            if (remainingCost <= 0) break;

            if (stack.getItem() == EVENT_COIN) {
                int count = stack.getCount();
                int toTake = Math.min(count, remainingCost);

                stack.shrink(toTake);
                remainingCost -= toTake;
            }
        }
        return true;
    }

    private static void giveItem(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
