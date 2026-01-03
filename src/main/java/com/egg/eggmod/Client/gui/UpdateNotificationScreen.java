package com.egg.eggmod.Client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Экран уведомления об обновлении мода.
 */
@OnlyIn(Dist.CLIENT)
public class UpdateNotificationScreen extends Screen {
    private static final int SCREEN_WIDTH = 400;
    private static final int SCREEN_HEIGHT = 200;
    private static final int TEXT_COLOR = 0xFFFFFF;
    private static final int TITLE_COLOR = 0xFFD700; // Золотой цвет
    
    private final String currentVersion;
    private final String latestVersion;

    public UpdateNotificationScreen(String currentVersion, String latestVersion) {
        super(Component.literal("Обновление мода"));
        this.currentVersion = currentVersion;
        this.latestVersion = latestVersion;
    }

    @Override
    protected void init() {
        super.init();
        
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int startY = centerY - SCREEN_HEIGHT / 2;

        // Кнопка "Закрыть"
        this.addRenderableWidget(Button.builder(
                Component.literal("Закрыть"),
                button -> this.onClose()
        ).bounds(centerX - 50, startY + SCREEN_HEIGHT - 40, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // НЕ вызываем super.render() и renderBackground(), чтобы не было серого размытого фона
        
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int startX = centerX - SCREEN_WIDTH / 2;
        int startY = centerY - SCREEN_HEIGHT / 2;

        // Сброс цвета
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        // Рисуем фон окна
        renderRoundedBackground(graphics, startX, startY, SCREEN_WIDTH, SCREEN_HEIGHT, 0xCC000000);

        // Заголовок
        Component title = Component.literal("§6§lДоступно обновление!");
        int titleX = centerX - this.font.width(title) / 2;
        graphics.drawString(this.font, title, titleX, startY + 20, TITLE_COLOR, false);

        // Текст уведомления
        int textY = startY + 50;
        int lineHeight = this.font.lineHeight + 5;
        
        Component line1 = Component.literal("§7Новая версия мода доступна для загрузки.");
        graphics.drawString(this.font, line1, centerX - this.font.width(line1) / 2, textY, TEXT_COLOR, false);
        textY += lineHeight;
        
        Component line2 = Component.literal("§eТекущая версия: §f" + currentVersion);
        graphics.drawString(this.font, line2, centerX - this.font.width(line2) / 2, textY, TEXT_COLOR, false);
        textY += lineHeight;
        
        Component line3 = Component.literal("§aНовая версия: §f" + latestVersion);
        graphics.drawString(this.font, line3, centerX - this.font.width(line3) / 2, textY, TEXT_COLOR, false);
        textY += lineHeight + 5;
        
        Component line4 = Component.literal("§7Обновление будет загружено автоматически.");
        graphics.drawString(this.font, line4, centerX - this.font.width(line4) / 2, textY, TEXT_COLOR, false);
        textY += lineHeight;
        
        Component line5 = Component.literal("§7Перезапустите игру для применения изменений.");
        graphics.drawString(this.font, line5, centerX - this.font.width(line5) / 2, textY, TEXT_COLOR, false);

        // Рисуем кнопки
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderRoundedBackground(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        // Основной фон
        graphics.fill(x + 2, y + 2, x + w - 2, y + h - 2, color);
        
        // Скругленные углы (имитация)
        graphics.fill(x + 1, y + 2, x + 2, y + h - 2, color);
        graphics.fill(x + w - 2, y + 2, x + w - 1, y + h - 2, color);
        graphics.fill(x + 2, y + 1, x + w - 2, y + 2, color);
        graphics.fill(x + 2, y + h - 2, x + w - 2, y + h - 1, color);
        
        // Рамка
        renderHollowFrame(graphics, x, y, w, h, 0xFF555555);
    }

    private void renderHollowFrame(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        // Верхняя и нижняя линии
        graphics.fill(x + 2, y, x + w - 2, y + 1, color);
        graphics.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
        
        // Левая и правая линии
        graphics.fill(x, y + 2, x + 1, y + h - 2, color);
        graphics.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
        
        // Углы
        graphics.fill(x + 1, y + 1, x + 2, y + 2, color);
        graphics.fill(x + w - 2, y + 1, x + w - 1, y + 2, color);
        graphics.fill(x + 1, y + h - 2, x + 2, y + h - 1, color);
        graphics.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
    }

    @Override
    public boolean isPauseScreen() {
        return false; // Не останавливает игру
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // ESC закрывает экран
        if (keyCode == 256) { // ESC key
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}

