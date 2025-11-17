package dev.drygo.XAirDrops.Commands;

import dev.drygo.XAirDrops.AirDrop.Managers.AirDropDropper;
import dev.drygo.XAirDrops.AirDrop.Managers.AirDropManager;
import dev.drygo.XAirDrops.Item.Managers.ItemManager;
import dev.drygo.XAirDrops.Loot.LootManager;
import dev.drygo.XAirDrops.Managers.ConfigManager;
import dev.drygo.XAirDrops.Utils.ChatUtils;
import dev.drygo.XAirDrops.Utils.LoadUtils;
import dev.drygo.XAirDrops.XAirDrops;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class XAirDropsCommand implements CommandExecutor {

    private final XAirDrops plugin;

    public XAirDropsCommand(XAirDrops plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage(ChatUtils.getMessage("error.no_permission", null));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(ChatUtils.getMessage("command.usage", null));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "drop" -> {
                if (args.length < 2) {
                    sender.sendMessage(ChatUtils.getMessage("commands.drop.usage", null));
                    return true;
                }

                String lootId = args[1];

                if (!LootManager.getTableNames().contains(lootId)) {
                    sender.sendMessage(ChatUtils.getMessage("commands.drop.invalid_loot", null).replace("%loot%", lootId));
                    return true;
                }

                double x, z;
                int y;
                World world;

                if (args.length >= 4) {
                    try {
                        x = Double.parseDouble(args[2]);
                    } catch (NumberFormatException e) {
                        sender.sendMessage(ChatUtils.getMessage("commands.drop.invalid_number", null).replace("%value%", args[2]));
                        return true;
                    }
                    try {
                        z = Double.parseDouble(args[3]);
                    } catch (NumberFormatException e) {
                        sender.sendMessage(ChatUtils.getMessage("commands.drop.invalid_number", null).replace("%value%", args[3]));
                        return true;
                    }

                    if (sender instanceof Player player) {
                        world = player.getWorld();
                    } else {
                        world = Bukkit.getWorlds().get(0);
                    }
                } else {
                    if (!(sender instanceof Player player)) {
                        sender.sendMessage(ChatUtils.getMessage("commands.drop.only_players", null));
                        return true;
                    }
                    x = player.getLocation().getX();
                    z = player.getLocation().getZ();
                    world = player.getWorld();
                }

                y = world.getHighestBlockYAt((int) x, (int) z);
                Location dropLocation = new Location(world, x, y, z);

                AirDropManager.dropAirdrop(dropLocation, lootId);

                sender.sendMessage(ChatUtils.getMessage("commands.drop.success", null)
                        .replace("%loot%", lootId)
                        .replace("%x%", String.valueOf((int) x))
                        .replace("%y%", String.valueOf(y))
                        .replace("%z%", String.valueOf((int) z)));
            }
            case "give" -> {
                if (args.length < 2) {
                    sender.sendMessage(ChatUtils.getMessage("commands.give.usage", null));
                    return true;
                }

                String itemId = args[1];

                if (!ItemManager.items.keySet().contains(itemId)) {
                    sender.sendMessage(ChatUtils.getMessage("commands.give.invalid_item", null)
                            .replace("%item%", itemId));
                    return true;
                }

                if (args.length == 2) {
                    if (!(sender instanceof Player player)) {
                        sender.sendMessage(ChatUtils.getMessage("commands.give.only_players", null));
                        return true;
                    }

                    player.getInventory().addItem(ItemManager.items.get(itemId).toItemStack());
                    sender.sendMessage(ChatUtils.getMessage("commands.give.success.self", null)
                            .replace("%item%", itemId));

                } else if (args[2].equals("*")) {
                    int count = 0;
                    for (Player target : Bukkit.getOnlinePlayers()) {
                        target.getInventory().addItem(ItemManager.items.get(itemId).toItemStack());
                        count++;
                    }

                    sender.sendMessage(ChatUtils.getMessage("commands.give.success.all", null)
                            .replace("%item%", itemId)
                            .replace("%count%", String.valueOf(count)));

                } else {
                    // Dar a un jugador específico
                    Player target = Bukkit.getPlayerExact(args[2]);

                    if (target == null || !target.isOnline()) {
                        sender.sendMessage(ChatUtils.getMessage("commands.give.not_found", null)
                                .replace("%target%", args[2]));
                        return true;
                    }

                    target.getInventory().addItem(ItemManager.items.get(itemId).toItemStack());
                    sender.sendMessage(ChatUtils.getMessage("commands.give.success.target", null)
                            .replace("%item%", itemId)
                            .replace("%target%", target.getName()));
                }
            }
            case "help" -> {
                List<String> helpMessage = ConfigManager.getMessageConfig().getStringList("commands.help");

                for (String line : helpMessage) {
                    line = ChatUtils.formatColor(line);
                    sender.sendMessage(line);
                }
            }
            case "clear" -> {
                AirDropDropper.clearAllAirdrops(plugin);
                sender.sendMessage(ChatUtils.getMessage("commands.clear.success", null));
            }
            case "reload" -> {
                try {
                    LoadUtils.loadFiles();
                    LootManager.loadTables();
                    ItemManager.init(plugin);
                } catch (Exception e) {
                    sender.sendMessage(ChatUtils.getMessage("commands.reload.error", null));
                    return false;
                }
                sender.sendMessage(ChatUtils.getMessage("commands.reload.success", null));
            }
            default -> sender.sendMessage(ChatUtils.getMessage("commands.usage", null));
        }

        return true;
    }
}
