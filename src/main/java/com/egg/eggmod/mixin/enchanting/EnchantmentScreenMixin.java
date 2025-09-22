package com.egg.eggmod.mixin.enchanting;

import com.egg.eggmod.enchantment.EnchantmentMenuExtension;
import com.egg.eggmod.enchantment.EnchantmentTableTooltipEventJS;
import com.egg.eggmod.event.ClientEnchantTableTooltipEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin extends AbstractContainerScreen<EnchantmentMenu> {

    public EnchantmentScreenMixin(EnchantmentMenu abstractContainerMenu, Inventory inventory, Component component) {
        // Ignore this
        super(abstractContainerMenu, inventory, component);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderComponentTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V"))
    private void render$InvokeEnchantmentTooltipMenu(GuiGraphics graphics, int mx, int my, float pTick, CallbackInfo ci, @Local(ordinal = 1) int slot, @Local List<Component> currentComponents) {
        if (Minecraft.getInstance().level == null || Minecraft.getInstance().player == null) {
            return;
        }

        if (this.menu instanceof EnchantmentMenuExtension extension) {
            ClientEnchantTableTooltipEvent e = new ClientEnchantTableTooltipEvent(extension
                    .morejs$getContainer()
                    .getItem(0),
                    extension.morejs$getContainer().getItem(1),
                    Minecraft.getInstance().level,
                    Minecraft.getInstance().player,
                    this.menu,
                    slot,
                    currentComponents);
            NeoForge.EVENT_BUS.post(e);
        }
    }
}
