package com.egg.eggmod.villager;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;

public final class VillagerTradeItemFilter {
    private VillagerTradeItemFilter() {}

    // Обёртка: если результат оффера — запрещённый предмет, отклоняем оффер (возвращаем null)
    public static VillagerTrades.ItemListing wrap(VillagerTrades.ItemListing original) {
        return (Entity trader, RandomSource random) -> {
            MerchantOffer offer = original.getOffer(trader, random); // получить оффер из листинга
            if (offer == null) return null; // исходный листинг мог не сгенерировать оффер

            ItemStack result = offer.getResult(); // предмет-результат сделки
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(result.getItem()); // id предмета из реестра
            if (id != null && TradeItemBans.isBanned(id)) {
                return null; // «гасим» оффер, если предмет в бан-листе
            }
            return offer; // пропускаем оффер неизменённым
        };
    }
}
