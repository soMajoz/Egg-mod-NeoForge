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
                // --- СТРАНИЦА 1: ПРИВЕТСТВИЕ ---
                Component.literal("§6§l═══════════════════════════════"),
                Component.literal("§e§l   ДОБРО ПОЖАЛОВАТЬ НА СЕРВЕР!"),
                Component.literal("§6§l═══════════════════════════════"),
                Component.empty(),
                Component.literal("§b§l📖 О сервере:"),
                Component.literal("§7Это уникальный сервер с глубокой"),
                Component.literal("§7RPG системой, развитой экономикой"),
                Component.literal("§7и множеством новых механик."),
                Component.empty(),
                Component.literal("§a§lОсновные особенности:"),
                Component.literal("§7• §eRPG система прокачки"),
                Component.literal("§7• §6Система приватов и защиты"),
                Component.literal("§7• §dЭкономика и магазины"),
                Component.literal("§7• §bОграничения зачарований"),
                Component.literal("§7• §cУсложненное выживание"),
                Component.empty(),
                Component.literal("§eИспользуйте кнопки снизу для"),
                Component.literal("§eнавигации по гайду ->"),

                // --- СТРАНИЦА 2: RPG СИСТЕМА ---
                Component.literal("§a§l⚔️ RPG Система Прогрессии:"),
                Component.empty(),
                Component.literal("§e§lГлобальный уровень (Egg Level):"),
                Component.literal("§7Каждый уровень требует §a100 XP§7."),
                Component.literal("§7Влияет на доступ к контенту."),
                Component.empty(),
                Component.literal("§b§lНавыки (макс. 50 уровень):"),
                Component.literal("§7• §aМайнинг §7- опыт за добычу киркой,"),
                Component.literal("§7  бонус скорости §a+1% за уровень"),
                Component.literal("§7• §cБой §7- опыт за убийство мобов"),
                Component.literal("§7• §bРыбалка §7- опыт за улов,"),
                Component.literal("§7  шанс сокровищ §b1% за уровень"),
                Component.literal("§7• §eФермерство §7- опыт за урожай,"),
                Component.literal("§7  бонусный дроп до §e25%"),
                Component.empty(),
                Component.literal("§d§lБестиарий:"),
                Component.literal("§7Отслеживание убийств мобов."),
                Component.literal("§7Бонус к дропу: §d+1% за 5 уровней"),

                // --- СТРАНИЦА 3: ЗАЧАРОВАНИЯ И ЛУТ ---
                Component.literal("§5§l✨ Зачарования и Лут:"),
                Component.empty(),
                Component.literal("§c§lОграничения зачарований:"),
                Component.literal("§7• Sharpness, Efficiency, Power"),
                Component.literal("§7  ограничены до §c3 уровня"),
                Component.literal("§7• Silk Touch, Infinity, Mending"),
                Component.literal("§7  §cполностью запрещены"),
                Component.literal("§7• Наковальня: запрет склеивания"),
                Component.literal("§7  уровней выше лимита"),
                Component.empty(),
                Component.literal("§6§lМодификации лута:"),
                Component.literal("§7• Шаблоны в сундуках §6(4% шанс)"),
                Component.literal("§7• Тотем эвокера §6(25% шанс)"),
                Component.literal("§7• Бестиарий бонус к дропу"),

                // --- СТРАНИЦА 4: ЭКОНОМИКА ---
                Component.literal("§d§l💰 Экономика и Магазины:"),
                Component.empty(),
                Component.literal("§6§lВалюта:"),
                Component.literal("§7• §fЖелезные монеты §7(базовая)"),
                Component.literal("§7• §eЗолотые монеты §7(ценная)"),
                Component.literal("§7• §5Event Coins §7(редкая)"),
                Component.empty(),
                Component.literal("§b§lМагазины:"),
                Component.literal("§7• §aАдминшоп §7- централизованный"),
                Component.literal("§7  магазин с товарами"),
                Component.literal("§7• §eИгровые магазины §7- создайте"),
                Component.literal("§7  свой магазин в привате!"),
                Component.literal("§7• Прокачивайте §6Торговлю§7 для"),
                Component.literal("§7  большего количества слотов"),
                Component.empty(),
                Component.literal("§7Команды: §e/shop §7или §e/egg shop"),

                // --- СТРАНИЦА 5: МИР И ПРИВАТЫ ---
                Component.literal("§2§l🌍 Мир и Территория:"),
                Component.empty(),
                Component.literal("§e§lГраницы мира:"),
                Component.literal("§7Начальный размер: §a5000 блоков"),
                Component.literal("§7Расширяется на §a500 блоков"),
                Component.literal("§7за каждого нового игрока"),
                Component.empty(),
                Component.literal("§c§lБлокировка измерений:"),
                Component.literal("§7• §4Незер: §cзакрыт 3 дня"),
                Component.literal("§7• §5Край: §dзакрыт 7 дней"),
                Component.literal("§7Админы могут управлять через"),
                Component.literal("§7команду §e/dimensionlock"),
                Component.empty(),
                Component.literal("§a§lПриваты (Claims):"),
                Component.literal("§71. Выделите топориком: §e//wand"),
                Component.literal("§72. Создать: §b/region claim <имя>"),
                Component.literal("§73. Добавить друга:"),
                Component.literal("§7   §b/region addmember <имя> <ник>"),

                // --- СТРАНИЦА 6: ПРЕДМЕТЫ И БЛОКИ ---
                Component.literal("§5§l✨ Новые Предметы:"),
                Component.empty(),
                Component.literal("§bПосохи:"),
                Component.literal("§7• §eTime Staff §7- управление временем"),
                Component.literal("§7• §bWeather Staff §7- управление погодой"),
                Component.empty(),
                Component.literal("§cОружие и защита:"),
                Component.literal("§7• §6Custom Mace §7- кастомная булава"),
                Component.literal("§7• §dTrue Totem §7- мощный тотем"),
                Component.empty(),
                Component.literal("§7• §fBlessing Table §7- стол благословений"),
                Component.literal("§7• §8Low Grade Ores §7- бедные руды"),
                Component.literal("§7• §3Super Alloy §7- редкий сплав"),
                Component.literal("§7• §5Netherite Sample §7- образец"),
                Component.empty(),
                Component.literal("§7Изучайте крафты в §eJEI§7!"),

                // --- СТРАНИЦА 7: ЧАТ И КОМАНДЫ ---
                Component.literal("§b§l💬 Система Чата:"),
                Component.empty(),
                Component.literal("§e§lЛокальный чат:"),
                Component.literal("§7По умолчанию сообщения видны"),
                Component.literal("§7только в радиусе §a100 блоков"),
                Component.empty(),
                Component.literal("§6§lГлобальный чат:"),
                Component.literal("§7Используйте префикс §e!§7 перед"),
                Component.literal("§7сообщением для всех игроков"),
                Component.empty(),
                Component.literal("§d§lПриватные сообщения:"),
                Component.literal("§7• §e/msg <ник> <сообщение>"),
                Component.literal("§7• §e/r <сообщение> §7(ответ)"),
                Component.empty(),
                Component.literal("§7В чате отображается время и"),
                Component.literal("§7уровень игрока в квадратных скобках"),

                // --- СТРАНИЦА 8: ПОЛЕЗНОЕ ---
                Component.literal("§a§l💡 Полезная информация:"),
                Component.empty(),
                Component.literal("§e§lКлавиши:"),
                Component.literal("§7• Нажмите §6[ H ] §7для открытия"),
                Component.literal("§7  меню прогрессии и статистики"),
                Component.empty(),
                Component.literal("§b§lОсновные команды:"),
                Component.literal("§7• §e/egg §7- главная команда мода"),
                Component.literal("§7• §e/eggadmin §7- админские команды"),
                Component.literal("§7• §e/shop §7- магазин"),
                Component.literal("§7• §e/region §7- приваты"),
                Component.empty(),
                Component.literal("§d§lКодекс:"),
                Component.literal("§7Вы получили §eКодекс Сервера§7."),
                Component.literal("§7Читайте его для подробностей!"),
                Component.empty(),
                Component.literal("§c§lПервая кровь:"),
                Component.literal("§7При первом убийстве каждого типа"),
                Component.literal("§7моба получайте награды!"),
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

            // Эффект наведения по альфе (увеличена видимость)
            float alpha = this.isHovered ? 1F : 0.7F;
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
