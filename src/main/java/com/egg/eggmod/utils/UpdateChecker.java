package com.egg.eggmod.utils;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.networking.update.UpdateNotificationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.io.*;
import java.net.HttpURLConnection;
import java.nio.file.*;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

@EventBusSubscriber(modid = Eggaddons.MODID, bus = EventBusSubscriber.Bus.MOD)
public class UpdateChecker {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String UPDATE_URL = "https://egg-mod-neoforge.gagarinuletelnalunu123.workers.dev/update.json";
    private static final String DOWNLOAD_URL = "https://egg-mod-neoforge.gagarinuletelnalunu123.workers.dev/download";
    
    private static boolean updateChecked = false;

    public static String getCurrentVersion() {
        return ModList.get().getModContainerById(Eggaddons.MODID)
                .map(container -> container.getModInfo().getVersion().toString())
                .orElse("1.0.0");
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        if (updateChecked) return;
        updateChecked = true;
        
        // Запускаем проверку в отдельном потоке
        new Thread(() -> {
            try {
                checkAndUpdate(null, null);
            } catch (Exception e) {
                LOGGER.error("Failed to check for updates", e);
            }
        }).start();
    }

    public static void manualCheck(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        new Thread(() -> {
            try {
                checkAndUpdate(source, server);
            } catch (Exception e) {
                LOGGER.error("Failed to check for updates", e);
                if (source != null) {
                    source.sendSystemMessage(Component.literal("Failed to check for updates: " + e.getMessage()));
                }
            }
        }).start();
    }

    public static void handleClientUpdate(String serverVersion, String latestVersion) {
        new Thread(() -> {
            try {
                String currentVersion = getCurrentVersion();
                LOGGER.info("Received update notification from server. Server ver: {}, Latest ver: {}, Local ver: {}", serverVersion, latestVersion, currentVersion);
                
                // Если версии совпадают с последней, ничего не делаем
                if (currentVersion.equals(latestVersion)) {
                    return;
                }

                // Скачиваем обновление
                downloadUpdate(latestVersion, null);
                
                // Показываем диалог
                showUpdateDialog(currentVersion, latestVersion);
                
            } catch (Exception e) {
                LOGGER.error("Failed to handle client update", e);
            }
        }).start();
    }

