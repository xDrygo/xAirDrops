package dev.drygo.XAirDrops;

import dev.drygo.XAirDrops.AirDrop.Managers.AirDropManager;
import dev.drygo.XAirDrops.Item.Managers.ItemManager;
import dev.drygo.XAirDrops.Loot.LootManager;
import dev.drygo.XAirDrops.Managers.ConfigManager;
import dev.drygo.XAirDrops.Utils.ChatUtils;
import dev.drygo.XAirDrops.Utils.DebugUtils;
import dev.drygo.XAirDrops.Utils.LoadUtils;
import dev.drygo.XAirDrops.Utils.LogsUtils;
import org.bukkit.plugin.java.JavaPlugin;

public class XAirDrops extends JavaPlugin {
    public String prefix;
    public String version;

    @Override
    public void onEnable() {
        version = getDescription().getVersion();
        DebugUtils.init(this);
        ConfigManager.init(this);
        ChatUtils.init(this);
        LogsUtils.init(this);
        LoadUtils.init(this);
        AirDropManager.init(this);
        ItemManager.init(this);
        LootManager.init(this);
        LoadUtils.loadFeatures();
        LogsUtils.sendStartupMessage();
    }

    @Override
    public void onDisable() {
        LogsUtils.sendShutdownMessage();
    }
}
