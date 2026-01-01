// BlessingTableScreen.java
package com.egg.eggmod.Client.gui;

import com.egg.eggmod.block.menu.BlessingTableMenu;
import com.egg.eggmod.recipe.BlessingRecipe;
import com.egg.eggmod.recipe.BlessingRecipeInput;
import com.egg.eggmod.recipe.ModRecipes;
import com.mojang.blaze3d.systems.RenderSystem;
import com.egg.eggmod.networking.blessing.PacketBlessingTableAction;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.Optional;

@OnlyIn(Dist.CLIENT)
public class BlessingTableScreen extends AbstractContainerScreen<BlessingTableMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("eggaddons", "textures/gui/blessing_table.png");
    
    private float cachedChance = -1f; // Кэш для шанса, -1 = не вычислен
    private int lastUpdateTick = -1; // Последний тик обновления

    public BlessingTableScreen(BlessingTableMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        
        // Текстура 256x256, но визуальная ширина контента 175
        this.imageWidth = 175;
        this.imageHeight = 256;

        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        // Метка инвентаря над сеткой
        this.inventoryLabelY = 130; 
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        int x = this.leftPos;
        int y = this.topPos;

        // Рисуем текстуру: используем первые 175 пикселей по ширине из текстуры 256x256
        graphics.blit(TEXTURE, x, y, this.imageWidth, this.imageHeight, 0, 0, 175, 256, 256, 256);
        
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) { // ЛКМ
            int x = this.leftPos;
            int y = this.topPos;
            
            // Кнопка "Глаз"
            // Координаты (примерные): x=79, y=88. Размер 18x12.
            int btnX = x + 70;
            int btnY = y + 111;
            int btnW = 35;
            int btnH = 14;
            
            System.out.println("Click at " + mouseX + "," + mouseY + ". Button rect: " + btnX + "," + btnY + " " + btnW + "x" + btnH);

            if (mouseX >= btnX && mouseX < btnX + btnW && mouseY >= btnY && mouseY < btnY + btnH) {
                System.out.println("Button Clicked! Sending packet...");
                // Просто отправляем пакет с позицией игрока - на сервере найдем стол через container
                net.minecraft.core.BlockPos playerPos = this.minecraft.player.blockPosition();
                PacketDistributor.sendToServer(new PacketBlessingTableAction(playerPos));
                System.out.println("CLIENT: Packet sent with player pos: " + playerPos);
                
                // Звуковой эффект клика
                this.minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private float calculateSuccessChance() {
        if (this.minecraft == null || this.minecraft.level == null) {
            return 0f;
        }
        
        // Кэшируем результат на 1 тик, чтобы не вычислять каждый кадр
        int currentTick = this.minecraft.player != null ? this.minecraft.player.tickCount : 0;
        if (cachedChance >= 0f && lastUpdateTick == currentTick) {
            return cachedChance;
        }
        
        try {
            BlessingRecipeInput input = new BlessingRecipeInput(this.menu.getContainer());
            
            // Получаем тип рецепта из реестра напрямую (безопаснее на клиенте)
            RecipeType<?> recipeTypeRaw = 
                    this.minecraft.level.registryAccess()
                            .registryOrThrow(Registries.RECIPE_TYPE)
                            .get(ResourceLocation.fromNamespaceAndPath("eggaddons", "blessing"));
            
            if (recipeTypeRaw == null) {
                cachedChance = 0f;
                lastUpdateTick = currentTick;
                return 0f;
            }
            
            @SuppressWarnings("unchecked")
            RecipeType<BlessingRecipe> recipeType = (RecipeType<BlessingRecipe>) recipeTypeRaw;
            
            Optional<RecipeHolder<BlessingRecipe>> recipeOptional = this.minecraft.level.getRecipeManager()
                    .getRecipeFor(recipeType, input, this.minecraft.level);
            
            if (recipeOptional.isEmpty()) {
                cachedChance = 0f;
                lastUpdateTick = currentTick;
                return 0f;
            }
            
            BlessingRecipe recipe = recipeOptional.get().value();
            float chance = recipe.getBaseChance();
            
            // Добавляем бонус удачи из слота 6
            ItemStack luckStack = this.menu.getContainer().getItem(6);
            if (!luckStack.isEmpty()) {
                for (BlessingRecipe.LuckModifier modifier : recipe.getLuckModifiers()) {
                    if (modifier.item().test(luckStack)) {
                        chance += modifier.bonus();
                        break;
                    }
                }
            }
            
            cachedChance = Math.min(chance, 1.0f);
            lastUpdateTick = currentTick;
            return cachedChance;
        } catch (Exception e) {
            cachedChance = 0f;
            lastUpdateTick = currentTick;
            return 0f;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        
        // Отрисовка "замочков" на недоступных слотах
        ItemStack template = this.menu.getSlot(0).getItem();
        if (!template.isEmpty()) {
            int limit = this.menu.getAllowedItemCount();
            int used = this.menu.getUsedSlotsCount();
            
            // Если достигнут лимит, блокируем оставшиеся пустые слоты
            if (used >= limit) {
                // Проходим по слотам 1-5
                for (int i = 1; i <= 5; i++) {
                    net.minecraft.world.inventory.Slot slot = this.menu.getSlot(i);
                    // Блокируем, только если слот пуст
                    if (!slot.hasItem()) {
                        int sx = this.leftPos + slot.x;
                        int sy = this.topPos + slot.y;
                        
                        RenderSystem.enableBlend();
                        // Затемнение (черный полупрозрачный)
                        graphics.fill(sx, sy, sx + 16, sy + 16, 0xA0000000);
                        
                        // Красный замочек (условный рисунок кодом)
                        // Центр 8,8
                        int cx = sx + 8;
                        int cy = sy + 8;
                        
                        // Тело замка (красный прямоугольник)
                        graphics.fill(cx - 3, cy - 1, cx + 3, cy + 4, 0xFFFF0000);
                        // Дужка замка (красная линия сверху)
                        graphics.fill(cx - 2, cy - 3, cx + 2, cy - 1, 0xFFFF0000); // Верхняя часть
                        graphics.fill(cx - 2, cy - 3, cx - 1, cy - 1, 0xFFFF0000); // Левая ножка дужки
                        graphics.fill(cx + 1, cy - 3, cx + 2, cy - 1, 0xFFFF0000); // Правая ножка дужки
                        
                        RenderSystem.disableBlend();
                    }
                }
            }
        }
        
        int x = this.leftPos;
        int y = this.topPos;
        int btnX = x + 70;
        int btnY = y + 111;
        int btnW = 35;
        int btnH = 14;
        
        // Отображаем шанс успеха на 8 пикселей выше кнопки (чуть ниже, чем было)
        float chance = calculateSuccessChance();
        if (chance > 0f) {
            String chanceText = String.format("%.0f%%", chance * 100f);
            int textX = btnX + (btnW / 2) - (this.font.width(chanceText) / 2) + 2; // Центрируем текст
            int textY = btnY - 4 - this.font.lineHeight; // На 8 пикселей выше кнопки (было 10)
            
            // Цвет: тёмно-красный если <= 50%, тёмно-зелёный если > 50%
            int textColor = chance <= 0.5f ? 0xAA0000 : 0x00AA00;
            
            // Рисуем текст
            graphics.drawString(this.font, chanceText, textX, textY, textColor, false);
        }
        
        // Tooltip для кнопки
        if (mouseX >= btnX && mouseX < btnX + btnW && mouseY >= btnY && mouseY < btnY + btnH) {
            graphics.renderTooltip(this.font, Component.translatable("gui.eggaddons.blessing_table.craft"), (int)mouseX, (int)mouseY);
        }
    }
}
