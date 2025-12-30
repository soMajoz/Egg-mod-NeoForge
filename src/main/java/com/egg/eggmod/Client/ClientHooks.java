package com.egg.eggmod.Client;

import com.egg.eggmod.Client.gui.CodexScreen;
import com.egg.eggmod.Client.gui.WelcomeScreen;
import com.egg.eggmod.ClientConfig;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

import java.util.Map;

public class ClientHooks {

    public static void openWelcomeScreen() {
        Minecraft.getInstance().setScreen(new WelcomeScreen());
    }

    public static void openCodex(String text) {
        Minecraft.getInstance().setScreen(new CodexScreen(text));
    }
    public static void showToast(Component title, Component message) {
        Minecraft.getInstance().getToasts().addToast(new SystemToast(
                SystemToast.SystemToastId.PERIODIC_NOTIFICATION, title, message
        ));
    }

    public static void showActionBar(Component message) {
        // Проверка конфига тут, так как конфиг скорее всего тоже клиентский
        if (ClientConfig.INSTANCE.showActionBarXp.get()) {
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.displayClientMessage(message, true);
            }
        }
    }

    public static void syncRpgData(long totalEggXp, Map<String, Long> skillXp, Map<String, Integer> mobKills) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        var progression = mc.player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        progression.setEggXp(totalEggXp);

        try {
            progression.getSkillXpMap().clear();
            progression.getSkillXpMap().putAll(skillXp);
            progression.getMobKillsMap().clear();
            progression.getMobKillsMap().putAll(mobKills);
        } catch (UnsupportedOperationException e) {
            e.printStackTrace();
        }
    }
}
