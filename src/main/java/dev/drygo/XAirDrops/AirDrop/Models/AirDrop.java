package dev.drygo.XAirDrops.AirDrop.Models;

import org.bukkit.Location;

public class AirDrop {
    private final Location dropLocation;
    private final String lootTableId;
    private boolean landed;

    public AirDrop(Location dropLocation, String lootTableId) {
        this.dropLocation = dropLocation;
        this.lootTableId = lootTableId;
    }

    public Location getLocation() { return dropLocation; }
    public String getLootTableId() { return lootTableId; }
    public boolean isLanded() { return landed; }

    public void setLanded(boolean landed) { this.landed = landed; }
}
