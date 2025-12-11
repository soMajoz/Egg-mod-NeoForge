package com.egg.eggmod.loot_table.rpg_system;

import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

public class BestiaryLootModifier extends LootModifier {

    public static final Supplier<MapCodec<BestiaryLootModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, BestiaryLootModifier::new)));

    public BestiaryLootModifier(LootItemCondition[] conditionsIn) {
        super(conditionsIn);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        // 1. Получаем КТО убил (Игрок) и КОГО убили (Моб)
        // ВАЖНО: THIS_ENTITY = Труп моба, ATTACKING_ENTITY = Игрок
        Entity victim = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        Entity killer = context.getParamOrNull(LootContextParams.ATTACKING_ENTITY);

        // Проверяем, что убийца - это игрок, и жертва существует
        if (killer instanceof Player player && victim != null) {

            // Получаем прогрессию
            var progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            String mobId = EntityType.getKey(victim.getType()).toString();

            // Считаем уровень бестиария для этого моба
            int kills = progression.getMobKillsMap().getOrDefault(mobId, 0);
            int level = Math.min(25, kills / 10); // 10 киллов = 1 уровень

            // ТЗ: +1% к шансу дропа за каждые 5 уровней (5, 10, 15, 20, 25)
            // Уровень 5 -> 1%, Уровень 25 -> 5%
            int bonusStacks = level / 5;
            float chanceBonus = bonusStacks * 0.01f; // 0.01 = 1%

            if (chanceBonus > 0) {
                // Если сработал шанс
                // Мы проходим по списку УЖЕ выпавшего лута и с шансом chanceBonus дублируем каждый предмет

                ObjectArrayList<ItemStack> extraLoot = new ObjectArrayList<>();

                for (ItemStack stack : generatedLoot) {
                    // Проверка шанса для каждого предмета отдельно
                    if (context.getRandom().nextFloat() < chanceBonus) {
                        // Дублируем предмет
                        ItemStack copy = stack.copy();
                        extraLoot.add(copy);

                        // DEBUG (можно убрать)
                        // System.out.println("EGGMOD BESTIARY BONUS: Duplicated " + copy.getDisplayName().getString());
                    }
                }

                // Добавляем бонусный лут в общий список
                generatedLoot.addAll(extraLoot);
            }
        }

        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
