package com.egg.eggmod.loot_table;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

public class EvokerTotemModifier extends LootModifier {

    // Кодек для сериализации нашего модификатора
    public static final Supplier<MapCodec<EvokerTotemModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, EvokerTotemModifier::new)));

    public EvokerTotemModifier(LootItemCondition[] conditionsIn) {
        super(conditionsIn);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        // Проходим по сгенерированному луту
        // Используем итератор, чтобы безопасно удалять элементы во время перебора
        generatedLoot.removeIf(stack -> {
            // Если это Тотем бессмертия
            if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
                // Генерируем случайное число. Если оно > 0.25 (75% шанс), мы удаляем предмет (возвращаем true)
                // context.getRandom() обеспечивает синхронизированный рандом майнкрафта
                return context.getRandom().nextFloat() > 0.25f;
            }
            return false; // Остальные предметы не трогаем
        });

        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
