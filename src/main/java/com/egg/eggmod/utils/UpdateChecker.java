package com.egg.eggmod.utils;

import com.egg.eggmod.Eggaddons;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.ModList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.io.*;
import java.net.HttpURLConnection;
import java.nio.file.*;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

@EventBusSubscriber(modid = Eggaddons.MODID, bus = EventBusSubscriber.Bus.MOD)
public class UpdateChecker {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String UPDATE_URL = "https://egg-mod-neoforge.gagarinuletelnalunu123.workers.dev/update.json";
    private static final String DOWNLOAD_URL = "https://egg-mod-neoforge.gagarinuletelnalunu123.workers.dev/download";
    
    private static boolean updateChecked = false;

    private static String getCurrentVersion() {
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
                checkAndUpdate();
            } catch (Exception e) {
                LOGGER.error("Failed to check for updates", e);
            }
        }).start();
    }

    private static void checkAndUpdate() throws Exception {
        String currentVersion = getCurrentVersion();
        LOGGER.info("Checking for updates... Current version: {}", currentVersion);
        
        HttpURLConnection conn = (HttpURLConnection) java.net.URI.create(UPDATE_URL).toURL().openConnection();
        conn.setRequestProperty("User-Agent", "EggMod-UpdateChecker");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        
        if (conn.getResponseCode() != 200) {
            LOGGER.warn("Update check failed: HTTP {}", conn.getResponseCode());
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
            return;
        }
        
        if (!json.has("promos")) {
             LOGGER.warn("Invalid update JSON: missing 'promos' object");
             return;
        }

        String latestVersion = json.getAsJsonObject("promos")
            .get("1.21.1-latest").getAsString();
            
        LOGGER.info("Latest version found: {}", latestVersion);
        
        if (latestVersion.equals(currentVersion)) {
            LOGGER.info("Mod is up to date.");
            return;
        }
        
        LOGGER.info("New version available: {} -> {}. Downloading...", currentVersion, latestVersion);
        
        Path modsDir = Paths.get("mods");
        if (!Files.exists(modsDir)) {
             Files.createDirectories(modsDir);
        }
        Path tempFile = modsDir.resolve("eggaddons-" + latestVersion + ".jar.tmp");
        Path finalFile = modsDir.resolve("eggaddons-" + latestVersion + ".jar");
        
        boolean alreadyDownloaded = false;
        if (Files.exists(finalFile)) {
             LOGGER.info("New version already downloaded.");
             alreadyDownloaded = true;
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

            // Пытаемся отключить старые версии переименованием
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(modsDir, "eggaddons-*.jar")) {
                for (Path file : stream) {
                    if (!file.equals(finalFile)) {
                        try {
                            Path oldFile = file.resolveSibling(file.getFileName().toString() + ".old");
                            Files.move(file, oldFile, StandardCopyOption.REPLACE_EXISTING);
                            LOGGER.info("Disabled old version: {} -> {}", file.getFileName(), oldFile.getFileName());
                        } catch (IOException e) {
                            LOGGER.warn("Could not disable old version {}: {}", file.getFileName(), e.getMessage());
                        }
                    }
                }
            }
        }

        // Показываем нативное окно через TinyFileDialogs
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
}
