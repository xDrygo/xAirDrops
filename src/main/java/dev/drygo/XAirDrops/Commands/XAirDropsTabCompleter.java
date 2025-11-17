package dev.drygo.XAirDrops.Commands;

import dev.drygo.XAirDrops.Item.Managers.ItemManager;
import dev.drygo.XAirDrops.Loot.LootManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class XAirDropsTabCompleter implements TabCompleter {

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender,
                                                @NotNull Command command,
                                                @NotNull String alias,
                                                @NotNull String[] args) {

        // No permisos → nada
        if (!sender.isOp()) return Collections.emptyList();

        List<String> completions = new ArrayList<>();

        switch (args.length) {
            case 1 -> {
                completions.add("drop");
                completions.add("give");
                completions.add("clear");
                completions.add("reload");
                completions.add("help");
            }

            case 2 -> {
                if (args[0].equalsIgnoreCase("drop")) {
                    completions.addAll(LootManager.getTableNames());
                }
                if (args[0].equalsIgnoreCase("give")) {
                    completions.addAll(ItemManager.items.keySet());
                }
            }

            case 3 -> {
                if (args[0].equalsIgnoreCase("drop")) {
                    if (sender instanceof Player player) {
                        completions.add(String.valueOf(player.getLocation().getBlockX()));
                    } else {
                        completions.add("<x>");
                    }
                }
                if (args[0].equalsIgnoreCase("give")) {
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        completions.add(p.getName());
                    }
                    completions.add("*");
                }
            }

            case 4 -> {
                if (args[0].equalsIgnoreCase("drop")) {
                    if (sender instanceof Player player) {
                        completions.add(String.valueOf(player.getLocation().getBlockZ()));
                    } else {
                        completions.add("<z>");
                    }
                }
            }
        }

        // Filtrar coincidencias parciales
        String lastArg = args[args.length - 1].toLowerCase();
        completions.removeIf(s -> !s.toLowerCase().startsWith(lastArg));

        return completions;
    }
}
