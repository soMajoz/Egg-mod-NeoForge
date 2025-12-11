package com.egg.eggmod.Client.gui;

import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.*;

public class EggMenuScreen extends Screen {

    private static final int MENU_WIDTH = 220;
    private static final int MENU_HEIGHT = 180;

    private int currentTab = 0; // 0=Profile, 1=Skills, 2=Bestiary
    private Button btnProfile;
    private Button btnSkills;
    private Button btnBestiary;

    private String selectedMobId = null;
    private String selectedSkillId = null;

    // Пагинация
    private int selectedSkillPage = 0;
    private int bestiaryPage = 0; // Новая страница для списка мобов

    public EggMenuScreen() {
        super(Component.literal("Egg Menu"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        if (centerX % 2 != 0) centerX--;
        if (centerY % 2 != 0) centerY--;

        int startX = centerX - (MENU_WIDTH / 2);
        int startY = centerY - (MENU_HEIGHT / 2);

        this.btnProfile = this.addRenderableWidget(Button.builder(Component.literal("Профиль"), b -> {
            this.currentTab = 0; resetSelections(); updateButtonStates();
        }).bounds(startX, startY - 22, 70, 20).build());

        this.btnSkills = this.addRenderableWidget(Button.builder(Component.literal("Навыки"), b -> {
            this.currentTab = 1; resetSelections(); updateButtonStates();
        }).bounds(startX + 75, startY - 22, 70, 20).build());

        this.btnBestiary = this.addRenderableWidget(Button.builder(Component.literal("Бестиарий"), b -> {
            this.currentTab = 2; resetSelections(); updateButtonStates();
        }).bounds(startX + 150, startY - 22, 70, 20).build());

        updateButtonStates();
    }

    private void resetSelections() {
        this.selectedMobId = null;
        this.selectedSkillId = null;
        this.selectedSkillPage = 0;
        this.bestiaryPage = 0;
    }

    private void updateButtonStates() {
        boolean inDetails = (selectedMobId != null || selectedSkillId != null);

        btnProfile.visible = !inDetails;
        btnSkills.visible = !inDetails;
        btnBestiary.visible = !inDetails;

        // 3. ФИКС: Делаем кнопку неактивной (серой), если вкладка выбрана
        if (!inDetails) {
            btnProfile.active = (currentTab != 0);
            btnSkills.active = (currentTab != 1);
            btnBestiary.active = (currentTab != 2);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x99000000);
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        if (centerX % 2 != 0) centerX--;
        if (centerY % 2 != 0) centerY--;
        int startX = centerX - (MENU_WIDTH / 2);
        int startY = centerY - (MENU_HEIGHT / 2);

        renderRoundedBackground(graphics, startX, startY, MENU_WIDTH, MENU_HEIGHT, 0xFF202020);

        switch (currentTab) {
            case 0 -> renderProfileTab(graphics, startX, startY, mouseX, mouseY);
            case 1 -> renderSkillsTab(graphics, startX, startY, mouseX, mouseY);
            case 2 -> renderBestiaryTab(graphics, startX, startY, mouseX, mouseY);
        }

        if (this.btnProfile.visible) this.btnProfile.render(graphics, mouseX, mouseY, partialTick);
        if (this.btnSkills.visible) this.btnSkills.render(graphics, mouseX, mouseY, partialTick);
        if (this.btnBestiary.visible) this.btnBestiary.render(graphics, mouseX, mouseY, partialTick);

        // Кнопка НАЗАД
        if (selectedMobId != null || selectedSkillId != null) {
            renderBackButton(graphics, startX + 10, startY + 10, mouseX, mouseY);
        }
    }

    private void renderBackButton(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        boolean hovered = isHovering(x, y, 20, 20, mouseX, mouseY);
        int color = hovered ? 0xFFFFAA00 : 0xFFFFFFFF;
        graphics.fill(x + 8, y + 8, x + 18, y + 12, color);
        graphics.fill(x + 4, y + 10, x + 8, y + 14, color);
        graphics.fill(x + 4, y + 6, x + 8, y + 10, color);
        if (hovered) graphics.renderTooltip(font, Component.literal("Назад"), mouseX, mouseY);
    }

    private PlayerProgression getProgression() {
        if (Minecraft.getInstance().player != null) {
            return Minecraft.getInstance().player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        }
        return new PlayerProgression();
    }

    // --- 0. ПРОФИЛЬ ---
    private void renderProfileTab(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        var p = getProgression();
        long xp = p.getEggXp();
        int currentLevel = ProgressionMath.getEggLevel(xp);

        // 4. ФИКС: Показываем "Текущий / До следующего"
        long currentLevelXp = ProgressionMath.getXpForEggLevel(currentLevel); // XP для старта этого уровня
        long nextLevelXp = ProgressionMath.getXpForEggLevel(currentLevel + 1); // XP для старта след.
        // Корректнее показывать сколько осталось до следующего
        // Но обычно в RPG пишут TotalXP или (Current - Prev) / (Next - Prev)
        // Сделаем просто Total / NextTotal для ясности

        graphics.drawCenteredString(font, "§6§lПРОФИЛЬ", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);
        graphics.fill(x + 10, y + 25, x + MENU_WIDTH - 10, y + 26, 0xFF555555);

        graphics.drawString(font, "Уровень: §e" + currentLevel, x + 15, y + 40, 0xFFFFFF, false);
        graphics.drawString(font, "XP: §7" + xp + " / " + nextLevelXp, x + 15, y + 55, 0xFFFFFF, false);

        int avatarX = x + MENU_WIDTH - 60;
        int avatarY = y + 40;
        renderHollowFrame(graphics, avatarX, avatarY, 40, 40, 0xFFFFFFFF);

        if (this.minecraft.player != null) {
            ItemStack headStack = new ItemStack(Items.PLAYER_HEAD);
            headStack.set(net.minecraft.core.component.DataComponents.PROFILE,
                    new ResolvableProfile(this.minecraft.player.getGameProfile()));

            graphics.pose().pushPose();
            graphics.pose().translate(avatarX + 4, avatarY + 4, 100);
            graphics.pose().scale(2.0f, 2.0f, 1.0f);
            graphics.renderItem(headStack, 0, 0);
            graphics.pose().popPose();
        }
    }

    // --- 1. НАВЫКИ ---
    private void renderSkillsTab(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        if (selectedSkillId != null) {
            renderSkillDetails(graphics, x, y, mouseX, mouseY);
            return;
        }

        graphics.drawCenteredString(font, "§b§lНАВЫКИ", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);
        var p = getProgression();
        Map<String, Long> skillsMap = p.getSkillXpMap();
        int slotY = y + 35;

        renderSkillRow(graphics, x + 10, slotY, Items.DIAMOND_PICKAXE, "mining", "Mining", "Скорость добычи", skillsMap, mouseX, mouseY);
        slotY += 40;
        renderSkillRow(graphics, x + 10, slotY, Items.NETHERITE_SWORD, "combat", "Combat", "Шанс дропа", skillsMap, mouseX, mouseY);
        slotY += 40;
        renderSkillRow(graphics, x + 10, slotY, Items.FISHING_ROD, "fishing", "Fishing", "Сокровища", skillsMap, mouseX, mouseY);
    }

    private void renderSkillRow(GuiGraphics graphics, int x, int y, net.minecraft.world.item.Item icon,
                                String id, String name, String bonusDesc, Map<String, Long> map, int mx, int my) {
        boolean hoveredIcon = isHovering(x, y, 32, 32, mx, my);
        int slotColor = hoveredIcon ? 0xFF505050 : 0xFF303030;

        renderRoundedSlot(graphics, x, y, 32, 32, slotColor);
        graphics.renderItem(new ItemStack(icon), x + 8, y + 8);

        long xp = map.getOrDefault(id, 0L);
        int level = ProgressionMath.getSkillLevel(xp);

        graphics.drawString(font, "§f" + name + " §7(Lvl " + level + ")", x + 40, y + 6, 0xFFFFFF, false);
        graphics.drawString(font, "§a" + bonusDesc, x + 40, y + 18, 0xFFFFFF, false);

        if (hoveredIcon) {
            graphics.renderTooltip(font, List.of(
                    Component.literal("§eНажми для деталей"),
                    Component.literal("§7XP: " + xp)
            ), Optional.empty(), mx, my);
        }
    }

    private void renderSkillDetails(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        String title = selectedSkillId.substring(0, 1).toUpperCase() + selectedSkillId.substring(1);
        graphics.drawCenteredString(font, "§b" + title + " Progress", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);

        var p = getProgression();
        long xp = p.getSkillXpMap().getOrDefault(selectedSkillId, 0L);
        int currentLevel = ProgressionMath.getSkillLevel(xp);

        int totalLevels = 50;
        int levelsPerPage = 25;
        int totalPages = 2;

        if (selectedSkillPage < 0) selectedSkillPage = 0;
        if (selectedSkillPage >= totalPages) selectedSkillPage = totalPages - 1;

        int startLevel = selectedSkillPage * levelsPerPage + 1;
        int endLevel = Math.min(startLevel + levelsPerPage - 1, totalLevels);

        int startGridX = x + 23;
        int startGridY = y + 35;

        for (int level = startLevel; level <= endLevel; level++) {
            int index = level - startLevel;
            int col = index % 5;
            int row = index / 5;
            int slotX = startGridX + (col * 35);
            int slotY = startGridY + (row * 25);

            boolean unlocked = level <= currentLevel;
            int color = unlocked ? 0xFF00AA00 : 0xFF550000;

            renderRoundedSlot(graphics, slotX, slotY, 30, 20, color);
            graphics.drawCenteredString(font, String.valueOf(level), slotX + 15, slotY + 6, 0xFFFFFF);

            if (isHovering(slotX, slotY, 30, 20, mouseX, mouseY)) {
                long requiredXp = ProgressionMath.getXpForSkillLevel(level);
                String desc = "";
                if ("mining".equals(selectedSkillId)) desc = "+" + (level) + "% Скорости";
                if ("combat".equals(selectedSkillId)) desc = "+" + (level * 0.5) + "% Дропа";
                if ("fishing".equals(selectedSkillId)) desc = "+" + (level) + "% Сокровищ";

                List<Component> tooltip = List.of(
                        Component.literal("Уровень " + level),
                        Component.literal(unlocked ? "§aРазблокировано" : "§cТребуется: " + requiredXp + " XP"),
                        Component.literal("§7Бонус: " + desc)
                );
                graphics.renderTooltip(font, tooltip, Optional.empty(), mouseX, mouseY);
            }
        }

        int infoY = y + 160;
        graphics.drawCenteredString(font, (selectedSkillPage + 1) + " / " + totalPages, x + MENU_WIDTH / 2, infoY, 0xAAAAAA);
        graphics.drawString(font, "<", x + 15, infoY, 0xFFFFFF, false);
        graphics.drawString(font, ">", x + MENU_WIDTH - 20, infoY, 0xFFFFFF, false);
    }

    // --- 2. БЕСТИАРИЙ ---
    private void renderBestiaryTab(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        if (selectedMobId != null) {
            renderBestiaryDetails(graphics, x, y, mouseX, mouseY);
            return;
        }

        graphics.drawCenteredString(font, "§c§lБЕСТИАРИЙ", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);
        var p = getProgression();
        Map<String, Integer> killsMap = p.getMobKillsMap();

        if (killsMap.isEmpty()) {
            graphics.drawCenteredString(font, "Пусто...", x + MENU_WIDTH / 2, y + 80, 0x888888);
            return;
        }

        // 5. ФИКС: Сортировка по алфавиту
        List<String> sortedMobs = new ArrayList<>(killsMap.keySet());
        Collections.sort(sortedMobs);

        // 1. ФИКС: Пагинация списка мобов
        int itemsPerPage = 6 * 4; // 24 моба на страницу
        int totalItems = sortedMobs.size();
        int totalPages = (int) Math.ceil((double) totalItems / itemsPerPage);

        if (bestiaryPage < 0) bestiaryPage = 0;
        if (bestiaryPage >= totalPages) bestiaryPage = (totalPages > 0 ? totalPages - 1 : 0);

        int startIndex = bestiaryPage * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, totalItems);

        int startGridX = x + 15;
        int startGridY = y + 25;
        int cols = 6;

        int gridIndex = 0;
        for (int i = startIndex; i < endIndex; i++) {
            String mobId = sortedMobs.get(i);
            int kills = killsMap.get(mobId);

            int col = gridIndex % cols;
            int row = gridIndex / cols;
            int slotX = startGridX + (col * 32);
            int slotY = startGridY + (row * 32);

            boolean hovered = isHovering(slotX, slotY, 28, 28, mouseX, mouseY);
            renderRoundedSlot(graphics, slotX, slotY, 28, 28, hovered ? 0xFF505050 : 0xFF303030);

            // 2. ФИКС: Правильное отображение иконок (Спавн-яйца)
            ItemStack displayStack = new ItemStack(Items.BARRIER);
            // Пытаемся найти Spawn Egg: "minecraft:zombie" -> "minecraft:zombie_spawn_egg"
            ResourceLocation eggLoc = ResourceLocation.tryParse(mobId + "_spawn_egg");
            if (eggLoc != null && BuiltInRegistries.ITEM.containsKey(eggLoc)) {
                displayStack = new ItemStack(BuiltInRegistries.ITEM.get(eggLoc));
            } else {
                // Если нет яйца, пробуем голову (редко работает для модов, но для ванилы ок)
                // Или просто ставим заглушку (можно потом доработать рендер Entity)
                if (mobId.contains("skeleton")) displayStack = new ItemStack(Items.SKELETON_SKULL);
                else if (mobId.contains("zombie")) displayStack = new ItemStack(Items.ZOMBIE_HEAD);
                else if (mobId.contains("creeper")) displayStack = new ItemStack(Items.CREEPER_HEAD);
                else displayStack = new ItemStack(Items.GHAST_TEAR); // Дефолт иконка
            }
            graphics.renderItem(displayStack, slotX + 6, slotY + 6);

            if (hovered) {
                Optional<EntityType<?>> typeOpt = EntityType.byString(mobId);
                Component mobName = typeOpt.map(EntityType::getDescription).orElse(Component.literal(mobId));
                graphics.renderTooltip(font,
                        List.of(
                                Component.literal("§6").append(mobName),
                                Component.literal("§7Убийств: " + kills)),
                        Optional.empty(), mouseX, mouseY);
            }
            gridIndex++;
        }

        // Кнопки пагинации списка
        if (totalPages > 1) {
            int infoY = y + 160;
            graphics.drawCenteredString(font, (bestiaryPage + 1) + " / " + totalPages, x + MENU_WIDTH / 2, infoY, 0xAAAAAA);
            graphics.drawString(font, "<", x + 15, infoY, 0xFFFFFF, false);
            graphics.drawString(font, ">", x + MENU_WIDTH - 20, infoY, 0xFFFFFF, false);
        }
    }

    private void renderBestiaryDetails(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        Optional<EntityType<?>> typeOpt = EntityType.byString(selectedMobId);
        Component mobName = typeOpt.map(EntityType::getDescription).orElse(Component.literal(selectedMobId));
        graphics.drawCenteredString(font, mobName.getString(), x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);

        var p = getProgression();
        int kills = p.getMobKillsMap().getOrDefault(selectedMobId, 0);
        int currentLevel = ProgressionMath.getBestiaryLevel(kills);

        int startGridX = x + 23;
        int startGridY = y + 25;

        for (int i = 0; i < 25; i++) {
            int level = i + 1;
            int col = i % 5;
            int row = i / 5;
            int slotX = startGridX + (col * 35);
            int slotY = startGridY + (row * 25);

            int killsRequired = ProgressionMath.getKillsForLevel(level);
            boolean unlocked = kills >= killsRequired;
            boolean isSpecial = (level % 5 == 0);

            int color = unlocked ? (isSpecial ? 0xFFFFD700 : 0xFF00AA00) : (isSpecial ? 0xFF554400 : 0xFF550000);

            renderRoundedSlot(graphics, slotX, slotY, 30, 20, color);
            graphics.drawCenteredString(font, String.valueOf(level), slotX + 15, slotY + 6, 0xFFFFFF);

            if (isHovering(slotX, slotY, 30, 20, mouseX, mouseY)) {
                String reward = isSpecial ? "Награда: +1% Шанс" : "Награда: +0.1 Урон";
                List<Component> tooltip = List.of(
                        Component.literal("Уровень " + level),
                        Component.literal(unlocked ? "§aРазблокировано" : "§cТребуется: " + killsRequired + " убийств"),
                        Component.literal("§7" + reward));
                graphics.renderTooltip(font, tooltip, Optional.empty(), mouseX, mouseY);
            }
        }
    }

    private void renderRoundedBackground(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        graphics.fill(x + 2, y + 2, x + w - 2, y + h - 2, color);
        graphics.fill(x + 1, y + 2, x + 2, y + h - 2, color);
        graphics.fill(x + w - 2, y + 2, x + w - 1, y + h - 2, color);
        graphics.fill(x + 2, y + 1, x + w - 2, y + 2, color);
        graphics.fill(x + 2, y + h - 2, x + w - 2, y + h - 1, color);
        renderHollowFrame(graphics, x, y, w, h, 0xFF000000);
    }

    private void renderRoundedSlot(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, color);
        renderHollowFrame(graphics, x, y, w, h, 0xFF555555);
    }

