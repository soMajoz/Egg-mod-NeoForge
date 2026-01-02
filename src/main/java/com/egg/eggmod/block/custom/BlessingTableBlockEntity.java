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
import net.minecraft.core.particles.ParticleTypes;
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
            return;
        }
        
        System.out.println("SERVER: Recipe found: " + recipeOptional.get().id());
        BlessingRecipe recipe = recipeOptional.get().value();
        
        // Шанс
        float chance = recipe.getBaseChance();
        ItemStack luckStack = this.getItem(6);
        float luckBonus = 0f;
        int keysToConsume = 0;

        if (!luckStack.isEmpty() && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(luckStack.getItem())
                .equals(ResourceLocation.parse("minecraft:trial_key"))) {
            
            float neededChance = 0.9f - chance;
            if (neededChance > 0) {
                 int usefulKeys = (int) Math.ceil(neededChance / 0.05f);
                 keysToConsume = Math.min(luckStack.getCount(), usefulKeys);
                 luckBonus = keysToConsume * 0.05f;
            }
        }

        float totalChance = Math.min(0.9f, chance + luckBonus);
        
        // RNG
        boolean success = this.level.random.nextFloat() < totalChance;

        // Поглощаем ингредиенты (Слоты 1-5)
        for(int i=1; i<=5; i++) {
            if (!this.getItem(i).isEmpty()) {
                this.removeItem(i, 1);
            }
        }
        
        // Поглощаем предмет удачи
        if (keysToConsume > 0) {
            this.removeItem(6, keysToConsume);
        }

        ItemStack center = this.getItem(0);

        if (success) {
            // Успех: Ставим результат
            this.setItem(0, recipe.getResultItem(this.level.registryAccess()).copy());
            
            // Визуальные эффекты успеха
            spawnSuccessEffects();
        } else {
            // Неудача: Понижаем уровень
            ItemStack downgrade = getDowngradedTemplate(center);
            this.setItem(0, downgrade);
            
            // Визуальные эффекты неудачи
            spawnFailureEffects();
        }
    }

    private ItemStack getDowngradedTemplate(ItemStack current) {
        ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(current.getItem());
        
        if (id.equals(BlessingTableMenu.TEMPLATE_II)) return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(BlessingTableMenu.TEMPLATE_I));
        if (id.equals(BlessingTableMenu.TEMPLATE_III)) return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(BlessingTableMenu.TEMPLATE_II));
        if (id.equals(BlessingTableMenu.TEMPLATE_IV)) return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(BlessingTableMenu.TEMPLATE_III));
        
        return current.copy(); 
    }

    public int time;
    public float flip;
    public float oFlip;
    public float flipT;
    public float flipA;
    public float open;
    public float oOpen;
    public float rot;
    public float oRot;
    public float tRot;

    // === МАГИЧЕСКИЕ ЭФФЕКТЫ ===
    
    private void spawnSuccessEffects() {
        if (this.level == null) return;
        BlockPos pos = this.getBlockPos();
        
        // Зелёные частицы успеха
        for (int i = 0; i < 20; i++) {
            double x = pos.getX() + 0.5 + (this.level.random.nextDouble() - 0.5) * 1.0;
            double y = pos.getY() + 1.0 + this.level.random.nextDouble() * 0.5;
            double z = pos.getZ() + 0.5 + (this.level.random.nextDouble() - 0.5) * 1.0;
            
            this.level.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 
                (this.level.random.nextDouble() - 0.5) * 0.2, 
                0.1 + this.level.random.nextDouble() * 0.2, 
                (this.level.random.nextDouble() - 0.5) * 0.2);
        }
        
        // Звёздочки успеха
        for (int i = 0; i < 10; i++) {
            double x = pos.getX() + 0.5 + (this.level.random.nextDouble() - 0.5) * 0.8;
            double y = pos.getY() + 0.8 + this.level.random.nextDouble() * 0.5;
            double z = pos.getZ() + 0.5 + (this.level.random.nextDouble() - 0.5) * 0.8;
            
            this.level.addParticle(ParticleTypes.ENCHANT, x, y, z, 0, 0.2, 0);
        }
    }
    
    private void spawnFailureEffects() {
        if (this.level == null) return;
        BlockPos pos = this.getBlockPos();
        
        // Красные частицы неудачи
        for (int i = 0; i < 15; i++) {
            double x = pos.getX() + 0.5 + (this.level.random.nextDouble() - 0.5) * 1.0;
            double y = pos.getY() + 1.0 + this.level.random.nextDouble() * 0.5;
            double z = pos.getZ() + 0.5 + (this.level.random.nextDouble() - 0.5) * 1.0;
            
            this.level.addParticle(ParticleTypes.ANGRY_VILLAGER, x, y, z, 
                (this.level.random.nextDouble() - 0.5) * 0.2, 
                0.1 + this.level.random.nextDouble() * 0.2, 
                (this.level.random.nextDouble() - 0.5) * 0.2);
        }
        
        // Дым неудачи
        for (int i = 0; i < 8; i++) {
            double x = pos.getX() + 0.5 + (this.level.random.nextDouble() - 0.5) * 0.6;
            double y = pos.getY() + 0.8;
            double z = pos.getZ() + 0.5 + (this.level.random.nextDouble() - 0.5) * 0.6;
            
            this.level.addParticle(ParticleTypes.SMOKE, x, y, z, 0, 0.15, 0);
        }
    }
    
    public static void tick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, BlessingTableBlockEntity entity) {
        if (level.isClientSide) {
            entity.bookAnimationTick(level, pos, state);

            // Спавн магических частиц каждые несколько тиков
            if (level.random.nextInt(3) == 0) {
                double x = pos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.8;
                double y = pos.getY() + 0.8;
                double z = pos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.8;
                
                // Эффект зачарования
                level.addParticle(ParticleTypes.ENCHANT, x, y, z, 0, 0.15, 0);
                
                // Если есть шаблон - больше эффектов
                if (!entity.getItem(0).isEmpty()) {
                    // Портал эффекты
                    level.addParticle(ParticleTypes.PORTAL, x, y, z, 
                        (level.random.nextDouble() - 0.5) * 0.15, 
                        0.08, 
                        (level.random.nextDouble() - 0.5) * 0.15);
                    
                    // Дополнительные эффекты зачарования
                    if (level.random.nextInt(2) == 0) {
                        level.addParticle(ParticleTypes.ENCHANT, 
                            pos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.6,
                            pos.getY() + 0.9,
                            pos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.6,
                            0, 0.2, 0);
                    }
                }
            }
        }
    }
    
    private void bookAnimationTick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state) {
        this.oOpen = this.open;
        this.oRot = this.rot;
        Player player = level.getNearestPlayer((double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, 3.0D, false);
        if (player != null) {
            double d0 = player.getX() - ((double)pos.getX() + 0.5D);
            double d1 = player.getZ() - ((double)pos.getZ() + 0.5D);
            this.tRot = (float)net.minecraft.util.Mth.atan2(d1, d0);
            this.open += 0.1F;
            if (this.open < 0.5F || level.random.nextInt(40) == 0) {
                float f1 = this.flipT;

                do {
                    this.flipT += (float)(level.random.nextInt(4) - level.random.nextInt(4));
                } while(f1 == this.flipT);
            }
        } else {
            this.tRot += 0.02F;
            this.open -= 0.1F;
        }

        while(this.rot >= (float)Math.PI) {
            this.rot -= ((float)Math.PI * 2F);
        }

        while(this.rot < -(float)Math.PI) {
            this.rot += ((float)Math.PI * 2F);
        }

        while(this.tRot >= (float)Math.PI) {
            this.tRot -= ((float)Math.PI * 2F);
        }

        while(this.tRot < -(float)Math.PI) {
            this.tRot += ((float)Math.PI * 2F);
        }

        float f2;
        for(f2 = this.tRot - this.rot; f2 >= (float)Math.PI; f2 -= ((float)Math.PI * 2F)) {
        }

        while(f2 < -(float)Math.PI) {
            f2 += ((float)Math.PI * 2F);
        }

        this.rot += f2 * 0.4F;
        this.open = net.minecraft.util.Mth.clamp(this.open, 0.0F, 1.0F);
        ++this.time;
        this.oFlip = this.flip;
        float f = (this.flipT - this.flip) * 0.4F;
        float f3 = 0.2F;
        f = net.minecraft.util.Mth.clamp(f, -0.2F, 0.2F);
        this.flipA += (f - this.flipA) * 0.9F;
        this.flip += this.flipA;
    }
}
