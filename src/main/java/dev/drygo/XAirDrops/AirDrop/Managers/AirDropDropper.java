package dev.drygo.XAirDrops.AirDrop.Managers;

import dev.drygo.XAirDrops.Utils.ChatUtils;
import dev.drygo.XAirDrops.XAirDrops;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class AirDropDropper {

    private static XAirDrops plugin;
    private final Location startLoc;
    private final List<ItemStack> loot;

    public AirDropDropper(XAirDrops plugin, Location startLoc, List<ItemStack> loot) {
        AirDropDropper.plugin = plugin;
        Location rounded = startLoc.clone();
        rounded.setX(Math.floor(rounded.getX()) + 0.5);
        rounded.setY(Math.floor(rounded.getY()));
        rounded.setZ(Math.floor(rounded.getZ()) + 0.5);
        this.startLoc = rounded.add(0, 50, 0);
        this.loot = loot;
    }

    public void startDrop() {
        World world = startLoc.getWorld();
        if (world == null) return;

        Location displayLoc = startLoc.clone().subtract(0.5, 0, 0.5);
        BlockDisplay barrelDisplay = (BlockDisplay) world.spawnEntity(displayLoc, EntityType.BLOCK_DISPLAY);
        barrelDisplay.setBlock(Material.BARREL.createBlockData());
        barrelDisplay.setInterpolationDuration(0);

        ItemDisplay parachuteDisplay = null;
        if (plugin.getConfig().getBoolean("settings.parachute-enabled", true)) {
            Material parachuteMaterial = Material.SHULKER_SHELL;
            ItemStack parachuteItem = new ItemStack(parachuteMaterial);
            ItemMeta meta = parachuteItem.getItemMeta();
            if (meta != null) {
                meta.setCustomModelData(1);
                parachuteItem.setItemMeta(meta);
            }

            parachuteDisplay = (ItemDisplay) world.spawnEntity(displayLoc.clone().add(0.5, 0.5, 0.5), EntityType.ITEM_DISPLAY);
            parachuteDisplay.setItemStack(parachuteItem);
            parachuteDisplay.setInterpolationDuration(0);
        }

        final ItemDisplay finalParachuteDisplay = parachuteDisplay;
        final double fallSpeed = Math.max(0.05D, plugin.getConfig().getDouble("settings.fall-speed", 0.1D));

        new BukkitRunnable() {
            @Override
            public void run() {
                Location barrelLoc = barrelDisplay.getLocation();

                Location nextPos = barrelLoc.clone().subtract(0, fallSpeed, 0);

                Location blockBelow = nextPos.clone();
                blockBelow.setY(Math.floor(nextPos.getY()) - 1);

                if (blockBelow.getBlock().getType().isSolid() && nextPos.getY() - blockBelow.getBlockY() <= 1.5) {
                    cancel();

                    Location groundLoc = blockBelow.clone();
                    groundLoc.setY(blockBelow.getBlockY() + 1);

                    groundLoc.getBlock().setType(Material.BARREL);

                    BlockState state = groundLoc.getBlock().getState();

                    if (state instanceof Container container) {
                        if (container instanceof Barrel barrel) {
                            barrel.setCustomName(ChatUtils.formatColor("\u0976\u0976&f\u0977"));
                            barrel.update();
                        }

                        ItemStack[] contents = new ItemStack[container.getInventory().getSize()];
                        for (int i = 0; i < contents.length; i++) {
                            contents[i] = new ItemStack(Material.AIR);
                        }

                        List<Integer> availableSlots = new ArrayList<>();
                        for (int i = 0; i < contents.length; i++) {
                            availableSlots.add(i);
                        }

                        Collections.shuffle(availableSlots);

                        for (int i = 0; i < loot.size() && i < availableSlots.size(); i++) {
                            int randomSlot = availableSlots.get(i);
                            contents[randomSlot] = loot.get(i);
                        }

                        container.getInventory().setContents(contents);

                    }

                    barrelDisplay.remove();

                    if (finalParachuteDisplay != null && !finalParachuteDisplay.isDead()) {
                        finalParachuteDisplay.teleport(groundLoc.clone().add(0.5, 1.5, 0.5));
                    }

                    groundLoc.getWorld().playSound(groundLoc, Sound.ENTITY_ENDER_DRAGON_FLAP, 1f, 1f);
                    return;
                }

                barrelDisplay.teleport(nextPos);
                if (finalParachuteDisplay != null) {
                    finalParachuteDisplay.teleport(nextPos.clone().add(0.5, 1.5, 0.5));
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    public static int clearAllAirdrops(XAirDrops plugin) {
        int barrelsRemoved = 0;
        int displaysRemoved = 0;

        List<Location> displayLocations = new ArrayList<>();

        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity instanceof ItemDisplay || entity instanceof BlockDisplay) {
                    displayLocations.add(entity.getLocation());
                    entity.remove();
                    displaysRemoved++;
                }
            }
        }

        for (Location displayLoc : displayLocations) {
            World world = displayLoc.getWorld();
            if (world == null) continue;

            for (int x = -2; x <= 2; x++) {
                for (int y = -2; y <= 2; y++) {
                    for (int z = -2; z <= 2; z++) {
                        Block block = world.getBlockAt(
                                displayLoc.getBlockX() + x,
                                displayLoc.getBlockY() + y,
                                displayLoc.getBlockZ() + z
                        );

                        if (block.getState() instanceof Barrel) {
                            if (block.getLocation().distance(displayLoc) <= 2.0) {
                                block.setType(Material.AIR);
                                barrelsRemoved++;
                            }
                        }
                    }
                }
            }
        }

        plugin.getLogger().info("Airdrops limpiados: " + barrelsRemoved + " barriles, " + displaysRemoved + " displays");
        return barrelsRemoved + displaysRemoved;
    }

    public static void removeAirdrop(Location barrelLocation, boolean removeBarrel) {
        if (barrelLocation == null || barrelLocation.getWorld() == null) {
            return;
        }
        World world = barrelLocation.getWorld();
        Block barrelBlock = barrelLocation.getBlock();
        if (!(barrelBlock.getState() instanceof Barrel)) {
            plugin.getLogger().warning("El bloque en la ubicación no es un barril");
            return;
        }
        Collection<Entity> nearbyEntities = world.getNearbyEntities(barrelLocation, 2.0, 2.0, 2.0);

        Entity closest = null;
        double closestDistance = Double.MAX_VALUE;

        for (Entity entity : nearbyEntities) {
            if (entity instanceof ItemDisplay || entity instanceof BlockDisplay) {
                double distance = entity.getLocation().distanceSquared(barrelLocation);
                if (distance < closestDistance) {
                    closestDistance = distance;
                    closest = entity;
                }
            }
        }

        if (closest != null) {
            closest.remove();
        }

        if (removeBarrel) {
            barrelBlock.setType(Material.AIR);
        }
        plugin.getLogger().info("Airdrop eliminado: 1 barril, 1 displays");
    }

}