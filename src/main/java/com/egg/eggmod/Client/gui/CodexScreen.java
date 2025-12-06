package com.egg.eggmod.Client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class CodexScreen extends Screen {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("eggaddons", "textures/gui/codex_gui2.png");

    public CodexScreen() {
        super(Component.literal("Egg Codex"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        // 1. Задаем размер, который мы ХОТИМ видеть на экране
        // Например, книга будет занимать 250x137 пикселей (пропорционально оригиналу)
        // 2529 / 10 ≈ 253, 1384 / 10 ≈ 138
        int displayWidth = 253;
        int displayHeight = 138;

        // 2. Вычисляем координаты центра
        int x = (this.width - displayWidth) / 2;
        int y = (this.height - displayHeight) / 2;

        // 3. Используем blit с полным набором параметров
        // graphics.blit(texture, x, y, widthOnScreen, heightOnScreen, u, v, regionWidth, regionHeight, textureFileWidth, textureFileHeight)

        graphics.blit(
                TEXTURE,
                x, y,                 // Координаты на экране
                displayWidth,         // Ширина на экране
                displayHeight,        // Высота на экране
                0, 0,                 // U, V (начало вырезания с 0,0)
                2529, 1384,           // Сколько пикселей ВЗЯТЬ из картинки (всю картинку)
                2529, 1384            // Реальный размер файла текстуры
        );

        // Текст рисуем поверх
        graphics.drawCenteredString(font, "Codex", this.width / 2, y + 10, 0xFFFFFF);
    }


    @Override
    public boolean isPauseScreen() {
        return false; // Игра не паузится
    }
}
