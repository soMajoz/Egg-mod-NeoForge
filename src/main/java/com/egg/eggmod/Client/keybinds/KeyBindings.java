package com.egg.eggmod.Client.keybinds;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static final KeyMapping OPEN_MENU_KEY = new KeyMapping(
            "key.eggaddons.open_menu", // Имя ключа в en_us.json
            KeyConflictContext.IN_GAME, // Работает только в игре (не в меню)
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H, // Кнопка H
            "key.categories.eggaddons" // Категория в настройках
    );

    public static final KeyMapping OPEN_WELCOME_SCREEN_KEY = new KeyMapping(
            "key.eggaddons.open_welcome_screen",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN, // По умолчанию не назначена
            "key.categories.eggaddons"
    );
}
