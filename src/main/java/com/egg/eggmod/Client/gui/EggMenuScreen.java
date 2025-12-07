package com.egg.eggmod.Client.gui;

import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class EggMenuScreen extends Screen {

    private static final int MENU_WIDTH = 220;
    private static final int MENU_HEIGHT = 180;

    private int currentTab = 0;
    private Button btnProfile;
    private Button btnSkills;
    private Button btnBestiary;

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
            this.currentTab = 0;
            updateButtonStates();
        }).bounds(startX, startY - 22, 70, 20).build());

        this.btnSkills = this.addRenderableWidget(Button.builder(Component.literal("Навыки"), b -> {
            this.currentTab = 1;
            updateButtonStates();
        }).bounds(startX + 75, startY - 22, 70, 20).build());

        this.btnBestiary = this.addRenderableWidget(Button.builder(Component.literal("Бестиарий"), b -> {
            this.currentTab = 2;
            updateButtonStates();
        }).bounds(startX + 150, startY - 22, 70, 20).build());

        updateButtonStates();
    }

    private void updateButtonStates() {
        btnProfile.active = currentTab != 0;
        btnSkills.active = currentTab != 1;
        btnBestiary.active = currentTab != 2;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // 1. Затемнение
        graphics.fill(0, 0, this.width, this.height, 0x99000000);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        if (centerX % 2 != 0) centerX--;
        if (centerY % 2 != 0) centerY--;

        int startX = centerX - (MENU_WIDTH / 2);
        int startY = centerY - (MENU_HEIGHT / 2);

        // 2. Фон окна
        renderRoundedBackground(graphics, startX, startY, MENU_WIDTH, MENU_HEIGHT, 0xFF202020);

        // 3. Контент
        switch (currentTab) {
            case 0 -> renderProfileTab(graphics, startX, startY, mouseX, mouseY);
            case 1 -> renderSkillsTab(graphics, startX, startY, mouseX, mouseY);
            case 2 -> renderBestiaryTab(graphics, startX, startY, mouseX, mouseY);
        }

        // 4. Кнопки вручную (без super.render)
        this.btnProfile.render(graphics, mouseX, mouseY, partialTick);
        this.btnSkills.render(graphics, mouseX, mouseY, partialTick);
        this.btnBestiary.render(graphics, mouseX, mouseY, partialTick);
    }

    // --- ДАННЫЕ ИГРОКА ---
    // Получаем Attachment для отображения статистики
    private PlayerProgression getProgression() {
        if (Minecraft.getInstance().player != null) {
            return Minecraft.getInstance().player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        }
        return new PlayerProgression(); // Пустой фоллбэк
    }

    private void renderProfileTab(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        var p = getProgression();

        graphics.drawCenteredString(font, "§6§lПРОФИЛЬ ИГРОКА", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);
        graphics.fill(x + 10, y + 25, x + MENU_WIDTH - 10, y + 26, 0xFF555555);

        graphics.drawString(font, "Уровень Egg: §e" + (p.getEggXp() / 100), x + 15, y + 40, 0xFFFFFF, false);
        graphics.drawString(font, "Текущий XP: §7" + p.getEggXp(), x + 15, y + 55, 0xFFFFFF, false);

        int avatarX = x + MENU_WIDTH - 60;
        int avatarY = y + 40;
        renderHollowFrame(graphics, avatarX, avatarY, 40, 40, 0xFFFFFFFF);
        graphics.drawCenteredString(font, "Skin", avatarX + 20, avatarY + 16, 0x888888);
    }

    private void renderSkillsTab(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        var p = getProgression();
        graphics.drawCenteredString(font, "§b§lНАВЫКИ", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);

        int slotY = y + 35;

        // Mining
        int miningLvl = p.getSkillLevel("mining");
        renderSkillRow(graphics, x + 10, slotY, Items.DIAMOND_PICKAXE, "Mining", miningLvl, "Скорость: +" + (miningLvl * 1) + "%");

        // Combat
        slotY += 40;
        int combatLvl = p.getSkillLevel("combat");
        renderSkillRow(graphics, x + 10, slotY, Items.NETHERITE_SWORD, "Combat", combatLvl, "Шанс лута: +" + (combatLvl * 0.5) + "%");

        // Fishing
        slotY += 40;
        int fishingLvl = p.getSkillLevel("fishing");
        renderSkillRow(graphics, x + 10, slotY, Items.FISHING_ROD, "Fishing", fishingLvl, "Сокровища: +" + (fishingLvl * 1) + "%");
    }

    private void renderSkillRow(GuiGraphics graphics, int x, int y, net.minecraft.world.item.Item icon, String name, int level, String bonus) {
        renderRoundedSlot(graphics, x, y, 32, 32, 0xFF303030);
        graphics.renderItem(new ItemStack(icon), x + 8, y + 8);
        graphics.drawString(font, "§f" + name + " §7(Lvl " + level + ")", x + 40, y + 4, 0xFFFFFF, false);
        graphics.drawString(font, "§a" + bonus, x + 40, y + 16, 0xFFFFFF, false);
    }

    private void renderBestiaryTab(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        graphics.drawCenteredString(font, "§c§lБЕСТИАРИЙ", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);
        int startGridX = x + 20;
        int startGridY = y + 40;
        for (int i = 0; i < 5; i++) {
            int slotX = startGridX + (i * 35);
            renderRoundedSlot(graphics, slotX, startGridY, 30, 30, 0xFF303030);
            if (i == 0) graphics.renderItem(new ItemStack(Items.ZOMBIE_HEAD), slotX + 7, startGridY + 7);
            if (i == 1) graphics.renderItem(new ItemStack(Items.SKELETON_SKULL), slotX + 7, startGridY + 7);
        }
        graphics.drawCenteredString(font, "Выберите моба", x + MENU_WIDTH / 2, y + 150, 0x888888);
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

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (btnProfile.mouseClicked(mouseX, mouseY, button)) return true;
        if (btnSkills.mouseClicked(mouseX, mouseY, button)) return true;
        if (btnBestiary.mouseClicked(mouseX, mouseY, button)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
