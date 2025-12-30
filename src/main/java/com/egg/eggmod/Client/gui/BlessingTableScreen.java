// BlessingTableScreen.java
package com.egg.eggmod.Client.gui;

import com.egg.eggmod.block.menu.BlessingTableMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlessingTableScreen extends AbstractContainerScreen<BlessingTableMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("eggaddons", "textures/gui/blessing_table.png");

    public BlessingTableScreen(BlessingTableMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        
        // Размер окна на экране (логические пиксели)
        this.imageWidth = 176; 
        this.imageHeight = 230; // Чуть больше, чтобы всё влезло

        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        // Метка инвентаря над нижним блоком
        this.inventoryLabelY = 136; 
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        int x = this.leftPos;
        int y = this.topPos;

        // ВАЖНО: Рисуем текстуру 1024x1024, сжимая её в прямоугольник 176x230
        // blit(texture, x, y, width, height, u, v, uWidth, vHeight, textureWidth, textureHeight)
        
        // u=0, v=0 - начало текстуры
        // uWidth, vHeight - сколько брать от текстуры (берем всё - 1024? или часть?)
        // Если у тебя на картинке ТОЛЬКО интерфейс и ничего лишнего по бокам, то берем всё.
        // Если там есть пустота, нужно подрезать.
        // Предположим, что твоя картинка целиком содержит интерфейс.
        
        graphics.blit(TEXTURE, x, y, this.imageWidth, this.imageHeight, 0, 0, 1024, 1024, 1024, 1024);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
