package dev.drygo.XAirDrops.API;

import dev.drygo.XAirDrops.AirDrop.Managers.AirDropManager;
import org.bukkit.Location;

public class XAirDropAPI {
    public static void AirDrop(String lootTable, Location location) {
        AirDropManager.dropAirdrop(location, lootTable);
    }
}
