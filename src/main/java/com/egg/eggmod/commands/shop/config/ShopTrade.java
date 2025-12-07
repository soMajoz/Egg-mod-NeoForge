package com.egg.eggmod.commands.shop.config;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public class ShopTrade {
    public final ItemStack item;
    public final int cost;
    public final boolean isEventCurrency;
    public final List<Component> description;

    // ID лота для магазинов игроков.
    // Если null, то это админский товар (покупка по индексу).
    public final String lotId;

    // Полный конструктор
    public ShopTrade(ItemStack item, int cost, boolean isEventCurrency, List<Component> description, String lotId) {
        this.item = item;
        this.cost = cost;
        this.isEventCurrency = isEventCurrency;
        this.description = description;
        this.lotId = lotId;
    }

    // Конструктор для админских товаров (lotId = null)
    public ShopTrade(ItemStack item, int cost, boolean isEventCurrency, List<Component> description) {
        this(item, cost, isEventCurrency, description, null);
    }

    // Упрощенный конструктор (без описания и ивент валюты)
    public ShopTrade(ItemStack item, int cost) {
        this(item, cost, false, null, null);
    }
}
