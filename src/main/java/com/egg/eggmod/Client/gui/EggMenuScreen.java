package com.egg.eggmod.Client.gui;

import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile; // Для скина головы

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class EggMenuScreen extends Screen {

    private static final int MENU_WIDTH = 220;
    private static final int MENU_HEIGHT = 180;

    private int currentTab = 0; // 0=Profile, 1=Skills, 2=Bestiary
    private Button btnProfile;
    private Button btnSkills;
    private Button btnBestiary;

    // Состояние для Бестиария
    private String selectedMobId = null; // Если не null, показываем детали моба

    public EggMenuScreen() {
        super(Component.literal("Egg Menu"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        // Коррекция для четкости
        if (centerX % 2 != 0) centerX--;
        if (centerY % 2 != 0) centerY--;

        int startX = centerX - (MENU_WIDTH / 2);
        int startY = centerY - (MENU_HEIGHT / 2);

        this.btnProfile = this.addRenderableWidget(Button.builder(Component.literal("Профиль"), b -> {
            this.currentTab = 0;
            this.selectedMobId = null; // Сброс при смене вкладки
            updateButtonStates();
        }).bounds(startX, startY - 22, 70, 20).build());

        this.btnSkills = this.addRenderableWidget(Button.builder(Component.literal("Навыки"), b -> {
            this.currentTab = 1;
            this.selectedMobId = null;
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
        // 1. Затемнение фона
        graphics.fill(0, 0, this.width, this.height, 0x99000000);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        if (centerX % 2 != 0) centerX--;
        if (centerY % 2 != 0) centerY--;

        int startX = centerX - (MENU_WIDTH / 2);
        int startY = centerY - (MENU_HEIGHT / 2);

        // 2. Фон окна
        renderRoundedBackground(graphics, startX, startY, MENU_WIDTH, MENU_HEIGHT, 0xFF202020);

        // 3. Контент вкладок
        switch (currentTab) {
            case 0 -> renderProfileTab(graphics, startX, startY, mouseX, mouseY);
            case 1 -> renderSkillsTab(graphics, startX, startY, mouseX, mouseY);
            case 2 -> renderBestiaryTab(graphics, startX, startY, mouseX, mouseY);
        }

        // 4. Кнопки вручную (чтобы избежать проблем с наложением и super.render)
        this.btnProfile.render(graphics, mouseX, mouseY, partialTick);
        this.btnSkills.render(graphics, mouseX, mouseY, partialTick);
        this.btnBestiary.render(graphics, mouseX, mouseY, partialTick);
    }

    // --- ПОЛУЧЕНИЕ ДАННЫХ ---
    private PlayerProgression getProgression() {
        if (Minecraft.getInstance().player != null) {
            return Minecraft.getInstance().player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        }
        return new PlayerProgression();
    }

    // --- Вкл 1: ПРОФИЛЬ ---
    private void renderProfileTab(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        var p = getProgression();
        long xp = p.getEggXp();

        // Расчет уровня
        int currentLevel = (xp < 100) ? 1 : (int) (Math.log(xp / 100.0) / Math.log(1.5)) + 2;
        long nextLevelXp = (long) (100 * Math.pow(1.5, currentLevel - 1));

        graphics.drawCenteredString(font, "§6§lПРОФИЛЬ ИГРОКА", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);
        graphics.fill(x + 10, y + 25, x + MENU_WIDTH - 10, y + 26, 0xFF555555);

        graphics.drawString(font, "Уровень Egg: §e" + currentLevel, x + 15, y + 40, 0xFFFFFF, false);
        graphics.drawString(font, "XP: §7" + xp + " / " + nextLevelXp, x + 15, y + 55, 0xFFFFFF, false);

        // --- РЕНДЕР ГОЛОВЫ ---
        int avatarX = x + MENU_WIDTH - 60;
        int avatarY = y + 40;
        renderHollowFrame(graphics, avatarX, avatarY, 40, 40, 0xFFFFFFFF);

        if (this.minecraft.player != null) {
            // Создаем предмет головы игрока
            ItemStack headStack = new ItemStack(Items.PLAYER_HEAD);
            // Применяем профиль игрока (скин) - Modern API (1.20.5+)
            headStack.set(net.minecraft.core.component.DataComponents.PROFILE, new ResolvableProfile(this.minecraft.player.getGameProfile()));

            // Рендерим увеличенную голову (x2)
            graphics.pose().pushPose();
            graphics.pose().translate(avatarX + 4, avatarY + 4, 100); // +4px отступа, Z=100 (поверх фона)
            graphics.pose().scale(2.0f, 2.0f, 1.0f); // 16px -> 32px
            graphics.renderItem(headStack, 0, 0);
            graphics.pose().popPose();
        } else {
            graphics.drawCenteredString(font, "Skin", avatarX + 20, avatarY + 16, 0x888888);
        }
    }

    // --- Вкл 2: НАВЫКИ ---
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

    // --- Вкл 3: БЕСТИАРИЙ ---
    private void renderBestiaryTab(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        if (selectedMobId != null) {
            renderBestiaryDetails(graphics, x, y, mouseX, mouseY);
            return;
        }

        graphics.drawCenteredString(font, "§c§lБЕСТИАРИЙ", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);

        var p = getProgression();
        Map<String, Integer> killsMap = p.getMobKillsMap();

        if (killsMap.isEmpty()) {
            graphics.drawCenteredString(font, "Вы еще никого не убили.", x + MENU_WIDTH / 2, y + 80, 0x888888);
            return;
        }

        int startGridX = x + 15;
        int startGridY = y + 35;
        int cols = 6;
        int index = 0;

        for (Map.Entry<String, Integer> entry : killsMap.entrySet()) {
            String mobId = entry.getKey();
            int kills = entry.getValue();

            int col = index % cols;
            int row = index / cols;
            int slotX = startGridX + (col * 32);
            int slotY = startGridY + (row * 32);

            boolean hovered = isHovering(slotX, slotY, 28, 28, mouseX, mouseY);
            renderRoundedSlot(graphics, slotX, slotY, 28, 28, hovered ? 0xFF505050 : 0xFF303030);

            // Иконка (Заглушка: Череп)
            graphics.renderItem(new ItemStack(Items.CREEPER_HEAD), slotX + 6, slotY + 6);

            if (hovered) {
                // Красивое имя моба
                Optional<EntityType<?>> typeOpt = EntityType.byString(mobId);
                Component mobName = typeOpt.map(EntityType::getDescription).orElse(Component.literal(mobId));

                graphics.renderTooltip(font,
                        List.of(
                                Component.literal("§6").append(mobName),
                                Component.literal("§7Убийств: " + kills)
                        ),
                        Optional.empty(),
                        mouseX, mouseY);
            }
            index++;
        }
    }

    private void renderBestiaryDetails(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        graphics.drawString(font, "§e< Назад", x + 10, y + 10, 0xFFFFFF, false);

        Optional<EntityType<?>> typeOpt = EntityType.byString(selectedMobId);
        Component mobName = typeOpt.map(EntityType::getDescription).orElse(Component.literal(selectedMobId));
        graphics.drawCenteredString(font, "Прогресс: " + mobName.getString(), x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);

        var p = getProgression();
        int currentKills = p.getMobKillsMap().getOrDefault(selectedMobId, 0);

        int startGridX = x + 23;
        int startGridY = y + 35;

        for (int i = 0; i < 25; i++) {
            int level = i + 1;
            int col = i % 5;
            int row = i / 5;
            int slotX = startGridX + (col * 35);
            int slotY = startGridY + (row * 25);

            int killsRequired = level * 10;
            boolean unlocked = currentKills >= killsRequired;
            boolean isSpecial = (level % 5 == 0);

            int color;
            if (unlocked) color = isSpecial ? 0xFFFFD700 : 0xFF00AA00;
            else color = isSpecial ? 0xFF554400 : 0xFF550000;

            renderRoundedSlot(graphics, slotX, slotY, 30, 20, color);
            graphics.drawCenteredString(font, String.valueOf(level), slotX + 15, slotY + 6, 0xFFFFFF);

            if (isHovering(slotX, slotY, 30, 20, mouseX, mouseY)) {
                String status = unlocked ? "§aРазблокировано" : "§cНужно: " + killsRequired + " убийств";
                String reward = isSpecial ? "Награда: +1% Шанс Дропа" : "Награда: +0.1 Урон";

                List<Component> tooltip = List.of(
                        Component.literal("Уровень " + level),
                        Component.literal(status),
                        Component.literal("§7" + reward)
                );
                graphics.renderTooltip(font, tooltip, Optional.empty(), mouseX, mouseY);
            }
        }
    }

    // --- УТИЛИТЫ ---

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
        if (currentTab == 2) {
            int centerX = this.width / 2;
            int centerY = this.height / 2;
            if (centerX % 2 != 0) centerX--;
            if (centerY % 2 != 0) centerY--;
            int startX = centerX - (MENU_WIDTH / 2);
            int startY = centerY - (MENU_HEIGHT / 2);

            if (selectedMobId != null) {
                if (isHovering(startX + 5, startY + 5, 50, 15, (int)mouseX, (int)mouseY)) {
                    this.selectedMobId = null;
                    Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    return true;
                }
                return super.mouseClicked(mouseX, mouseY, button);
            }

            var killsMap = getProgression().getMobKillsMap();
            int startGridX = startX + 15;
            int startGridY = startY + 35;
            int index = 0;

            for (String mobId : killsMap.keySet()) {
                int col = index % 6;
                int row = index / 6;
                int slotX = startGridX + (col * 32);
                int slotY = startGridY + (row * 32);

                if (isHovering(slotX, slotY, 28, 28, (int)mouseX, (int)mouseY)) {
                    this.selectedMobId = mobId;
                    Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    return true;
                }
                index++;
            }
        }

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
