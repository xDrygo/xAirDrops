package dev.drygo.XAirDrops.AirDrop.Listeners;

import dev.drygo.XAirDrops.AirDrop.Managers.AirDropDropper;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Barrel;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class AirDropListener implements Listener {

    @EventHandler
    public void onBarrelBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() != Material.BARREL) {
            return;
        }

        Location barrelLoc = event.getBlock().getLocation();
        boolean creative = event.getPlayer().getGameMode() == GameMode.CREATIVE;

        AirDropDropper.removeAirdrop(barrelLoc, creative);
    }

    @EventHandler
    public void onBarrelClose(InventoryCloseEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof Barrel barrel)) {
            return;
        }

        if (isInventoryEmpty(barrel.getInventory())) {
            Location barrelLoc = barrel.getLocation();

            AirDropDropper.removeAirdrop(barrelLoc, true);
        }
    }

    private boolean isInventoryEmpty(Inventory inventory) {
        for (ItemStack item : inventory.getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                return false;
            }
        }
        return true;
    }
}