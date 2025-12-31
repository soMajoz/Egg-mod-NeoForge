package com.egg.eggmod.block.custom;

import com.egg.eggmod.recipe.BlessingRecipe;
import com.egg.eggmod.recipe.BlessingRecipeInput;
import com.egg.eggmod.recipe.ModRecipes;
import net.minecraft.core.registries.Registries;
import com.egg.eggmod.block.menu.BlessingTableMenu;
import com.egg.eggmod.block.ModBlocksEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Optional;

public class BlessingTableBlockEntity extends BaseContainerBlockEntity {

    // 0..6 слоты (всего 7): 0=Template, 1..5=Ingredients, 6=Luck
    private NonNullList<ItemStack> items = NonNullList.withSize(7, ItemStack.EMPTY);

    public BlessingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocksEntity.BLESSING_TABLE_ENTITY.get(), pos, state);
    }

    // ====== инвентарь ======

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int index) {
        return items.get(index);
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        items.set(index, stack);
        setChanged();
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        ItemStack result = ContainerHelper.removeItem(items, index, count);
        if (!result.isEmpty()) setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return ContainerHelper.takeItem(items, index);
    }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
    }

    // ====== сохранение ======

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        ContainerHelper.saveAllItems(tag, items, provider);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        items = NonNullList.withSize(7, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, provider);
    }

    // ====== меню ======

    @Override
    protected AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory playerInv) {
        return new com.egg.eggmod.block.menu.BlessingTableMenu(id, playerInv);
    }

    @Override
    protected net.minecraft.network.chat.Component getDefaultName() {
        return net.minecraft.network.chat.Component.translatable("block.eggaddons.blessing_table");
    }

    public void craft(Player player) {
        System.out.println("SERVER: Craft method called for player " + player.getName().getString());
        if (this.level == null || this.level.isClientSide) return;

        BlessingRecipeInput input = new BlessingRecipeInput(this);
        
        // Используем зарегистрированный тип рецепта
        Optional<RecipeHolder<BlessingRecipe>> recipeOptional = this.level.getRecipeManager()
                .getRecipeFor(ModRecipes.BLESSING_TYPE.get(), input, this.level);

        if (recipeOptional.isEmpty()) {
            System.out.println("SERVER: No recipe found for input!");
            player.sendSystemMessage(Component.literal("§cНет рецепта!"));
            return;
        }
        
        System.out.println("SERVER: Recipe found: " + recipeOptional.get().id());
        BlessingRecipe recipe = recipeOptional.get().value();
        
        // Шанс
        float chance = recipe.getBaseChance();
        ItemStack luckStack = this.getItem(6);
        float luckBonus = 0f;

        if (!luckStack.isEmpty()) {
            for (BlessingRecipe.LuckModifier modifier : recipe.getLuckModifiers()) {
                if (modifier.item().test(luckStack)) {
                    luckBonus = modifier.bonus();
                    break; 
                }
            }
        }

        float totalChance = chance + luckBonus;
        
        // RNG
        boolean success = this.level.random.nextFloat() < totalChance;
        
        player.sendSystemMessage(Component.literal(success ? "§aУспех! (" + (int)(totalChance*100) + "%)" : "§cНеудача! (" + (int)(totalChance*100) + "%)"));

        // Поглощаем ингредиенты (Слоты 1-5)
        for(int i=1; i<=5; i++) {
            this.setItem(i, ItemStack.EMPTY);
        }
        
        // Поглощаем предмет удачи (1 шт)
        if (!luckStack.isEmpty()) {
            this.removeItem(6, 1);
        }

        ItemStack center = this.getItem(0);

        if (success) {
            // Успех: Ставим результат
            this.setItem(0, recipe.getResultItem(this.level.registryAccess()).copy());
        } else {
            // Неудача: Понижаем уровень
            ItemStack downgrade = getDowngradedTemplate(center);
            this.setItem(0, downgrade);
        }
    }

    private ItemStack getDowngradedTemplate(ItemStack current) {
        ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(current.getItem());
        
        if (id.equals(BlessingTableMenu.TEMPLATE_II)) return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(BlessingTableMenu.TEMPLATE_I));
        if (id.equals(BlessingTableMenu.TEMPLATE_III)) return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(BlessingTableMenu.TEMPLATE_II));
        if (id.equals(BlessingTableMenu.TEMPLATE_IV)) return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(BlessingTableMenu.TEMPLATE_III));
        
        return current.copy(); 
    }
}
