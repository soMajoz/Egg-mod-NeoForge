package com.egg.eggmod.Client;

import com.egg.eggmod.Client.gui.CodexScreen;
import com.egg.eggmod.Client.gui.UpdateNotificationScreen;
import com.egg.eggmod.Client.gui.WelcomeScreen;
import com.egg.eggmod.ClientConfig;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.utils.DebugUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

import java.util.Map;

public class ClientHooks {

    public static void openWelcomeScreen() {
        DebugUtils.clientDebug("Opening welcome screen");
        Minecraft.getInstance().setScreen(new WelcomeScreen());
    }

    public static void openUpdateNotificationScreen(String currentVersion, String latestVersion) {
        DebugUtils.clientDebug("Opening update notification screen: %s -> %s", currentVersion, latestVersion);
        Minecraft.getInstance().setScreen(new UpdateNotificationScreen(currentVersion, latestVersion));
    }

    public static void openCodex(String text) {
        DebugUtils.clientDebug("Opening codex screen with text length: %d", text != null ? text.length() : 0);
        Minecraft.getInstance().setScreen(new CodexScreen(text));
    }
    public static void showToast(Component title, Component message) {
        DebugUtils.clientDebug("Showing toast: %s - %s", title.getString(), message.getString());
        Minecraft.getInstance().getToasts().addToast(new SystemToast(
                SystemToast.SystemToastId.PERIODIC_NOTIFICATION, title, message
        ));
    }

    public static void showActionBar(Component message) {
        // Проверка конфига тут, так как конфиг скорее всего тоже клиентский
        if (ClientConfig.INSTANCE.showActionBarXp.get()) {
            if (Minecraft.getInstance().player != null) {
                DebugUtils.clientDebug("Showing action bar message: %s", message.getString());
                Minecraft.getInstance().player.displayClientMessage(message, true);
            }
        } else {
            DebugUtils.clientDebug("Action bar disabled in config, skipping message");
        }
    }

    public static void syncRpgData(long totalEggXp, Map<String, Long> skillXp, Map<String, Integer> mobKills) {
        DebugUtils.clientDebug("Syncing RPG data - Total XP: %d, Skills: %d, Mobs: %d", totalEggXp, skillXp.size(), mobKills.size());
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            DebugUtils.clientDebugWarn("Cannot sync RPG data: player is null");
            return;
        }

        var progression = mc.player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        progression.setEggXp(totalEggXp);

        try {
            progression.getSkillXpMap().clear();
            progression.getSkillXpMap().putAll(skillXp);
            progression.getMobKillsMap().clear();
            progression.getMobKillsMap().putAll(mobKills);
            DebugUtils.clientDebug("RPG data synced successfully");
        } catch (UnsupportedOperationException e) {
            DebugUtils.clientDebugError("Failed to sync RPG data", e);
            e.printStackTrace();
        }
    }
}
