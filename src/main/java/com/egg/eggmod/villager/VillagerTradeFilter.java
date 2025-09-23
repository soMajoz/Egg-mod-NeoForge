package com.egg.eggmod.villager;


import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.enchantment.EnchantLimits;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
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

    private VillagerTradeFilter() {}

    // Обёртка ItemListing, которая отклоняет оффер (возвращает null), если результат нарушает правило
    public static ItemListing wrap(ItemListing original) {
        return (Entity trader, RandomSource random) -> {
            MerchantOffer offer = original.getOffer(trader, random);
            if (offer == null) return null; // исходный листинг мог не сгенерировать оффер [web:126]
            ItemStack result = offer.getResult();
            return denyByIds(result) ? null : offer;
        };
    }

    // Проверка результата: если есть зачарование с уровнем ≥ порога (первый запрещённый) — запретить
    static boolean denyByIds(ItemStack stack) {
        if (!EnchantmentHelper.hasAnyEnchantments(stack)) return false; // быстрый выход без чар [web:176]
        var ench = EnchantmentHelper.getEnchantmentsForCrafting(stack); // ItemEnchantments (holder->level) [web:138]
        for (Holder<Enchantment> holder : ench.keySet()) {
            var keyOpt = holder.unwrapKey(); // Optional<ResourceKey<Enchantment>> [web:126]
            if (keyOpt.isEmpty()) continue;
            ResourceLocation id = keyOpt.get().location(); // имя зачарования в реестре [web:212][web:191]
            Integer firstDisallowed = EnchantLimits.FORBIDDEN_IDS.get(id); // берем порог из единого конфига [web:212]
            if (firstDisallowed == null) continue;
            int lvl = ench.getLevel(holder); // уровень в результате [web:176]
            if (lvl >= firstDisallowed) {
                return true;
            }
        }
        return false;
    }
}
