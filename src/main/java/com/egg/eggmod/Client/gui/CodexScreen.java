package com.egg.eggmod.Client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.List;

/**
 * Экран книги с двумя страницами и своими кнопками перелистывания.
 */
@OnlyIn(Dist.CLIENT)
public class CodexScreen extends Screen {

    // Фон книги (твой PNG)
    private static final ResourceLocation BOOK_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("eggaddons", "textures/gui/codex_book.png");

    // Текстура стрелок 23x26 (две стрелки по 23x13)
    private static final ResourceLocation BUTTONS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("eggaddons", "textures/gui/codex_pages.png");

    // Размер книги на экране (как ты уже использовал)
    private static final int BOOK_WIDTH = 253;
    private static final int BOOK_HEIGHT = 138;

    // Параметры текста
    private static final int PAGE_TEXT_WIDTH = 100; // ширина колонки текста
    private static final int LINES_PER_PAGE = 12;   // строк на страницу

    private List<FormattedCharSequence> allLines;
    private int currentPage = 0;

    private PageButton nextButton;
    private PageButton prevButton;

    public CodexScreen(Component title, List<FormattedCharSequence> lines) {
        super(title);
        this.allLines = lines;
    }

    // Удобный конструктор с обычной строкой
    public CodexScreen(String rawText) {
        super(Component.translatable("gui.eggaddons.codex.title"));
        this.allLines = null; // разобьём в init()
        this.rawText = rawText;
    }

    private String rawText;

    @Override
    protected void init() {
        super.init();

        // Если передали просто String — разбиваем сейчас
        if (allLines == null) {
            this.allLines = this.font.split(Component.literal(rawText), PAGE_TEXT_WIDTH);
        }

        int x = (this.width - BOOK_WIDTH) / 2;
        int y = (this.height - BOOK_HEIGHT) / 2;

        // Кнопка "вперёд" (правая)
        this.nextButton = new PageButton(
                x + BOOK_WIDTH - 40, // X
                y + 110,             // Y
                true,                // isForward
                b -> pageForward()
        );

        // Кнопка "назад" (левая)
        this.prevButton = new PageButton(
                x + 15,
                y + 110,
                false,
                b -> pageBack()
        );

        // Добавляем для обработки кликов / наведения
        this.addRenderableWidget(this.nextButton);
        this.addRenderableWidget(this.prevButton);

        updateButtonVisibility();
    }

    private void pageForward() {
        if ((currentPage + 2) * LINES_PER_PAGE < allLines.size()) {
            currentPage += 2;
        }
        updateButtonVisibility();
    }

    private void pageBack() {
        if (currentPage > 0) {
            currentPage -= 2;
        }
        updateButtonVisibility();
    }

    private void updateButtonVisibility() {
        // Включаем/выключаем кнопки по наличию текста
        this.prevButton.visible = currentPage > 0;
        this.nextButton.visible = (currentPage + 2) * LINES_PER_PAGE < allLines.size();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // НЕ вызываем super.render() и renderBackground(), чтобы не было серого размытого фона

        int x = (this.width - BOOK_WIDTH) / 2;
        int y = (this.height - BOOK_HEIGHT) / 2;

        // Сброс цвета
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        // 1. Фон книги
        graphics.blit(
                BOOK_TEXTURE,
                x, y,
                BOOK_WIDTH, BOOK_HEIGHT,
                0, 0,
                2529, 1384,
                2529, 1384
        );

        // 2. Текст
        drawPage(graphics, currentPage, x + 18, y + 10);
        drawPage(graphics, currentPage + 1, x + BOOK_WIDTH / 2 + 14, y + 10);

        // 3. Кнопки (рисуем вручную, без super.render)
        this.prevButton.render(graphics, mouseX, mouseY, partialTick);
        this.nextButton.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawPage(GuiGraphics graphics, int pageIndex, int startX, int startY) {
        int startLine = pageIndex * LINES_PER_PAGE;
        if (startLine >= allLines.size()) return;

        int endLine = Math.min(startLine + LINES_PER_PAGE, allLines.size());
        for (int i = startLine; i < endLine; i++) {
            FormattedCharSequence line = allLines.get(i);
            graphics.drawString(this.font, line, startX, startY + (i - startLine) * this.font.lineHeight, 0xFF000000, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /**
     * Кнопка со своей текстурой стрелки.
     */
    public static class PageButton extends Button {
        private final boolean isForward;

        public PageButton(int x, int y, boolean isForward, OnPress onPress) {
            super(x, y, 23, 13, Component.empty(), onPress, DEFAULT_NARRATION);
            this.isForward = isForward;
        }

        @Override
        public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            if (!this.visible) return;

            // Сброс шейдера и включение альфа‑смешивания
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            // Выбираем половину текстуры: верх – ">", низ – "<"
            int u = 0;
            int v = this.isForward ? 0 : 13;

            // Небольшой эффект наведения по альфе
            float alpha = this.isHovered ? 1F : 0.2F;
            graphics.setColor(1F, 1F, 1F, alpha);

            // Размер файла 23x26 (две стрелки по 23x13)
            graphics.blit(
                    BUTTONS_TEXTURE,
                    this.getX(), this.getY(),
                    u, v,
                    23, 13,
                    23, 26
            );

            // Возвращаем цвет
            graphics.setColor(1F, 1F, 1F, 1F);
        }
    }
}
