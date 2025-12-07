package com.egg.eggmod.loot_table.rpg_system;

import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.item.ModItems;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public class BestiaryLootModifier extends LootModifier {
    public static final Supplier<MapCodec<BestiaryLootModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, BestiaryLootModifier::new)));

    public BestiaryLootModifier(LootItemCondition[] conditionsIn) {
        super(conditionsIn);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (context.hasParam(LootContextParams.THIS_ENTITY) &&
                context.getParam(LootContextParams.THIS_ENTITY) instanceof ServerPlayer player) {

            var progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
            // Пример: Если у игрока > 500 XP, есть шанс получить Золотую Монету с любого моба
            if (progression.getEggXp() > 500) {
                if (context.getRandom().nextFloat() < 0.05f) { // 5% шанс
                    generatedLoot.add(new ItemStack(ModItems.GOLD_COIN.get()));
                }
            }
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
