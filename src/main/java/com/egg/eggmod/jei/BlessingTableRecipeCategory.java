package com.egg.eggmod.jei;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.block.ModBlocks;
import com.egg.eggmod.block.menu.BlessingTableMenu;
import com.egg.eggmod.item.ModItems;
import com.egg.eggmod.recipe.BlessingRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class BlessingTableRecipeCategory implements IRecipeCategory<BlessingRecipe> {
    
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "blessing");
    
    // Текстура интерфейса блока (для левой части)
    private static final ResourceLocation GUI_TEXTURE = ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "textures/gui/blessing_table.png");
    // Текстура ванильного верстака (для стрелки и слота результата)
    private static final ResourceLocation CRAFTING_TABLE_GUI = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/container/crafting_table.png");
    
    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableStatic guiPart;
    private final IDrawableStatic arrow;
    private final IDrawableStatic resultSlotBackground;
    private final Component title;
    
    public BlessingTableRecipeCategory(IGuiHelper guiHelper) {
        // Создаем широкий фон (170x100) чтобы вместить пентаграмму, стрелку и результат
        this.background = guiHelper.createBlankDrawable(170, 100);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.BLESSING_TABLE.get()));
        
        // Часть интерфейса с пентаграммой (обрезаем из blessing_table.png)
        // Координаты обрезки: x=30, y=10, width=115, height=100 (захватываем слоты вокруг центра)
        this.guiPart = guiHelper.createDrawable(GUI_TEXTURE, 30, 10, 115, 100);
        
        // Ванильная стрелка
        this.arrow = guiHelper.createDrawable(CRAFTING_TABLE_GUI, 90, 35, 22, 15);
        
        // Ванильный слот для результата
        this.resultSlotBackground = guiHelper.createDrawable(CRAFTING_TABLE_GUI, 29, 16, 18, 18);
        
        this.title = Component.translatable("jei.category." + Eggaddons.MODID + ".blessing");
    }
    
    /**
     * Определяет уровень шаблона из ItemStack
     */
    private int getTemplateLevel(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id.equals(BlessingTableMenu.TEMPLATE_I)) return 1;
        if (id.equals(BlessingTableMenu.TEMPLATE_II)) return 2;
        if (id.equals(BlessingTableMenu.TEMPLATE_III)) return 3;
        if (id.equals(BlessingTableMenu.TEMPLATE_IV)) return 4;
        // Проверяем custom_sample_5
        if (id.equals(ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "custom_sample_5"))) return 5;
        return 0;
    }
    
    /**
     * Получает шаблон на уровень ниже указанного
     */
    private ItemStack getTemplateOneLevelBelow(int resultLevel) {
        int templateLevel = resultLevel - 1;
        return switch (templateLevel) {
            case 1 -> new ItemStack(ModItems.CUSTOM_SAMPLE.get());
            case 2 -> new ItemStack(ModItems.CUSTOM_SAMPLE_2.get());
            case 3 -> new ItemStack(ModItems.CUSTOM_SAMPLE_3.get());
            case 4 -> new ItemStack(ModItems.CUSTOM_SAMPLE_4.get());
            default -> ItemStack.EMPTY;
        };
    }
    
    @Override
    public RecipeType<BlessingRecipe> getRecipeType() {
        return BlessingTableJEIPlugin.BLESSING_RECIPE_TYPE;
    }
    
    @Override
    public Component getTitle() {
        return title;
    }
    
    @Override
    @SuppressWarnings("removal")
    public IDrawable getBackground() {
        return background;
    }
    
    @Override
    public IDrawable getIcon() {
        return icon;
    }
    
    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BlessingRecipe recipe, IFocusGroup focuses) {
        var ingredients = recipe.getIngredients();
        if (ingredients.isEmpty()) return;
        
        RegistryAccess registryAccess;
        if (Minecraft.getInstance().level != null) {
            registryAccess = Minecraft.getInstance().level.registryAccess();
        } else {
            registryAccess = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        }
        var result = recipe.getResultItem(registryAccess);
        
        int resultLevel = getTemplateLevel(result);
        ItemStack centerTemplate = getTemplateOneLevelBelow(resultLevel);
        
        // Смещения для перевода координат GUI в координаты JEI
        // GUI Crop начинается с (30, 10). Значит offset X = -30, Y = -10.
        int offX = -30;
        int offY = -10;
        
        // 1. Центральный слот (Slot 0): x=80, y=61
        if (!centerTemplate.isEmpty()) {
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.INPUT, 80 + offX + 1, 61 + offY + 1)
                    .addItemStack(centerTemplate);
        }
        
        // 2. Ингредиенты вокруг (Slots 1-5 в порядке как в меню)
        // Slot 1 (Top): 81, 19
        // Slot 2 (TopRight): 124, 40
        // Slot 3 (BottomRight): 124, 82
        // Slot 4 (BottomLeft): 38, 82
        // Slot 5 (TopLeft): 38, 40
        
        int[] slotX = {80, 123, 123, 37, 37};
        int[] slotY = {18, 39, 81, 81, 39};
        
        int ingredientIndex = 1; // 0-й ингредиент это центр (если есть в рецепте?), но в BlessingRecipe ingredients это список ингредиентов кроме центра?
        // В BlessingRecipe ingredients - это список из слотов 1-5.
        // Центр проверяется отдельно по уровню.
        
        for (int i = 0; i < 5 && i < ingredients.size(); i++) {
             // +1 к координатам для содержимого слота (так как фон слота 18x18, а item 16x16 рисуется с отступом 1)
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.INPUT, slotX[i] + offX + 1, slotY[i] + offY + 1)
                    .addIngredients(ingredients.get(i));
        }
        
        // 3. Результат
        // Рисуем справа от части GUI. GUI part width = 115.
        // Стрелка будет на 120. Слот результата на 148.
        if (!result.isEmpty()) {
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, 148 + 1, 41 + 1)
                    .addItemStack(result);
        }
    }
    
    @Override
    public void draw(BlessingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        // Рисуем часть интерфейса с пентаграммой слева
        guiPart.draw(guiGraphics, 0, 0);
        
        // Рисуем стрелку справа от интерфейса
        // Центрируем по вертикали относительно центра пентаграммы (y=51)
        // Стрелка на y=43 (51 - 15/2 = 43.5)
        arrow.draw(guiGraphics, 120, 43);
        
        // Рисуем слот результата
        resultSlotBackground.draw(guiGraphics, 148, 41);
        
        // Отображаем шанс успеха
        String chanceText = String.format("%.0f%%", recipe.getBaseChance() * 100);
        int textX = 170 - Minecraft.getInstance().font.width(chanceText) - 2;
        int textColor = recipe.getBaseChance() <= 0.5f ? 0xAA0000 : 0x00AA00;
        
        guiGraphics.drawString(
                Minecraft.getInstance().font,
                Component.literal(chanceText),
                textX,
                90,
                textColor,
                false
        );
    }
}

