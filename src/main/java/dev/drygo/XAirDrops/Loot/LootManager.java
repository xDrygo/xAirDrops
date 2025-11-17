package dev.drygo.XAirDrops.Loot;

import dev.drygo.XAirDrops.Item.Managers.ItemManager;
import dev.drygo.XAirDrops.Utils.DebugUtils;
import dev.drygo.XAirDrops.XAirDrops;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.*;

public class LootManager {

    private static XAirDrops plugin;
    private static final Map<String, LootTable> tables = new HashMap<>();

    public static void loadTables() {
        File folder = new File(plugin.getDataFolder(), "loottables");
        if (!folder.exists()) folder.mkdirs();

        for (File file : Objects.requireNonNull(folder.listFiles())) {
            if (!file.getName().endsWith(".yml")) continue;
            YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
            LootTable table = LootTable.load(yml);
            tables.put(file.getName().replace(".yml", ""), table);
        }

        DebugUtils.debug("Cargadas " + tables.size() + " loot tables.");
    }

    public static void init(XAirDrops plugin) {
        LootManager.plugin = plugin;
        loadTables();
    }

    public static List<ItemStack> generateLoot(String tableName) {
        LootTable table = tables.get(tableName);
        if (table == null) return Collections.emptyList();
        return LootGenerator.generate(table);
    }

    public static List<String> getTableNames() {
        return new ArrayList<>(tables.keySet());
    }
}
