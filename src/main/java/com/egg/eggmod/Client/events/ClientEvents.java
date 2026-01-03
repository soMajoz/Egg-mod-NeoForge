package com.egg.eggmod.Client.events;

import com.egg.eggmod.Client.gui.EggMenuScreen;
import com.egg.eggmod.Client.gui.WelcomeScreen;
import com.egg.eggmod.Client.keybinds.KeyBindings;
import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.utils.DebugUtils;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

// @EventBusSubscriber для CLIENT (визуал только на клиенте)
@EventBusSubscriber(modid = Eggaddons.MODID, value = Dist.CLIENT)
public class ClientEvents {

    // 1. Регистрация кнопки в настройках управления
    @EventBusSubscriber(modid = Eggaddons.MODID, value = Dist.CLIENT)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void registerBindings(RegisterKeyMappingsEvent event) {
            DebugUtils.clientDebug("Registering key bindings");
            event.register(KeyBindings.OPEN_MENU_KEY);
            event.register(KeyBindings.OPEN_WELCOME_SCREEN_KEY);
            DebugUtils.clientDebug("Key bindings registered");
        }
    }

    // 2. Слушаем нажатия в каждом тике игры
    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        // Проверяем: "Нажата ли наша кнопка H?"
        // consumeClick() возвращает true, если кнопка была нажата, и "сбрасывает" нажатие
        if (KeyBindings.OPEN_MENU_KEY.consumeClick()) {
            DebugUtils.clientDebug("Menu key pressed, opening EggMenuScreen");
            // Открываем экран
            Minecraft.getInstance().setScreen(new EggMenuScreen());
        }
        
        if (KeyBindings.OPEN_WELCOME_SCREEN_KEY.consumeClick()) {
            Minecraft.getInstance().setScreen(new WelcomeScreen());
        }
    }
}
