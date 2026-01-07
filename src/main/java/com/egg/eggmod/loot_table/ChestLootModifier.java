package com.egg.eggmod.loot_table;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import com.egg.eggmod.Eggaddons;

/**
 * Модификатор, который добавляет предмет во все сундуки с заданным шансом.
 * Проверяет, что loot table ID начинается с "chests/".
 */
public class ChestLootModifier extends LootModifier {
    public static final MapCodec<ChestLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
            LootModifier.codecStart(inst)
                    .and(BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(m -> m.item))
                    .and(net.minecraft.util.ExtraCodecs.POSITIVE_FLOAT.fieldOf("chance").forGetter(m -> m.chance))
                    .apply(inst, ChestLootModifier::new));
    
    private final Item item;
    private final float chance;

    public ChestLootModifier(LootItemCondition[] conditionsIn, Item item, float chance) {
        super(conditionsIn);
        this.item = item;
        this.chance = chance;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext lootContext) {
        // Проверяем, что это сундук (loot table ID начинается с "chests/") или бочка
        if (lootContext.getQueriedLootTableId() != null) {
            String path = lootContext.getQueriedLootTableId().getPath();
            if (path.startsWith("chests/") || path.contains("barrel")) {
                // Проверяем все условия
                for (LootItemCondition condition : this.conditions) {
                    if (!condition.test(lootContext)) {
                        return generatedLoot;
                    }
                }
                // Проверяем шанс
                if (lootContext.getRandom().nextFloat() < chance) {
                    generatedLoot.add(new ItemStack(this.item));
                    Eggaddons.LOGGER.info("Added item {} to chest/barrel loot: {}", this.item.getDescriptionId(), path);
                }
            }
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}

