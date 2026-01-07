package com.egg.eggmod.datagen;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.item.ModItems;
import com.egg.eggmod.loot_table.AddItemModifier;
import com.egg.eggmod.loot_table.ChestLootModifier;
import com.egg.eggmod.loot_table.EvokerTotemModifier;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.concurrent.CompletableFuture;

public class ModGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public ModGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Eggaddons.MODID);
    }

    @Override
    protected void start() {
        add("add_custom_item_to_bastion", new AddItemModifier(
                new LootItemCondition[] {
                        new LootTableIdCondition.Builder(ResourceLocation.withDefaultNamespace("chests/bastion_treasure")).build(),
                        LootItemRandomChanceCondition.randomChance(0.11f).build()
                },
                ModItems.NETHERITE_SAMPLE.get()
        ));
        add("evoker_totem_nerf", new EvokerTotemModifier(
                new LootItemCondition[] {
                        // Условие: срабатывать только если лут падает с EVOKER
                        LootItemEntityPropertyCondition.hasProperties(
                                LootContext.EntityTarget.THIS,
                                EntityPredicate.Builder.entity().of(EntityType.EVOKER).build()
                        ).build()
                }
        ));
        
        // Добавляем шаблон первого уровня во все сундуки с шансом 16%
        add("template_level_1_in_all_chests", new ChestLootModifier(
                new LootItemCondition[] {
                        // Пустой массив условий - проверка сундуков происходит внутри модификатора
                },
                ModItems.CUSTOM_SAMPLE.get(),
                0.16f // 16% шанс
        ));
    }
}
