package dev.drygo.XAirDrops.Item.Managers;

import dev.drygo.XAirDrops.Item.Models.CustomItem;
import dev.drygo.XAirDrops.Utils.DebugUtils;
import dev.drygo.XAirDrops.XAirDrops;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ItemManager {

    public static final Map<String, CustomItem> items = new HashMap<>();

    public static void init(XAirDrops plugin) {
        FileConfiguration cfg = plugin.getConfig().getConfigurationSection("items") != null
                ? plugin.getConfig() : null;
        if (cfg != null) {
            for (String key : Objects.requireNonNull(cfg.getConfigurationSection("items")).getKeys(false)) {
                items.put(key, CustomItem.fromConfig(Objects.requireNonNull(cfg.getConfigurationSection("items." + key))));
            }
        }
    }

    public static ItemStack getItem(String id) {
        CustomItem custom = items.get(id);
        if (custom != null) {
            return custom.toItemStack();
        }

        if (id.contains(":")) {
            try {
                String[] parts = id.split(":");
                String materialName = parts[1].toUpperCase();
                Material mat = Material.valueOf(materialName);
                return new ItemStack(mat);
            } catch (Exception e) {
                DebugUtils.debug("Material no válido: " + id);
            }
        }

        try {
            Material mat = Material.valueOf(id.toUpperCase());
            return new ItemStack(mat);
        } catch (Exception ignored) {}

        DebugUtils.debug("Item no encontrado: " + id);
        return null;
    }
}