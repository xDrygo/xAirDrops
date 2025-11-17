package dev.drygo.XAirDrops.AirDrop.Managers;

import dev.drygo.XAirDrops.Loot.LootManager;
import dev.drygo.XAirDrops.XAirDrops;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class AirDropManager {

    private static XAirDrops plugin;

    public static void init(XAirDrops plugin) {
        AirDropManager.plugin = plugin;
    }

    public static void dropAirdrop(Location loc, String tableName) {
        List<ItemStack> loot = LootManager.generateLoot(tableName);

        if (loot == null || loot.isEmpty()) {
            return;
        }

        new AirDropDropper(plugin, loc, loot).startDrop();
    }

}
