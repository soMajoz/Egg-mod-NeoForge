package com.egg.eggmod.event;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;

import javax.annotation.Nullable;
import java.util.List;

public class ClientEnchantTableTooltipEvent extends Event {
    private final ItemStack item;
    private final ItemStack secondItem;
    private final Level level;
    private final Player player;
    private final EnchantmentMenu menu;
    private final int slot;
    private final List<Component> components;

    private @Nullable EnchantmentInstance clue;

    public ClientEnchantTableTooltipEvent(ItemStack item,
                                          ItemStack secondItem,
                                          Level level,
                                          Player player,
                                          EnchantmentMenu menu,
                                          int slot,
                                          List<Component> components) {
        this.item = item; this.secondItem = secondItem; this.level = level; this.player = player;
        this.menu = menu; this.slot = slot; this.components = components;
    }

    public List<Component> getComponents() { return components; } // можно удалять/добавлять[attached_file:8]
    public void clearComponents() { components.clear(); } // аналог MoreJS[attached_file:8]
    public void addComponent(Component c) { components.add(c); } // аналог[attached_file:8]
    public void addComponent(int index, Component c) { components.add(index, c); } // аналог[attached_file:8]

    public int getSlot() { return slot; } // индекс варианта в меню[attached_file:8]
    public int getRequiredLevel() { return menu.costs[slot]; } // как в MoreJS[attached_file:8]

    public EnchantmentInstance getClue() {
        if (clue == null) {
            int enchantId = menu.enchantClue[slot];
            int lvl = menu.levelClue[slot];
            var reg = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            var holder = reg.getHolder(enchantId).orElseThrow(() -> new IllegalStateException("No enchant for id " + enchantId));
            clue = new EnchantmentInstance(holder, lvl);
        }
        return clue; // точь-в-точь логика MoreJS[attached_file:8]
    }

    // Геттеры item/secondItem/level/player/menu при необходимости
}
