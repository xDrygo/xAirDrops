package dev.drygo.XAirDrops.Utils;

import dev.drygo.XAirDrops.AirDrop.Listeners.AirDropListener;
import dev.drygo.XAirDrops.Commands.XAirDropsCommand;
import dev.drygo.XAirDrops.Commands.XAirDropsTabCompleter;
import dev.drygo.XAirDrops.Managers.ConfigManager;
import dev.drygo.XAirDrops.XAirDrops;
import org.bukkit.Bukkit;

import java.util.Objects;

public class LoadUtils {

    private static XAirDrops plugin;

    public static void init(XAirDrops plugin) {
        LoadUtils.plugin = plugin;
    }

    public static void loadFeatures() {
        loadFiles();
        loadCommands();
        loadListeners();
        loadPlaceholderAPI();
    }

    public static void loadFiles() {
        ConfigManager.loadConfig();
        ConfigManager.reloadMessages();
        ConfigManager.setPrefix(ConfigManager.getMessageConfig().getString("prefix"));
    }

    private static void loadListeners() {
        plugin.getServer().getPluginManager().registerEvents(new AirDropListener(), plugin);

    }

    private static void loadCommands() {
        if (plugin.getCommand("xairdrops") == null) {
            plugin.getLogger().severe("❌ Error: /xairdrops command is not registered in plugin.yml");
        } else {
            Objects.requireNonNull(plugin.getCommand("xairdrops")).setExecutor(new XAirDropsCommand(plugin));
            Objects.requireNonNull(plugin.getCommand("xairdrops")).setTabCompleter(new XAirDropsTabCompleter());
            plugin.getLogger().info("✅ /xairdrops command was successfully loaded.");
        }
    }

    private static void loadPlaceholderAPI() {
        /*
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new XAirDropsExpansion(plugin).register();
            plugin.getLogger().info("✅ PlaceholderAPI detected. PAPI dependency successfully loaded.");
        } else {
            plugin.getLogger().warning("⚠ PlaceholderAPI not detected. Disabling plugin...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
        }
         */
    }
}
