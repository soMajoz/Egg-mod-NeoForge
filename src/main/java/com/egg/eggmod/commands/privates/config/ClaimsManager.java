// ClaimsManager.java - Работа с JSON и логика приватов
package com.egg.eggmod.commands.privates.config;

import com.egg.eggmod.utils.DebugUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class ClaimsManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_DIR = FMLPaths.CONFIGDIR.get();
    private static final Path CLAIMS_FILE = CONFIG_DIR.resolve("eggaddons/privates_claims.json");

    private static List<Claim> claims = new ArrayList<>();

    public static void ensureConfigDir() {
        try {
            Files.createDirectories(CONFIG_DIR);
        } catch (Exception e) {
            LOGGER.error("Failed to create config directory", e);
        }
    }

    public static void loadClaims() {
        DebugUtils.serverDebug("Loading claims from file: %s", CLAIMS_FILE);
        ensureConfigDir();
        claims = new ArrayList<>();

        try {
            if (!Files.exists(CLAIMS_FILE)) {
                LOGGER.info("Claims file not found, creating new one");
                DebugUtils.serverDebug("Claims file not found, creating new one");
                saveClaims();
                return;
            }

            try (FileReader reader = new FileReader(CLAIMS_FILE.toFile())) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json != null && json.has("claims")) {
                    Claim[] claimsArray = GSON.fromJson(json.get("claims"), Claim[].class);
                    if (claimsArray != null) {
                        claims = new ArrayList<>(Arrays.asList(claimsArray));
                        DebugUtils.serverDebug("Loaded %d claims from file", claims.size());
                    }
                }
            }

            // Нормализация данных
            for (Claim claim : claims) {
                if (claim.ownerId == null || claim.ownerId.isEmpty()) {
                    claim.ownerId = "";
                } else {
                    claim.ownerId = claim.ownerId.trim().toLowerCase();
                }

                if (claim.name == null) claim.name = "";
                if (claim.members == null) claim.members = new ArrayList<>();

                // Удаление дубликатов членов
                claim.members = claim.members.stream()
                        .distinct()
                        .collect(Collectors.toList());
            }

            LOGGER.info("Loaded {} claims", claims.size());
            DebugUtils.serverDebugInfo("Successfully loaded %d claims", claims.size());

        } catch (Exception e) {
            LOGGER.error("Error loading claims: ", e);
            DebugUtils.serverDebugError("Error loading claims", e);
            claims = new ArrayList<>();
        }
    }

    public static void saveClaims() {
        DebugUtils.serverDebug("Saving %d claims to file: %s", claims.size(), CLAIMS_FILE);
        ensureConfigDir();
        try {
            // Нормализация перед сохранением
            for (Claim claim : claims) {
                if (claim.ownerId != null) {
                    claim.ownerId = claim.ownerId.trim().toLowerCase();
                }
                if (claim.members == null) {
                    claim.members = new ArrayList<>();
                }
            }

            JsonObject json = new JsonObject();
            json.add("claims", GSON.toJsonTree(claims));

            try (FileWriter writer = new FileWriter(CLAIMS_FILE.toFile())) {
                GSON.toJson(json, writer);
                DebugUtils.serverDebug("Successfully saved %d claims", claims.size());
            }

            LOGGER.info("Saved {} claims to {}", claims.size(), CLAIMS_FILE);

        } catch (Exception e) {
            LOGGER.error("Error saving claims: ", e);
        }
    }

    public static Claim createClaim(int minX, int minY, int minZ,
                                    int maxX, int maxY, int maxZ,
                                    String name, String ownerUUID, String ownerName) {
        Claim claim = new Claim();
        claim.minX = minX;
        claim.minY = minY;
        claim.minZ = minZ;
        claim.maxX = maxX;
        claim.maxY = maxY;
        claim.maxZ = maxZ;
        claim.name = name;
        claim.ownerId = ownerUUID.toLowerCase().trim();
        claim.ownerName = ownerName;
        claim.members = new ArrayList<>();
        return claim;
    }

    public static boolean claimNameExists(String name, String excludeOwner) {
        return claims.stream()
                .anyMatch(c -> c.name.equalsIgnoreCase(name) &&
                        (excludeOwner == null || !c.ownerId.equals(excludeOwner)));
    }

    public static boolean intersectsWithOtherClaim(Claim newClaim, String playerUUID) {
        for (Claim existing : claims) {
            if (existing.ownerId.equals(playerUUID)) {
                continue; // Пропускаем свои приваты
            }

            if (aabbIntersects(newClaim, existing)) {
                return true;
            }
        }
        return false;
    }

    private static boolean aabbIntersects(Claim c1, Claim c2) {
        return Math.max(c1.minX, c2.minX) <= Math.min(c1.maxX, c2.maxX) &&
                Math.max(c1.minY, c2.minY) <= Math.min(c1.maxY, c2.maxY) &&
                Math.max(c1.minZ, c2.minZ) <= Math.min(c1.maxZ, c2.maxZ);
    }

    public static List<Claim> getPlayerClaims(String playerUUID) {
        return claims.stream()
                .filter(c -> c.ownerId.equals(playerUUID))
                .collect(Collectors.toList());
    }

    public static Claim findClaimByName(String name, String ownerUUID) {
        return claims.stream()
                .filter(c -> c.name.equalsIgnoreCase(name) && c.ownerId.equals(ownerUUID))
                .findFirst()
                .orElse(null);
    }

    public static List<Claim> getClaimsAt(int x, int y, int z) {
        return claims.stream()
                .filter(c -> x >= c.minX && x <= c.maxX &&
                        y >= c.minY && y <= c.maxY &&
                        z >= c.minZ && z <= c.maxZ)
                .collect(Collectors.toList());
    }

    public static Claim getClaimAt(int x, int y, int z) {
        List<Claim> found = getClaimsAt(x, y, z);
        return found.isEmpty() ? null : found.get(0);
    }

    public static void removeClaim(Claim claim) {
        claims.remove(claim);
    }

    public static void addClaim(Claim claim) {
        claims.add(claim);
    }

    public static List<Claim> getAllClaims() {
        return new ArrayList<>(claims);
    }
}
