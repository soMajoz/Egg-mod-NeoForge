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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class EggMenuScreen extends Screen {

    private static final int MENU_WIDTH = 220;
    private static final int MENU_HEIGHT = 180;
    private static final ResourceLocation BACK_BUTTON_TEXTURE = ResourceLocation.fromNamespaceAndPath("eggaddons", "textures/gui/back_button.png");

    private int currentTab = 0; // 0=Profile, 1=Skills, 2=Bestiary
    private Button btnProfile;
    private Button btnSkills;
    private Button btnBestiary;

    // Selections
    private String selectedMobId = null;
    private String selectedSkillId = null;

    // Pagination
    private int selectedSkillPage = 0; // Страница УРОВНЕЙ внутри навыка
    private int selectedMobPage = 0;   // Страница мобов в бестиарии
    private int skillsListPage = 0;    // Страница СПИСКА навыков (слева)

    public EggMenuScreen() {
        super(Component.literal("Egg Menu"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        if (centerX % 2 != 0) centerX--;
        if (centerY % 2 != 0) centerY--;

        int startX = centerX - MENU_WIDTH / 2;
        int startY = centerY - MENU_HEIGHT / 2;

        this.btnProfile = this.addRenderableWidget(Button.builder(Component.literal("Профиль"), b -> {
            this.currentTab = 0;
            resetSelections();
            updateButtonStates();
        }).bounds(startX, startY - 22, 70, 20).build());

        this.btnSkills = this.addRenderableWidget(Button.builder(Component.literal("Навыки"), b -> {
            this.currentTab = 1;
            resetSelections();
            updateButtonStates();
        }).bounds(startX + 75, startY - 22, 70, 20).build());

        this.btnBestiary = this.addRenderableWidget(Button.builder(Component.literal("Бестиарий"), b -> {
            this.currentTab = 2;
            resetSelections();
            updateButtonStates();
        }).bounds(startX + 150, startY - 22, 70, 20).build());

        updateButtonStates();
    }

    private void resetSelections() {
        this.selectedMobId = null;
        this.selectedSkillId = null;
        this.selectedSkillPage = 0;
        this.selectedMobPage = 0;
        this.skillsListPage = 0;
    }

    private void updateButtonStates() {
        boolean inDetails = selectedMobId != null || selectedSkillId != null;
        btnProfile.visible = !inDetails;
        btnSkills.visible = !inDetails;
        btnBestiary.visible = !inDetails;

        if (!inDetails) {
            btnProfile.active = currentTab != 0;
            btnSkills.active = currentTab != 1;
            btnBestiary.active = currentTab != 2;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        if (centerX % 2 != 0) centerX--;
        if (centerY % 2 != 0) centerY--;

        int startX = centerX - MENU_WIDTH / 2;
        int startY = centerY - MENU_HEIGHT / 2;

        renderRoundedBackground(graphics, startX, startY, MENU_WIDTH, MENU_HEIGHT, 0xFF202020);

        switch (currentTab) {
            case 0 -> renderProfileTab(graphics, startX, startY, mouseX, mouseY);
            case 1 -> renderSkillsTab(graphics, startX, startY, mouseX, mouseY);
            case 2 -> renderBestiaryTab(graphics, startX, startY, mouseX, mouseY);
        }

        if (this.btnProfile.visible) this.btnProfile.render(graphics, mouseX, mouseY, partialTick);
        if (this.btnSkills.visible) this.btnSkills.render(graphics, mouseX, mouseY, partialTick);
        if (this.btnBestiary.visible) this.btnBestiary.render(graphics, mouseX, mouseY, partialTick);

        if (selectedMobId != null || selectedSkillId != null) {
            renderBackButton(graphics, startX + 10, startY + 10, mouseX, mouseY);
        }
    }

    private void renderBackButton(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        boolean hovered = isHovering(x, y, 20, 20, mouseX, mouseY);
        if (hovered) {
            graphics.setColor(0.9F, 0.9F, 1.0F, 1.0F);
        }
        graphics.blit(BACK_BUTTON_TEXTURE, x, y, 0, 0, 20, 20, 20, 20);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        if (hovered) {
            graphics.renderTooltip(font, Component.literal("Назад"), mouseX, mouseY);
        }
    }

    private PlayerProgression getProgression() {
        if (Minecraft.getInstance().player != null) {
            return Minecraft.getInstance().player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        }
        return new PlayerProgression();
    }

    // --- PROFILE TAB ---
    private void renderProfileTab(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        var p = getProgression();
        long xp = p.getEggXp();
        int currentLevel = ProgressionMath.getEggLevel(xp);
        long nextLevelXp = ProgressionMath.getXpForEggLevel(currentLevel + 1);

        graphics.drawCenteredString(font, "§bПрофиль", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);

        graphics.fill(x + 10, y + 25, x + MENU_WIDTH - 10, y + 26, 0xFF555555);

        graphics.drawString(font, "§eУровень: " + currentLevel, x + 15, y + 40, 0xFFFFFF, false);
        graphics.drawString(font, "XP: §7" + xp + " / " + nextLevelXp, x + 15, y + 55, 0xFFFFFF, false);

        int avatarX = x + MENU_WIDTH - 60;
        int avatarY = y + 40;
        renderHollowFrame(graphics, avatarX, avatarY, 40, 40, 0xFFFFFFFF);

        if (this.minecraft.player != null) {
            ItemStack headStack = new ItemStack(Items.PLAYER_HEAD);
            headStack.set(net.minecraft.core.component.DataComponents.PROFILE, new ResolvableProfile(this.minecraft.player.getGameProfile()));
            graphics.pose().pushPose();
            graphics.pose().translate(avatarX + 4, avatarY + 4, 100);
            graphics.pose().scale(2.0f, 2.0f, 1.0f);
            graphics.renderItem(headStack, 0, 0);
            graphics.pose().popPose();
        }
    }

    // --- SKILLS TAB ---
    // Список навыков для отображения
    private static final List<SkillEntry> SKILLS = List.of(
            new SkillEntry("mining", "Майнинг", "Ускорение копания", Items.DIAMOND_PICKAXE),
            new SkillEntry("combat", "Бой", "Шанс двойного дропа", Items.NETHERITE_SWORD),
            new SkillEntry("fishing", "Рыбалка", "Шанс сокровищ", Items.FISHING_ROD),
            new SkillEntry("farming", "Фермерство", "Шанс двойного урожая", Items.GOLDEN_HOE),
            new SkillEntry("trading", "Торговля", "Доп. слоты магазина", Items.EMERALD)
    );

    private void renderSkillsTab(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        if (selectedSkillId != null) {
            renderSkillDetails(graphics, x, y, mouseX, mouseY);
            return;
        }

        graphics.drawCenteredString(font, "§bНавыки", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);
        var p = getProgression();
        Map<String, Long> skillsMap = p.getSkillXpMap();

        int skillsPerPage = 3;
        int totalSkills = SKILLS.size();
        int totalPages = (int) Math.ceil((double) totalSkills / skillsPerPage);

        // Кнопки навигации по списку навыков
        int infoY = y + 160;
        if (totalPages > 1) {
            graphics.drawCenteredString(font, (skillsListPage + 1) + " / " + totalPages, x + MENU_WIDTH / 2, infoY, 0xAAAAAA);
            graphics.drawString(font, "<", x + 15, infoY, 0xFFFFFF, false);
            graphics.drawString(font, ">", x + MENU_WIDTH - 20, infoY, 0xFFFFFF, false);
        }

        int startIdx = skillsListPage * skillsPerPage;
        int endIdx = Math.min(startIdx + skillsPerPage, totalSkills);

        int slotY = y + 35;

        for (int i = startIdx; i < endIdx; i++) {
            SkillEntry skill = SKILLS.get(i);
            renderSkillRow(graphics, x + 10, slotY, skill.icon, skill.id, skill.name, skill.desc, skillsMap, mouseX, mouseY);
            slotY += 40;
        }
    }

    private void renderSkillRow(GuiGraphics graphics, int x, int y, Item icon, String id, String name, String bonusDesc, Map<String, Long> map, int mx, int my) {
        boolean hoveredIcon = isHovering(x, y, 32, 32, mx, my);
        int slotColor = hoveredIcon ? 0xFF505050 : 0xFF303030;
        renderRoundedSlot(graphics, x, y, 32, 32, slotColor);

        graphics.renderItem(new ItemStack(icon), x + 8, y + 8);

        long xp = map.getOrDefault(id, 0L);
        // Для Торговли уровень считается иначе!
        int level;
        if ("trading".equals(id)) {
            level = ProgressionMath.getTradingLevel(xp);
        } else {
            level = ProgressionMath.getSkillLevel(xp);
        }

        graphics.drawString(font, "§f" + name + " §7(Ур. " + level + ")", x + 40, y + 6, 0xFFFFFF, false);
        graphics.drawString(font, "§a" + bonusDesc, x + 40, y + 18, 0xFFFFFF, false);

        if (hoveredIcon) {
            graphics.renderTooltip(font, List.of(
                    Component.literal("§e" + name),
                    Component.literal("§7XP: " + xp)
            ), Optional.empty(), mx, my);
        }
    }

    private void renderSkillDetails(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        String skillName = SKILLS.stream().filter(s -> s.id.equals(selectedSkillId)).findFirst().map(s -> s.name).orElse(selectedSkillId);

        graphics.drawCenteredString(font, "§b" + skillName + " Прогресс", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);

        var p = getProgression();
        long xp = p.getSkillXpMap().getOrDefault(selectedSkillId, 0L);

        // Определение макс уровня для пагинации
        boolean isTrading = "trading".equals(selectedSkillId);
        int totalLevels = isTrading ? 25 : 50;

        int currentLevel = isTrading ? ProgressionMath.getTradingLevel(xp) : ProgressionMath.getSkillLevel(xp);

        int levelsPerPage = 25;
        int totalPages = (int) Math.ceil((double) totalLevels / levelsPerPage);

        // Пагинация УРОВНЕЙ
        int infoY = y + 160;
        if (totalPages > 1) {
            graphics.drawCenteredString(font, (selectedSkillPage + 1) + " / " + totalPages, x + MENU_WIDTH / 2, infoY, 0xAAAAAA);
            graphics.drawString(font, "<", x + 15, infoY, 0xFFFFFF, false);
            graphics.drawString(font, ">", x + MENU_WIDTH - 20, infoY, 0xFFFFFF, false);
        }

        int startLevel = (selectedSkillPage * levelsPerPage) + 1;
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
                long requiredXp = isTrading ? ProgressionMath.getXpForTradingLevel(level) : ProgressionMath.getXpForSkillLevel(level);

                String desc = "";
                if ("mining".equals(selectedSkillId)) desc = "+" + level + "% Скор. копания";
                if ("combat".equals(selectedSkillId)) desc = "+" + String.format("%.1f", level * 0.5f) + "% Шанс дв. дропа";
                if ("fishing".equals(selectedSkillId)) desc = "+" + level + "% Шанс сокровищ";
                if ("farming".equals(selectedSkillId)) desc = "+" + String.format("%.1f", level * 0.5f) + "% Шанс дв. урожая";
                if ("trading".equals(selectedSkillId)) desc = "+" + ProgressionMath.getTradingSlots(level) + " Слотов всего";

                List<Component> tooltip = List.of(
                        Component.literal("Уровень " + level),
                        Component.literal(unlocked ? "§aРазблокировано" : "§cТребуется: " + requiredXp + " XP"),
                        Component.literal("§7" + desc)
                );
                graphics.renderTooltip(font, tooltip, Optional.empty(), mouseX, mouseY);
            }
        }
    }

    // --- BESTIARY TAB ---
    private void renderBestiaryTab(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        if (selectedMobId != null) {
            renderBestiaryDetails(graphics, x, y, mouseX, mouseY);
            return;
        }

        graphics.drawCenteredString(font, "§cБестиарий", x + MENU_WIDTH / 2, y + 10, 0xFFFFFF);

        var p = getProgression();
        Map<String, Integer> killsMap = p.getMobKillsMap();

        if (killsMap.isEmpty()) {
            graphics.drawCenteredString(font, "Пусто...", x + MENU_WIDTH / 2, y + 80, 0x888888);
            return;
        }

        List<String> mobIds = new ArrayList<>(killsMap.keySet());
        int totalMobs = mobIds.size();
        int mobsPerPage = 24; // 6x4 grid
        int totalPages = (int) Math.ceil((double) totalMobs / mobsPerPage);

        int infoY = y + 160;
        if (totalPages > 1) {
            graphics.drawCenteredString(font, (selectedMobPage + 1) + " / " + totalPages, x + MENU_WIDTH / 2, infoY, 0xAAAAAA);
            graphics.drawString(font, "<", x + 15, infoY, 0xFFFFFF, false);
            graphics.drawString(font, ">", x + MENU_WIDTH - 20, infoY, 0xFFFFFF, false);
        }

        int startIndex = selectedMobPage * mobsPerPage;
        int endIndex = Math.min(startIndex + mobsPerPage, totalMobs);

        int startGridX = x + 15;
        int startGridY = y + 25;
        int cols = 6;

        for (int i = startIndex; i < endIndex; i++) {
            String mobId = mobIds.get(i);
            int kills = killsMap.get(mobId);

            int pageIndex = i - startIndex;
            int col = pageIndex % cols;
            int row = pageIndex / cols;

            int slotX = startGridX + (col * 32);
            int slotY = startGridY + (row * 32);

            boolean hovered = isHovering(slotX, slotY, 28, 28, mouseX, mouseY);
            renderRoundedSlot(graphics, slotX, slotY, 28, 28, hovered ? 0xFF505050 : 0xFF303030);

            // Рендер иконки (яйцо или голова)
            ResourceLocation eggLoc = ResourceLocation.tryParse(mobId + "_spawn_egg");
            ItemStack eggStack = ItemStack.EMPTY;

            if (eggLoc != null && BuiltInRegistries.ITEM.containsKey(eggLoc)) {
                eggStack = new ItemStack(BuiltInRegistries.ITEM.get(eggLoc));
            }

            if (!eggStack.isEmpty()) {
                graphics.renderItem(eggStack, slotX + 6, slotY + 6);
            } else if (mobId.contains("zombie")) {
                graphics.renderItem(new ItemStack(Items.ZOMBIE_HEAD), slotX + 6, slotY + 6);
            } else if (mobId.contains("skeleton")) {
                graphics.renderItem(new ItemStack(Items.SKELETON_SKULL), slotX + 6, slotY + 6);
            } else if (mobId.contains("creeper")) {
                graphics.renderItem(new ItemStack(Items.CREEPER_HEAD), slotX + 6, slotY + 6);
            } else {
                graphics.renderItem(new ItemStack(Items.BARRIER), slotX + 6, slotY + 6);
            }

            if (hovered) {
                Optional<EntityType<?>> typeOpt = EntityType.byString(mobId);
                Component mobName = typeOpt.map(EntityType::getDescription).orElse(Component.literal(mobId));
                graphics.renderTooltip(font, List.of(
                        Component.literal("§6").append(mobName),
                        Component.literal("§7Убийств: " + kills)
                ), Optional.empty(), mouseX, mouseY);
            }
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
        int startGridY = y + 35;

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
                String reward = isSpecial ? "+1 Урон" : "+0.2 Урон";
                List<Component> tooltip = List.of(
                        Component.literal("Уровень " + level),
                        Component.literal(unlocked ? "§aРазблокировано" : "§cТребуется: " + killsRequired + " Убийств"),
                        Component.literal("§7Награда: " + reward)
                );
                graphics.renderTooltip(font, tooltip, Optional.empty(), mouseX, mouseY);
            }
        }
    }

    // --- UTILS ---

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

        int startX = centerX - MENU_WIDTH / 2;
        int startY = centerY - MENU_HEIGHT / 2;

        if (selectedMobId != null || selectedSkillId != null) {
            if (isHovering(startX + 10, startY + 10, 20, 20, (int)mouseX, (int)mouseY)) {
                resetSelections();
                playClickSound();
                updateButtonStates();
                return true;
            }
        }

        if (currentTab == 1) { // Skills
            // Пагинация списка уровней навыка
            if (selectedSkillId != null) {
                int infoY = startY + 160;
                int totalLevels = "trading".equals(selectedSkillId) ? 25 : 50;
                int totalPages = (int) Math.ceil((double) totalLevels / 25);

                if (totalPages > 1) {
                    if (isHovering(startX + 15, infoY, 10, 10, (int) mouseX, (int) mouseY)) {
                        if (selectedSkillPage > 0) selectedSkillPage--;
                        playClickSound();
                        return true;
                    }
                    if (isHovering(startX + MENU_WIDTH - 20, infoY, 10, 10, (int) mouseX, (int) mouseY)) {
                        if (selectedSkillPage < totalPages - 1) selectedSkillPage++;
                        playClickSound();
                        return true;
                    }
                }
            } else {
                // Пагинация СПИСКА навыков (слева)
                int skillsPerPage = 3;
                int totalSkills = SKILLS.size();
                int totalPages = (int) Math.ceil((double) totalSkills / skillsPerPage);

                int infoY = startY + 160;
                if (totalPages > 1) {
                    if (isHovering(startX + 15, infoY, 10, 10, (int) mouseX, (int) mouseY)) {
                        if (skillsListPage > 0) skillsListPage--;
                        playClickSound();
                        return true;
                    }
                    if (isHovering(startX + MENU_WIDTH - 20, infoY, 10, 10, (int) mouseX, (int) mouseY)) {
                        if (skillsListPage < totalPages - 1) skillsListPage++;
                        playClickSound();
                        return true;
                    }
                }

                // Клик по навыку
                int startIdx = skillsListPage * skillsPerPage;
                int endIdx = Math.min(startIdx + skillsPerPage, totalSkills);
                int slotY = startY + 35;

                for (int i = startIdx; i < endIdx; i++) {
                    if (isHovering(startX + 10, slotY, 32, 32, (int) mouseX, (int) mouseY)) {
                        this.selectedSkillId = SKILLS.get(i).id;
                        this.selectedSkillPage = 0;
                        playClickSound();
                        updateButtonStates();
                        return true;
                    }
                    slotY += 40;
                }
            }
        }

        if (currentTab == 2) { // Bestiary
            if (selectedMobId == null) {
                var killsMap = getProgression().getMobKillsMap();
                List<String> mobIds = new ArrayList<>(killsMap.keySet());
                int mobsPerPage = 24;
                int totalPages = (int) Math.ceil((double) mobIds.size() / mobsPerPage);

                if (totalPages > 1) {
                    int infoY = startY + 160;
                    if (isHovering(startX + 15, infoY, 10, 10, (int) mouseX, (int) mouseY)) {
                        if (selectedMobPage > 0) selectedMobPage--;
                        playClickSound();
                        return true;
                    }
                    if (isHovering(startX + MENU_WIDTH - 20, infoY, 10, 10, (int) mouseX, (int) mouseY)) {
                        if (selectedMobPage < totalPages - 1) selectedMobPage++;
                        playClickSound();
                        return true;
                    }
                }

                int startGridX = startX + 15;
                int startGridY = startY + 25;
                int startIndex = selectedMobPage * mobsPerPage;
                int endIndex = Math.min(startIndex + mobsPerPage, mobIds.size());

                for (int i = startIndex; i < endIndex; i++) {
                    int pageIndex = i - startIndex;
                    int col = pageIndex % 6;
                    int row = pageIndex / 6;

                    int slotX = startGridX + (col * 32);
                    int slotY = startGridY + (row * 32);

                    if (isHovering(slotX, slotY, 28, 28, (int) mouseX, (int) mouseY)) {
                        this.selectedMobId = mobIds.get(i);
                        playClickSound();
                        updateButtonStates();
                        return true;
                    }
                }
            }
        }

        if (btnProfile.mouseClicked(mouseX, mouseY, button)) return true;
        if (btnSkills.mouseClicked(mouseX, mouseY, button)) return true;
        if (btnBestiary.mouseClicked(mouseX, mouseY, button)) return true;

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

    // Рекорд для хранения данных навыка
    private record SkillEntry(String id, String name, String desc, Item icon) {}
}
