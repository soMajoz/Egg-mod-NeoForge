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

    private int craftAnimTicks = 0;
    private boolean crafting = false;

    public BlessingTableScreen(BlessingTableMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;

        // временно — значения по умолчанию, их скорректируем в init()
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = this.imageHeight - 96 + 2;
    }

    @Override
    protected void init() {
        super.init();

        // font уже не null, можно центрировать заголовок
        this.titleLabelX = this.imageWidth / 2 - this.font.width(this.title) / 2;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = this.imageHeight - 96 + 2;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        if (crafting && craftAnimTicks > 0) {
            float phase = craftAnimTicks / 20.0F;
            int alpha = (int) (Math.sin(phase * (float) Math.PI) * 120);
            if (alpha > 0) {
                int cx = x + 80;
                int cy = y + 35;
                int r = 10;
                int color = (alpha << 24) | 0x00FFFF;
                graphics.fill(cx - r, cy - r, cx + r, cy + r, color);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
        graphics.drawString(this.font, this.playerInventoryTitle,
                this.inventoryLabelX, this.inventoryLabelY, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (crafting && craftAnimTicks > 0) {
            craftAnimTicks--;
            if (craftAnimTicks == 0) {
                crafting = false;
            }
        }
    }

    public void startCraftAnimation() {
        this.crafting = true;
        this.craftAnimTicks = 20;
    }
}

