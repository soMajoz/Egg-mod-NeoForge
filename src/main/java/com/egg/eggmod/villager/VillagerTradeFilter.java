package com.egg.eggmod.villager;


import com.egg.eggmod.Eggaddons;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.Map;

public final class VillagerTradeFilter {

    // Список запретов: зачарование -> минимальный уровень (>=)
    // В 1.21 встроенные зачарования представлены как Holder<Enchantment>, поэтому используем Holder-ключи.
    private static final Map<ResourceKey<Enchantment>, Integer> FORBIDDEN_KEYS = Map.of(
            Enchantments.SHARPNESS, 4,
            Enchantments.UNBREAKING, 3,
            Enchantments.EFFICIENCY, 4,
            Enchantments.FORTUNE, 3,
            Enchantments.SILK_TOUCH, 1,
            Enchantments.INFINITY, 1,
            Enchantments.PROTECTION, 4,
            Enchantments.POWER, 4,
            Enchantments.LOOTING, 3,
            Enchantments.MENDING, 1
    );

    // Обёртка ItemListing, которая отклоняет оффер (возвращает null), если результат нарушает правило
    public static ItemListing wrap(ItemListing original) {
        return (Entity trader, RandomSource random) -> {
            MerchantOffer offer = original.getOffer(trader, random);
            if (offer == null) return null; // исходный листинг мог не сгенерировать оффер
            ItemStack result = offer.getResult();
            return denyByKeys(result) ? null : offer;
        };
    }

    // Проверка результата: если есть запрещённые зачарования с уровнем >= порога — запретить
    static boolean denyByKeys(ItemStack stack) {
        if (!EnchantmentHelper.hasAnyEnchantments(stack)) return false;
        var ench = EnchantmentHelper.getEnchantmentsForCrafting(stack); // ItemEnchantments
        for (var holder : ench.keySet()) {
            var keyOpt = holder.unwrapKey();
            if (keyOpt.isEmpty()) continue;
            var min = FORBIDDEN_KEYS.get(keyOpt.get());
            if (min == null) continue;
            int lvl = ench.getLevel(holder);
            if (lvl >= min) return true;
        }
        return false;
    }
}
