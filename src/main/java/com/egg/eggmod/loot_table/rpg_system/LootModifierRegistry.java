package com.egg.eggmod.loot_table.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.loot_table.rpg_system.BestiaryLootModifier;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder; // ВАЖНЫЙ ИМПОРТ

public class LootModifierRegistry {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Eggaddons.MODID);

    // Используем DeferredHolder и приведение типов
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<BestiaryLootModifier>> BESTIARY_BONUS =
            LOOT_MODIFIER_SERIALIZERS.register("bestiary_bonus", BestiaryLootModifier.CODEC::get);
}