    private void renderHollowFrame(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        graphics.fill(x + 2, y, x + w - 2, y + 1, color);
        graphics.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
        graphics.fill(x, y + 2, x + 1, y + h - 2, color);
        graphics.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
        graphics.fill(x + 1, y + 1, x + 2, y + 2, color);
        graphics.fill(x + w - 2, y + 1, x + w - 1, y + 2, color);
        graphics.fill(x + 1, y + h - 2, x + 2, y + h - 1, color);
        graphics.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
    }

    private boolean isHovering(int x, int y, int w, int h, int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        if (centerX % 2 != 0) centerX--;
        if (centerY % 2 != 0) centerY--;
        int startX = centerX - (MENU_WIDTH / 2);
        int startY = centerY - (MENU_HEIGHT / 2);

        // Кнопка НАЗАД
        if (selectedMobId != null || selectedSkillId != null) {
            if (isHovering(startX + 10, startY + 10, 20, 20, (int)mouseX, (int)mouseY)) {
                resetSelections(); playClickSound(); updateButtonStates(); return true;
            }
        }

        // Вкладка НАВЫКИ
        if (currentTab == 1) {
            if (selectedSkillId != null) {
                int infoY = startY + 160;
                // Пагинация деталей
                if (isHovering(startX + 15, infoY, 10, 10, (int) mouseX, (int) mouseY)) {
                    if (selectedSkillPage > 0) { selectedSkillPage--; playClickSound(); } return true;
                }
                if (isHovering(startX + MENU_WIDTH - 20, infoY, 10, 10, (int) mouseX, (int) mouseY)) {
                    if (selectedSkillPage < 1) { selectedSkillPage++; playClickSound(); } return true;
                }
            } else {
                int startIconX = startX + 10;
                int slotY = startY + 35;
                if (isHovering(startIconX, slotY, 32, 32, (int) mouseX, (int) mouseY)) {
                    selectedSkillId = "mining"; selectedSkillPage = 0; playClickSound(); updateButtonStates(); return true;
                }
                if (isHovering(startIconX, slotY + 40, 32, 32, (int) mouseX, (int) mouseY)) {
                    selectedSkillId = "combat"; selectedSkillPage = 0; playClickSound(); updateButtonStates(); return true;
                }
                if (isHovering(startIconX, slotY + 80, 32, 32, (int) mouseX, (int) mouseY)) {
                    selectedSkillId = "fishing"; selectedSkillPage = 0; playClickSound(); updateButtonStates(); return true;
                }
            }
        }

        // Вкладка БЕСТИАРИЙ
        if (currentTab == 2) {
            if (selectedMobId == null) {
                var killsMap = getProgression().getMobKillsMap();
                List<String> sortedMobs = new ArrayList<>(killsMap.keySet());
                Collections.sort(sortedMobs);

                int itemsPerPage = 6 * 4;
                int totalItems = sortedMobs.size();
                int totalPages = (int) Math.ceil((double) totalItems / itemsPerPage);

                // Обработка клика по пагинации СПИСКА
                if (totalPages > 1) {
                    int infoY = startY + 160;
                    if (isHovering(startX + 15, infoY, 10, 10, (int) mouseX, (int) mouseY)) {
                        if (bestiaryPage > 0) { bestiaryPage--; playClickSound(); } return true;
                    }
                    if (isHovering(startX + MENU_WIDTH - 20, infoY, 10, 10, (int) mouseX, (int) mouseY)) {
                        if (bestiaryPage < totalPages - 1) { bestiaryPage++; playClickSound(); } return true;
                    }
                }

                int startIndex = bestiaryPage * itemsPerPage;
                int endIndex = Math.min(startIndex + itemsPerPage, totalItems);

                int startGridX = startX + 15;
                int startGridY = startY + 25;
                int gridIndex = 0;
                int cols = 6;

                for (int i = startIndex; i < endIndex; i++) {
                    String mobId = sortedMobs.get(i);
                    int col = gridIndex % cols;
                    int row = gridIndex / cols;
                    int slotX = startGridX + (col * 32);
                    int slotY = startGridY + (row * 32);

                    if (isHovering(slotX, slotY, 28, 28, (int) mouseX, (int) mouseY)) {
                        this.selectedMobId = mobId; playClickSound(); updateButtonStates(); return true;
                    }
                    gridIndex++;
                }
            }
        }

        if (btnProfile.active && btnProfile.mouseClicked(mouseX, mouseY, button)) return true;
        if (btnSkills.active && btnSkills.mouseClicked(mouseX, mouseY, button)) return true;
        if (btnBestiary.active && btnBestiary.mouseClicked(mouseX, mouseY, button)) return true;

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void playClickSound() {
        Minecraft.getInstance().getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                        net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
