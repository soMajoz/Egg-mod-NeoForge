package com.egg.eggmod.event;

import com.egg.eggmod.enchantment.EnchantmentData;
import com.egg.eggmod.enchantment.EnchantmentMenuState;
import com.egg.eggmod.enchantment.PlayerEnchantEventJS;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.bus.api.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Server-side event: decide whether the current item is enchantable in the table.
 * Analog of MoreJS "isEnchantable".
 */
import net.neoforged.bus.api.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Server-side: fired right before enchanting is applied to the item,
 * allowing handlers to validate, modify, or deny the application.
 * Mirrors MoreJS "playerEnchant" with hasResult().
 */
public class PlayerEnchantEvent extends Event {

    public record Context(ItemStack item,
                          ItemStack secondItem,
                          Level level,
                          BlockPos pos,
                          Player player,
                          EnchantmentMenuState state,
                          int requiredLevel) {}

    private final Context ctx;
    private final List<EnchantmentInstance> enchantments; // mutable working list
    private Boolean allowed = true; // null = keep default flow

    public PlayerEnchantEvent(Context ctx, List<EnchantmentInstance> toApply) {
        this.ctx = ctx;
        this.enchantments = new ArrayList<>(toApply);
    }

    public Context getContext() { return ctx; } // содержит уровень, позицию, игрока, предметы, слот, requiredLevel[attached_file:4]

    public List<EnchantmentInstance> getEnchantments() { return Collections.unmodifiableList(enchantments); } // текущий список к применению[attached_file:4]

    public void setEnchantments(List<EnchantmentInstance> newList) { // заменить весь список
        enchantments.clear();
        enchantments.addAll(newList);
    }

    public void addEnchant(EnchantmentInstance ei) { enchantments.add(ei); } // добавить чар
    public boolean removeIf(java.util.function.Predicate<EnchantmentInstance> p) { return enchantments.removeIf(p); } // удалить по предикату

    public int getRequiredLevel() { return ctx.requiredLevel(); } // как в MoreJS PlayerEnchantEventJS.getRequiredLevel()[attached_file:4]

    public void setAllowed(boolean v) { this.allowed = v; } // аналог hasResult()/setResult в MoreJS[attached_file:4]
    public Boolean getAllowed() { return allowed; }
    public boolean hasResult() { return allowed != null; } // тристоронняя семантика результата
    public boolean falseResult() { return allowed == false; }
    public boolean trueResult() { return allowed == true; }
}