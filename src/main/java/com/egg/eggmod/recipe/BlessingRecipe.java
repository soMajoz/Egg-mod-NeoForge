package com.egg.eggmod.recipe;

import com.egg.eggmod.block.menu.BlessingTableMenu;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.List;

public class BlessingRecipe implements Recipe<BlessingRecipeInput> {

    public record LuckModifier(Ingredient item, float bonus) {
        public static final Codec<LuckModifier> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("item").forGetter(LuckModifier::item),
                Codec.FLOAT.fieldOf("bonus").forGetter(LuckModifier::bonus)
        ).apply(inst, LuckModifier::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, LuckModifier> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, LuckModifier::item,
                ByteBufCodecs.FLOAT, LuckModifier::bonus,
                LuckModifier::new
        );
    }

    private final int templateLevel;
    private final NonNullList<Ingredient> ingredients;
    private final float baseChance;
    private final ItemStack result;
    private final List<LuckModifier> luckModifiers; // Новое поле

    public BlessingRecipe(int templateLevel, List<Ingredient> ingredients, float baseChance, ItemStack result, List<LuckModifier> luckModifiers) {
        this.templateLevel = templateLevel;
        this.ingredients = NonNullList.create();
        this.ingredients.addAll(ingredients);
        this.baseChance = baseChance;
        this.result = result;
        this.luckModifiers = luckModifiers != null ? luckModifiers : new ArrayList<>();
    }

    @Override
    public boolean matches(BlessingRecipeInput input, Level level) {
        // Убрали проверку isClientSide, чтобы рецепты работали и на клиенте для отображения шанса

        // 1. Проверка шаблона (Слот 0)
        ItemStack center = input.getItem(0);
        if (center.isEmpty()) return false;
        
        ResourceLocation centerId = BuiltInRegistries.ITEM.getKey(center.getItem());
        int currentLevel = 0;
        if (centerId.equals(BlessingTableMenu.TEMPLATE_I)) currentLevel = 1;
        else if (centerId.equals(BlessingTableMenu.TEMPLATE_II)) currentLevel = 2;
        else if (centerId.equals(BlessingTableMenu.TEMPLATE_III)) currentLevel = 3;
        else if (centerId.equals(BlessingTableMenu.TEMPLATE_IV)) currentLevel = 4;

        if (currentLevel != this.templateLevel) return false;

        // 2. Проверка ингредиентов (Слоты 1-5)
        List<ItemStack> inputs = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                inputs.add(stack);
            }
        }

        if (inputs.size() != ingredients.size()) return false;

        List<Ingredient> remainingIngredients = new ArrayList<>(ingredients);
        
        for (ItemStack inp : inputs) {
            boolean matched = false;
            for (int i = 0; i < remainingIngredients.size(); i++) {
                if (remainingIngredients.get(i).test(inp)) {
                    remainingIngredients.remove(i);
                    matched = true;
                    break;
                }
            }
            if (!matched) return false;
        }

        return remainingIngredients.isEmpty();
    }

    @Override
    public ItemStack assemble(BlessingRecipeInput input, HolderLookup.Provider provider) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider) {
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.BLESSING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.BLESSING_TYPE.get();
    }
    
    public int getTemplateLevel() { return templateLevel; }
    public float getBaseChance() { return baseChance; }
    public NonNullList<Ingredient> getIngredients() { return ingredients; }
    public List<LuckModifier> getLuckModifiers() { return luckModifiers; }

    public static class Serializer implements RecipeSerializer<BlessingRecipe> {
        public static final MapCodec<BlessingRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Codec.INT.fieldOf("template_level").forGetter(BlessingRecipe::getTemplateLevel),
                Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").forGetter(BlessingRecipe::getIngredients),
                Codec.FLOAT.fieldOf("base_chance").forGetter(BlessingRecipe::getBaseChance),
                ItemStack.CODEC.fieldOf("result").forGetter(r -> r.result),
                LuckModifier.CODEC.listOf().optionalFieldOf("luck_modifiers", List.of()).forGetter(BlessingRecipe::getLuckModifiers)
        ).apply(inst, BlessingRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, BlessingRecipe> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, BlessingRecipe::getTemplateLevel,
                Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), BlessingRecipe::getIngredients,
                ByteBufCodecs.FLOAT, BlessingRecipe::getBaseChance,
                ItemStack.STREAM_CODEC, r -> r.result,
                LuckModifier.STREAM_CODEC.apply(ByteBufCodecs.list()), BlessingRecipe::getLuckModifiers,
                BlessingRecipe::new
        );

        @Override
        public MapCodec<BlessingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BlessingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
