package com.egg.eggmod.commands.shop.utils;

import net.minecraft.core.registries.BuiltInRegistries; // <-- Новый импорт
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

public class CurrencyHandler {
    // Получаем предметы через BuiltInRegistries
    private static final Item GOLD_COIN = BuiltInRegistries.ITEM.get(ResourceLocation.parse("eggaddons:gold_coin"));
    private static final Item IRON_COIN = BuiltInRegistries.ITEM.get(ResourceLocation.parse("eggaddons:iron_coin"));

    private static final int RATE = 10; // 1 Gold = 10 Iron

    public static boolean tryPurchase(Player player, int costInSilver) {
        int totalSilverValue = 0;

        // 1. Считаем все деньги игрока
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == IRON_COIN) totalSilverValue += stack.getCount();
            if (stack.getItem() == GOLD_COIN) totalSilverValue += stack.getCount() * RATE;
        }

        // 2. Проверяем хватает ли
        if (totalSilverValue < costInSilver) return false;

        // 3. Забираем ВСЕ монеты у игрока (чтобы перевыдать сдачу)
        player.getInventory().clearOrCountMatchingItems(p -> p.getItem() == GOLD_COIN, 9999, player.inventoryMenu.getCraftSlots());
        player.getInventory().clearOrCountMatchingItems(p -> p.getItem() == IRON_COIN, 9999, player.inventoryMenu.getCraftSlots());

        // 4. Вычисляем остаток
        int remainingValue = totalSilverValue - costInSilver;

        // 5. Конвертируем остаток обратно в предметы (Золото + Серебро)
        int goldToGive = remainingValue / RATE;
        int silverToGive = remainingValue % RATE;

        if (goldToGive > 0) {
            giveItem(player, new ItemStack(GOLD_COIN, goldToGive));
        }
        if (silverToGive > 0) {
            giveItem(player, new ItemStack(IRON_COIN, silverToGive));
        }

        return true;
    }

    private static void giveItem(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false); // Если инвентарь полон, кидаем под ноги
        }
    }
}
