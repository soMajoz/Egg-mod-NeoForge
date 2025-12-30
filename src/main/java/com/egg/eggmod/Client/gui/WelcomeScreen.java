package com.egg.eggmod.Client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

/**
 * Экран приветствия, показываемый игроку при первом входе на сервер.
 */
@OnlyIn(Dist.CLIENT)
public class WelcomeScreen extends Screen {
    private static final int SCREEN_WIDTH = 450;
    private static final int SCREEN_HEIGHT = 320;
    private static final int TEXT_COLOR = 0xFFFFFF;
    private static final int LINES_PER_PAGE = 18; // Количество строк на страницу

    // Текстура стрелок (та же, что в CodexScreen)
    private static final ResourceLocation BUTTONS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("eggaddons", "textures/gui/codex_pages.png");

    private List<List<Component>> pages; // Список страниц
    private int currentPage = 0;
    private PageButton nextButton;
    private PageButton prevButton;

    public WelcomeScreen() {
        super(Component.literal("Добро пожаловать!"));
        this.pages = createPages();
    }

    private List<List<Component>> createPages() {
        List<Component> allText = List.of(
                Component.literal("§6§l═══════════════════════════════"),
                Component.literal("§e§l   ДОБРО ПОЖАЛОВАТЬ НА СЕРВЕР!"),
                Component.literal("§6§l═══════════════════════════════"),
                Component.empty(),
                Component.literal("§b§l📖 О сервере:"),
                Component.literal("§7Уникальный сервер с расширенной RPG"),
                Component.literal("§7системой, экономикой, защитой"),
                Component.literal("§7территории и многим другим!"),
                Component.empty(),
                Component.literal("§a§l⚔️ RPG Система:"),
                Component.literal("§7• §eGlobal XP §7- глобальный уровень"),
                Component.literal("§7• §bНавыки: §7Майнинг, Бой, Рыбалка,"),
                Component.literal("§7  Фермерство, Торговля"),
                Component.literal("§7• §cБестиарий §7- отслеживание убитых"),
                Component.literal("§7  мобов с бонусами"),
                Component.literal("§7• §dПервая кровь §7- награды за"),
                Component.literal("§7  первое убийство моба"),
                Component.literal("§7• §6Двойной дроп §7от навыков"),
                Component.empty(),
                Component.literal("§e§l🏠 Система приватов:"),
                Component.literal("§7• §a/region claim §7- создать приват"),
                Component.literal("§7  (WorldEdit)"),
                Component.literal("§7• §a/region add/remove §7- управление"),
                Component.literal("§7  доступом"),
                Component.literal("§7• §a/region list §7- список ваших"),
                Component.literal("§7  приватов"),
                Component.empty(),
                Component.literal("§d§l💰 Экономика:"),
                Component.literal("§7• §fЖелезные/Золотые монеты §7и"),
                Component.literal("§7  §5Event Coins"),
                Component.literal("§7• §aАдминские магазины §7и"),
                Component.literal("§7  §eмагазины игроков"),
                Component.literal("§7• §bТорговые дома §7- создание"),
                Component.literal("§7  собственных магазинов"),
                Component.literal("§7• §6Навык Торговли §7- больше слотов"),
                Component.empty(),
                Component.literal("§c§l🔒 Измерения:"),
                Component.literal("§7• §4Нижний мир §7заблокирован на"),
                Component.literal("§7  §c7 дней"),
                Component.literal("§7• §5Край §7заблокирован на §d14 дней"),
                Component.literal("§7• §eГраницы мира §7расширяются на"),
                Component.literal("§7  §a500 блоков за каждого нового"),
                Component.literal("§7  игрока"),
                Component.empty(),
                Component.literal("§b§l✨ Уникальные предметы:"),
                Component.literal("§7• §eКодекс Сервера §7- информация"),
                Component.literal("§7• §dTrue Totem §7- улучшенный тотем"),
                Component.literal("§7• §bПосохи §7- управление временем"),
                Component.literal("§7• §6Молот Мьёльнир §7- мощное оружие"),
                Component.literal("§7• §fBlessing Table §7- специальный блок"),
                Component.empty(),
                Component.literal("§a§l💡 Полезные команды:"),
                Component.literal("§7• Нажмите §eH §7для меню прогрессии"),
                Component.literal("§7• §e/egg §7- управление RPG системой"),
                Component.literal("§7• §e/msg <игрок> §7- приватные"),
                Component.literal("§7  сообщения"),
                Component.literal("§7• §e/egg advancements §7- настройка"),
                Component.literal("§7  уведомлений"),
                Component.empty(),
                Component.literal("§6§l═══════════════════════════════")
        );

        // Разбиваем на страницы
        List<List<Component>> pagesList = new ArrayList<>();
        for (int i = 0; i < allText.size(); i += LINES_PER_PAGE) {
            int end = Math.min(i + LINES_PER_PAGE, allText.size());
            pagesList.add(new ArrayList<>(allText.subList(i, end)));
        }
        return pagesList;
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int startX = centerX - SCREEN_WIDTH / 2;
        int startY = centerY - SCREEN_HEIGHT / 2;

        // Кнопка "вперёд" (правая)
        this.nextButton = new PageButton(
                startX + SCREEN_WIDTH - 40,
                startY + SCREEN_HEIGHT - 30,
                true,
                b -> pageForward()
        );

        // Кнопка "назад" (левая)
        this.prevButton = new PageButton(
                startX + 15,
                startY + SCREEN_HEIGHT - 30,
                false,
                b -> pageBack()
        );

        // Добавляем для обработки кликов / наведения
        this.addRenderableWidget(this.nextButton);
        this.addRenderableWidget(this.prevButton);

        updateButtonVisibility();
    }

    private void pageForward() {
        if (currentPage < pages.size() - 1) {
            currentPage++;
        }
        updateButtonVisibility();
    }

    private void pageBack() {
        if (currentPage > 0) {
            currentPage--;
        }
        updateButtonVisibility();
    }

    private void updateButtonVisibility() {
        this.prevButton.visible = currentPage > 0;
        this.nextButton.visible = currentPage < pages.size() - 1;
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

        // Рисуем текст текущей страницы
        if (currentPage < pages.size()) {
            List<Component> currentPageText = pages.get(currentPage);
            int textY = startY + 20;
            for (Component line : currentPageText) {
                int textX = centerX - this.font.width(line) / 2;
                graphics.drawString(this.font, line, textX, textY, TEXT_COLOR, false);
                textY += this.font.lineHeight + 2;
            }
        }

        // Рисуем номер страницы
        if (pages.size() > 1) {
            String pageInfo = (currentPage + 1) + " / " + pages.size();
            int pageInfoX = centerX - this.font.width(pageInfo) / 2;
            graphics.drawString(this.font, pageInfo, pageInfoX, startY + SCREEN_HEIGHT - 15, 0xAAAAAA, false);
        }

        // Рисуем кнопки вручную (без super.render)
        this.prevButton.render(graphics, mouseX, mouseY, partialTick);
        this.nextButton.render(graphics, mouseX, mouseY, partialTick);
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

    /**
     * Кнопка со своей текстурой стрелки (та же реализация, что в CodexScreen).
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

