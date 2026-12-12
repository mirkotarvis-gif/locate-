package com.locateplus;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.function.Predicate;

/** Simple config stored in config/locateplus.properties. */
public final class LocatePlusConfig {
    /** Let vanilla /locate (structure, biome, poi) run without cheats / op. */
    public boolean unlockVanillaLocate = true;
    /** Who may use the Locate+ commands: "everyone" or "op". */
    public String locatePermission = "everyone";
    /** Who may use /locate player and /locate players: "everyone" or "op". */
    public String playerLocatePermission = "everyone";
    /** Also show results to other online ops (vanilla style). false = only you see it. */
    public boolean broadcastToOps = false;
    /** Who may use /locate tp (teleport to found coordinates): "everyone", "op" or "off". */
    public String teleportPermission = "everyone";
    /** Show results even when /gamerule sendCommandFeedback is false. */
    public boolean ignoreFeedbackGamerule = true;
    /** Biome search radius in blocks (vanilla uses 6400). */
    public int biomeSearchRadius = 6400;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("locateplus.properties");
    }

    public static LocatePlusConfig load() {
        LocatePlusConfig c = new LocatePlusConfig();
        Path file = file();
        Properties p = new Properties();
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file)) {
                p.load(r);
            } catch (IOException e) {
                LocatePlus.LOGGER.warn("Could not read {}, using defaults", file, e);
            }
        }
        c.unlockVanillaLocate = Boolean.parseBoolean(p.getProperty("unlock_vanilla_locate", "true"));
        c.locatePermission = p.getProperty("locate_permission", "everyone").trim().toLowerCase();
        c.playerLocatePermission = p.getProperty("player_locate_permission", "everyone").trim().toLowerCase();
        c.teleportPermission = p.getProperty("teleport_permission", "everyone").trim().toLowerCase();
        c.ignoreFeedbackGamerule = Boolean.parseBoolean(p.getProperty("ignore_send_command_feedback", "true"));
        c.broadcastToOps = Boolean.parseBoolean(p.getProperty("broadcast_to_ops", "false"));
        try {
            c.biomeSearchRadius = Math.max(64, Integer.parseInt(p.getProperty("biome_search_radius", "6400").trim()));
        } catch (NumberFormatException e) {
            c.biomeSearchRadius = 6400;
        }
        c.save();
        return c;
    }

    public boolean locateOpOnly() { return "op".equals(locatePermission); }
    public boolean playerLocateOpOnly() { return "op".equals(playerLocatePermission); }

    public void save() {
        Path file = file();
        Properties p = new Properties();
        p.setProperty("unlock_vanilla_locate", String.valueOf(unlockVanillaLocate));
        p.setProperty("locate_permission", locatePermission);
        p.setProperty("player_locate_permission", playerLocatePermission);
        p.setProperty("teleport_permission", teleportPermission);
        p.setProperty("ignore_send_command_feedback", String.valueOf(ignoreFeedbackGamerule));
        p.setProperty("broadcast_to_ops", String.valueOf(broadcastToOps));
        p.setProperty("biome_search_radius", String.valueOf(biomeSearchRadius));
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file)) {
                p.store(w, "Locate+ config. Permissions: everyone | op (teleport_permission also allows off). Restart the world/server after editing.");
            }
        } catch (IOException e) {
            LocatePlus.LOGGER.warn("Could not write {}", file, e);
        }
    }

    public Predicate<ServerCommandSource> locateRequirement() {
        return toPredicate(locatePermission);
    }

    public Predicate<ServerCommandSource> playerRequirement() {
        return toPredicate(playerLocatePermission);
    }

    public Predicate<ServerCommandSource> teleportRequirement() {
        if ("off".equals(teleportPermission)) return src -> false;
        return toPredicate(teleportPermission);
    }

    private static Predicate<ServerCommandSource> toPredicate(String mode) {
        if ("op".equals(mode)) {
            return src -> CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK).test(src);
        }
        return src -> true;
    }
}
