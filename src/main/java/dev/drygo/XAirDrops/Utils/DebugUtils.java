package dev.drygo.XAirDrops.Utils;

import dev.drygo.XAirDrops.XAirDrops;

import java.util.HashMap;
import java.util.Map;

public class DebugUtils {
    private static XAirDrops plugin;
    private static final Map<String, Long> lastDebugTimes = new HashMap<>();
    private static final long COOLDOWN_MILLIS = 250;

    public static void debug(String message) {
        if (!plugin.getConfig().getBoolean("settings.debug", false)) return;

        long now = System.currentTimeMillis();
        long last = lastDebugTimes.getOrDefault(message, 0L);

        if (now - last >= COOLDOWN_MILLIS) {
            lastDebugTimes.put(message, now);
            plugin.getLogger().info("[DEBUG] " + message);
        }
    }

    public static boolean isDebug() {
        return plugin.getConfig().getBoolean("settings.debug", false);
    }

    public static void init(XAirDrops plugin) {
        DebugUtils.plugin = plugin;
    }
}