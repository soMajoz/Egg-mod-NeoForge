package com.egg.eggmod.loot_table;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.loot_table.rpg_system.BestiaryLootModifier;
import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

import static net.neoforged.neoforge.registries.NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS;

public class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Eggaddons.MODID);

    public static final Supplier<MapCodec<? extends IGlobalLootModifier>> ADD_ITEM =
            LOOT_MODIFIER_SERIALIZERS.register("add_item", () -> AddItemModifier.CODEC);

    public static final Supplier<MapCodec<? extends IGlobalLootModifier>> EVOKER_TOTEM =
            LOOT_MODIFIER_SERIALIZERS.register("evoker_totem_chance", EvokerTotemModifier.CODEC);

    public static final Supplier<MapCodec<BestiaryLootModifier>> BESTIARY_LOOT_MODIFIER =
            LOOT_MODIFIER_SERIALIZERS.register("bestiary_loot", BestiaryLootModifier.CODEC);

    public static final Supplier<MapCodec<? extends IGlobalLootModifier>> CHEST_LOOT =
            LOOT_MODIFIER_SERIALIZERS.register("chest_loot", () -> ChestLootModifier.CODEC);

    public static void register(IEventBus eventBus) {
        LOOT_MODIFIER_SERIALIZERS.register(eventBus);
    }
}
