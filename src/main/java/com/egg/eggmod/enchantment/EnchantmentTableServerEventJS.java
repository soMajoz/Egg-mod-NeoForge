package com.egg.eggmod.enchantment;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.BiConsumer;

public class EnchantmentTableServerEventJS extends EnchantmentTableEventJS {

    protected final EnchantmentMenuState state;
    private final BlockPos pos;
    private boolean itemChanged;
    private final Int2ObjectOpenHashMap<EnchantmentData> enchantments = new Int2ObjectOpenHashMap<>();

    public EnchantmentTableServerEventJS(ItemStack item, ItemStack secondItem, Level level, BlockPos pos, Player player, EnchantmentMenuState state) {
        super(item, secondItem, level, player, state.getMenu());
        this.pos = pos;
        this.state = state;
    }

    public BlockPos getPosition() {
        return pos;
    }

    public EnchantmentData get(int index) {
        Preconditions.checkElementIndex(index, getSize());
        return enchantments.computeIfAbsent(index, i -> {
            List<EnchantmentInstance> eis = state.getEnchantments(i);
            return new EnchantmentData(eis, i, state.getMenu(), getLevel());
        });
    }

    public int getSize() {
        return state.getMenu().costs.length;
    }

    public void setItem(ItemStack item) {
        this.itemChanged = true;
        this.item = item;
    }

    public boolean itemWasChanged() {
        return itemChanged;
    }
}
