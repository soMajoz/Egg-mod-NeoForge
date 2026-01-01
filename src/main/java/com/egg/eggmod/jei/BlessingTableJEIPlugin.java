package com.egg.eggmod.jei;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.block.ModBlocks;
import com.egg.eggmod.recipe.BlessingRecipe;
import com.egg.eggmod.recipe.ModRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

@JeiPlugin
public class BlessingTableJEIPlugin implements IModPlugin {
    
    public static final RecipeType<BlessingRecipe> BLESSING_RECIPE_TYPE = 
            RecipeType.create(Eggaddons.MODID, "blessing", BlessingRecipe.class);
    
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "jei_plugin");
    }
    
    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new BlessingTableRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }
    
    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // Получаем рецепты через RecipeManager из Minecraft
        // Проверяем, что мир загружен
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level != null) {
            RecipeManager recipeManager = mc.level.getRecipeManager();
            List<RecipeHolder<BlessingRecipe>> recipeHolders = recipeManager.getAllRecipesFor(ModRecipes.BLESSING_TYPE.get());
            // Извлекаем рецепты из RecipeHolder
            List<BlessingRecipe> recipes = recipeHolders.stream()
                    .map(RecipeHolder::value)
                    .toList();
            registration.addRecipes(BLESSING_RECIPE_TYPE, recipes);
        }
    }
    
    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.BLESSING_TABLE.get()), BLESSING_RECIPE_TYPE);
    }
}