    private static void downloadUpdate(String latestVersion, CommandSourceStack source) throws IOException {
        Path modsDir = Paths.get("mods");
        if (!Files.exists(modsDir)) {
             Files.createDirectories(modsDir);
        }
        Path tempFile = modsDir.resolve("eggaddons-" + latestVersion + ".jar.tmp");
        Path finalFile = modsDir.resolve("eggaddons-" + latestVersion + ".jar");
        
        if (Files.exists(finalFile)) {
             LOGGER.info("New version already downloaded.");
             if (source != null) {
                 source.sendSystemMessage(Component.literal("New version already downloaded."));
             }
        } else {
            // Скачиваем обновление
            HttpURLConnection downloadConn = (HttpURLConnection) java.net.URI.create(DOWNLOAD_URL).toURL().openConnection();
            downloadConn.setRequestProperty("User-Agent", "EggMod-UpdateChecker");
            
            try (InputStream in = downloadConn.getInputStream();
                 OutputStream out = Files.newOutputStream(tempFile)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }
            
            Files.move(tempFile, finalFile, StandardCopyOption.REPLACE_EXISTING);
            LOGGER.info("Update downloaded: {}", finalFile.getFileName());
            if (source != null) {
                source.sendSystemMessage(Component.literal("Update downloaded: " + finalFile.getFileName()));
            }

            // Пытаемся отключить старые версии переименованием
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(modsDir, "eggaddons-*.jar")) {
                for (Path file : stream) {
                    if (!file.equals(finalFile)) {
                        try {
                            Path oldFile = file.resolveSibling(file.getFileName().toString() + ".old");
                            Files.move(file, oldFile, StandardCopyOption.REPLACE_EXISTING);
                            LOGGER.info("Disabled old version: {} -> {}", file.getFileName(), oldFile.getFileName());
                            if (source != null) {
                                source.sendSystemMessage(Component.literal("Disabled old version: " + file.getFileName() + " -> " + oldFile.getFileName()));
                            }
                        } catch (IOException e) {
                            LOGGER.warn("Could not disable old version {}: {}", file.getFileName(), e.getMessage());
                        }
                    }
                }
            }
        }
    }

    private static void showUpdateDialog(String currentVersion, String latestVersion) {
        String message = String.format(
            "New version available: v%s\n\n" +
            "Update has been downloaded.\n" +
            "Click OK to close the game (restart manually to apply).\n" +
            "Click Cancel to continue playing on v%s.",
            latestVersion, currentVersion
        );

        try {
            LOGGER.info("Attempting to show native update dialog...");
            boolean userClickedOk = TinyFileDialogs.tinyfd_messageBox(
                "EggAddons Update",
                message,
                "okcancel",
                "info",
                true // default to OK
            );
            
            if (userClickedOk) {
                LOGGER.info("User accepted update restart. Closing game.");
                System.exit(0);
            } else {
                LOGGER.info("User chose to continue playing on old version.");
            }
        } catch (Throwable e) {
            LOGGER.error("Failed to show native update dialog", e);
        }
    }

    private static void checkAndUpdate(CommandSourceStack source, MinecraftServer server) throws Exception {
        String currentVersion = getCurrentVersion();
        LOGGER.info("Checking for updates... Current version: {}", currentVersion);
        if (source != null) {
            source.sendSystemMessage(Component.literal("Checking for updates... Current version: " + currentVersion));
        }
        
        HttpURLConnection conn = (HttpURLConnection) java.net.URI.create(UPDATE_URL).toURL().openConnection();
        conn.setRequestProperty("User-Agent", "EggMod-UpdateChecker");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        
        if (conn.getResponseCode() != 200) {
            LOGGER.warn("Update check failed: HTTP {}", conn.getResponseCode());
            if (source != null) {
                source.sendSystemMessage(Component.literal("Update check failed: HTTP " + conn.getResponseCode()));
            }
            return;
        }
        
        String jsonResponse;
        try (InputStream stream = conn.getInputStream()) {
             jsonResponse = new String(stream.readAllBytes());
        }

        JsonObject json;
        try {
            json = JsonParser.parseString(jsonResponse).getAsJsonObject();
        } catch (JsonSyntaxException | IllegalStateException e) {
            LOGGER.error("Failed to parse update JSON. Response was: {}", jsonResponse);
            if (source != null) {
                source.sendSystemMessage(Component.literal("Failed to parse update JSON."));
            }
            return;
        }
        
        if (!json.has("promos")) {
             LOGGER.warn("Invalid update JSON: missing 'promos' object");
             if (source != null) {
                source.sendSystemMessage(Component.literal("Invalid update JSON: missing 'promos' object"));
             }
             return;
        }

        String latestVersion = json.getAsJsonObject("promos")
            .get("1.21.1-latest").getAsString();
            
        LOGGER.info("Latest version found: {}", latestVersion);
        if (source != null) {
            source.sendSystemMessage(Component.literal("Latest version found: " + latestVersion));
        }
        
        if (latestVersion.equals(currentVersion)) {
            LOGGER.info("Mod is up to date.");
            if (source != null) {
                source.sendSystemMessage(Component.literal("Mod is up to date."));
            }
            return;
        }
        
        LOGGER.info("New version available: {} -> {}. Downloading...", currentVersion, latestVersion);
        if (source != null) {
            source.sendSystemMessage(Component.literal("New version available: " + currentVersion + " -> " + latestVersion + ". Downloading..."));
        }
        
        downloadUpdate(latestVersion, source);

        // Если вызвано вручную (с сервера), отправляем пакет всем игрокам
        if (source != null && server != null) {
            // Отправляем пакет всем игрокам на сервере
            UpdateNotificationPacket packet = new UpdateNotificationPacket(currentVersion, latestVersion);
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                PacketDistributor.sendToPlayer(player, packet);
            }
            source.sendSystemMessage(Component.literal("Update notification sent to all players. Please restart the server/client to apply changes."));
            return;
        }

        // Показываем нативное окно через TinyFileDialogs (ТОЛЬКО если source == null, т.е. автозапуск при старте)
        showUpdateDialog(currentVersion, latestVersion);
    }
}
