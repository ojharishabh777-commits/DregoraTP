package com.litchiu.dregoratp.config;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

/** Loads config/dregoratp/config.cfg. Values are validated and clamped by Forge's Configuration. */
public final class ModConfig {
    private static Configuration config;

    public static boolean enabled = true;
    public static boolean debugMode = false;
    public static int requestExpiration = 60;
    public static int maxPendingRequests = 3;

    private ModConfig() {}

    public static void init(File dir) {
        dir.mkdirs();
        config = new Configuration(new File(dir, "config.cfg"));
        reload();
    }

    public static void reload() {
        config.load();
        enabled = config.getBoolean("enabled", "general", true,
                "Master switch. When false, all teleport request commands are disabled.");
        debugMode = config.getBoolean("debugMode", "general", false,
                "Log extra debug information.");
        requestExpiration = config.getInt("expiration", "requests", 60, 5, 600,
                "Seconds before an unanswered request expires.");
        maxPendingRequests = config.getInt("maxPendingRequests", "requests", 3, 1, 20,
                "Max active requests a player may have outgoing, and max a player may have incoming.");
        if (config.hasChanged()) {
            config.save();
        }
    }
}
