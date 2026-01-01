package com.egg.eggmod.Client.gui;

import com.egg.eggmod.commands.shop.config.ShopTrade;
import com.egg.eggmod.networking.shop.ShopBuyPacket;
import com.egg.eggmod.networking.shop.ShopBuyPlayerPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class ShopScreen extends Screen {
    private static final int SLOT_SIZE = 30;
    private static final int GAP = 5;
    private static final int COLS = 5;
    private static final int ROWS = 5;

    private static List<ShopTrade> clientTrades = new ArrayList<>();
    private static String currentShopOwner = ""; // "" = Админский магазин

    public static void open(List<ShopTrade> trades, String owner) {
        clientTrades = trades;
        currentShopOwner = owner == null ? "" : owner;
        Minecraft.getInstance().setScreen(new ShopScreen());
    }

    public static void setClientTrades(List<ShopTrade> trades) {
        open(trades, "");
    }

    private int currentPage = 0;
    private Button btnNext;
    private Button btnPrev;

    public ShopScreen() {
        super(currentShopOwner.isEmpty() 
            ? Component.translatable("gui.eggaddons.shop.server_shop") 
            : Component.translatable("gui.eggaddons.shop.player_shop", currentShopOwner));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.btnPrev = this.addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            if (currentPage > 0) currentPage--;
            updateButtons();
        }).bounds(centerX - 60, centerY + 90, 20, 20).build());

        this.btnNext = this.addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            if ((currentPage + 1) * (COLS * ROWS) < clientTrades.size()) currentPage++;
            updateButtons();
        }).bounds(centerX + 40, centerY + 90, 20, 20).build());

        updateButtons();
    }

    private void updateButtons() {
        btnPrev.active = currentPage > 0;
        btnNext.active = (currentPage + 1) * (COLS * ROWS) < clientTrades.size();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x80000000);
        graphics.drawCenteredString(font, title, this.width / 2, 20, 0xFFFFFF);

        int startX = (this.width - (COLS * SLOT_SIZE + (COLS - 1) * GAP)) / 2;
        int startY = (this.height - (ROWS * SLOT_SIZE + (ROWS - 1) * GAP)) / 2;

        int startIndex = currentPage * (COLS * ROWS);
        int endIndex = Math.min(startIndex + (COLS * ROWS), clientTrades.size());

        for (int i = startIndex; i < endIndex; i++) {
            ShopTrade trade = clientTrades.get(i);
            int relativeIndex = i - startIndex;
            int col = relativeIndex % COLS;
            int row = relativeIndex / COLS;

            int x = startX + col * (SLOT_SIZE + GAP);
            int y = startY + row * (SLOT_SIZE + GAP);

            // 1. Слот
            renderRoundedSlot(graphics, x, y, SLOT_SIZE, SLOT_SIZE, 0xFF404040);
            if (trade.isEventCurrency) {
                renderHollowFrame(graphics, x, y, SLOT_SIZE, SLOT_SIZE, 0xFFFF55FF);
            }

            // 2. Предмет
            graphics.renderItem(trade.item, x + (SLOT_SIZE - 16) / 2, y + (SLOT_SIZE - 16) / 2);

            // 3. Количество
            int count = trade.item.getCount();
            if (count > 0) {
                graphics.pose().pushPose();
                float scale = 0.7f;
                String countText = String.valueOf(count);
                int textWidth = font.width(countText);
                float textX = x + SLOT_SIZE - (textWidth * scale) - 2;
                float textY = y + SLOT_SIZE - 8;
                graphics.pose().translate(textX, textY, 200);
                graphics.pose().scale(scale, scale, 1.0f);
                graphics.drawString(font, countText, 0, 0, 0xFFFFFF, true);
                graphics.pose().popPose();
            }

            // 4. Тултип
            if (isHovering(x, y, mouseX, mouseY)) {
                graphics.fill(x, y, x + SLOT_SIZE, y + SLOT_SIZE, 0x80FFFFFF);

                List<Component> tooltip = new ArrayList<>();
                // 1. Название предмета (автоматически добавляется игрой, но здесь мы собираем список вручную)
                tooltip.add(trade.item.getHoverName());

                // 2. Описание (Тут уже лежат: Наличие, Лот, Цена, Пусто, Зачарования)
                if (trade.description != null && !trade.description.isEmpty()) {
                    tooltip.addAll(trade.description);
                }

                // Добавляем цену автоматически ТОЛЬКО для Админского магазина.
                // Для магазина игрока цена уже добавлена в description внутри ShopCommands.
                if (currentShopOwner.isEmpty()) {
                    Component currencyName = trade.isEventCurrency 
                        ? Component.translatable("gui.eggaddons.shop.currency.event") 
                        : Component.translatable("gui.eggaddons.shop.currency.silver");
                    
                    tooltip.add(Component.translatable("gui.eggaddons.shop.price", trade.cost, currencyName));
                }

                graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
            }
        }

        this.btnPrev.render(graphics, mouseX, mouseY, partialTick);
        this.btnNext.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderRoundedSlot(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        graphics.fill(x + 2, y + 2, x + w - 2, y + h - 2, color);
        graphics.fill(x + 1, y + 2, x + 2, y + h - 2, color);
        graphics.fill(x + w - 2, y + 2, x + w - 1, y + h - 2, color);
        graphics.fill(x + 2, y + 1, x + w - 2, y + 2, color);
        graphics.fill(x + 2, y + h - 2, x + w - 2, y + h - 1, color);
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

    private boolean isHovering(int x, int y, int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + SLOT_SIZE && mouseY >= y && mouseY < y + SLOT_SIZE;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (btnPrev.mouseClicked(mouseX, mouseY, button)) return true;
        if (btnNext.mouseClicked(mouseX, mouseY, button)) return true;

        int startX = (this.width - (COLS * SLOT_SIZE + (COLS - 1) * GAP)) / 2;
        int startY = (this.height - (ROWS * SLOT_SIZE + (ROWS - 1) * GAP)) / 2;
        int startIndex = currentPage * (COLS * ROWS);
        int endIndex = Math.min(startIndex + (COLS * ROWS), clientTrades.size());

        for (int i = startIndex; i < endIndex; i++) {
            int relativeIndex = i - startIndex;
            int col = relativeIndex % COLS;
            int row = relativeIndex / COLS;
            int x = startX + col * (SLOT_SIZE + GAP);
            int y = startY + row * (SLOT_SIZE + GAP);

            if (isHovering(x, y, (int)mouseX, (int)mouseY)) {
                Minecraft.getInstance().player.playSound(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 1f, 1f);

                if (currentShopOwner.isEmpty()) {
                    PacketDistributor.sendToServer(new ShopBuyPacket(i));
                } else {
                    ShopTrade trade = clientTrades.get(i);
                    if (trade.lotId != null) {
                        PacketDistributor.sendToServer(new ShopBuyPlayerPacket(currentShopOwner, trade.lotId));
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
