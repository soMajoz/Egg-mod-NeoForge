package com.egg.eggmod.commands.shop.config;

import net.minecraft.world.item.ItemStack;

public class ShopTrade {
    public final ItemStack item;
    public final int cost;
    public final boolean isEventCurrency; // true = ивентовая валюта, false = обычная

    public ShopTrade(ItemStack item, int cost, boolean isEventCurrency) {
        this.item = item;
        this.cost = cost;
        this.isEventCurrency = isEventCurrency;
    }

    // Для совместимости со старым кодом (если где-то используется конструктор без флага)
    public ShopTrade(ItemStack item, int cost) {
        this(item, cost, false);
    }
}
