// BlessingTableScreen.java
package com.egg.eggmod.Client.gui;

import com.egg.eggmod.block.menu.BlessingTableMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class BlessingTableScreen extends AbstractContainerScreen<BlessingTableMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("eggaddons", "textures/gui/blessing_table.png");

    private int craftAnimTicks = 0;
    private boolean crafting = false;

    public BlessingTableScreen(BlessingTableMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        // кнопку крафта добавим чуть позже, когда появится логика рецептов
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        // простая «пульсация» при крафте: поверх центра рисуем светящийся круг
        if (crafting && craftAnimTicks > 0) {
            float phase = craftAnimTicks / 20.0F; // до 20 тиков
            int alpha = (int) (Math.sin(phase * Math.PI) * 120);
            if (alpha > 0) {
                graphics.fill(x + 80 - 8, y + 35 - 8, x + 80 + 8, y + 35 + 8,
                        (alpha << 24) | 0x00FFFF);
            }
        }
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
