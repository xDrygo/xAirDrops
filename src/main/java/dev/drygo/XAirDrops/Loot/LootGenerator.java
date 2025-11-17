package dev.drygo.XAirDrops.Loot;

import dev.drygo.XAirDrops.XAirDrops;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class LootGenerator {

    public static List<ItemStack> generate(LootTable table) {
        List<ItemStack> items = new ArrayList<>();
        List<LootEntry> entries = table.getEntries();

        int count = ThreadLocalRandom.current().nextInt(table.getMinItems(), table.getMaxItems() + 1);
        int totalWeight = entries.stream().mapToInt(LootEntry::getWeight).sum();

        for (int i = 0; i < count; i++) {
            int r = ThreadLocalRandom.current().nextInt(totalWeight);
            int current = 0;

            for (LootEntry entry : entries) {
                current += entry.getWeight();
                if (r < current) {
                    ItemStack item = entry.generate();
                    if (item != null) {
                        items.add(item);
                    }
                    break;
                }
            }
        }

        return filterArmorAndTools(items);
    }

    private static List<ItemStack> filterArmorAndTools(List<ItemStack> items) {
        List<ItemStack> filtered = new ArrayList<>();
        Set<String> seenTypes = new HashSet<>();
        int armorToolCount = 0;
        int maxArmorTools = 3;

        for (ItemStack item : items) {
            if (item == null || item.getType() == Material.AIR) continue;

            String itemType = getItemType(item.getType());

            if (!itemType.equals("OTHER")) {
                if (armorToolCount >= maxArmorTools) {
                    continue;
                }

                if (seenTypes.contains(itemType)) {
                    continue;
                }

                seenTypes.add(itemType);
                armorToolCount++;
                filtered.add(item);
            } else {
                filtered.add(item);
            }
        }

        return filtered;
    }

    private static String getItemType(Material material) {
        String name = material.name();

        if (name.endsWith("_HELMET")) return "HELMET";
        if (name.endsWith("_CHESTPLATE")) return "CHESTPLATE";
        if (name.endsWith("_LEGGINGS")) return "LEGGINGS";
        if (name.endsWith("_BOOTS")) return "BOOTS";
        if (name.endsWith("_SWORD")) return "SWORD";
        if (name.endsWith("_PICKAXE")) return "PICKAXE";
        if (name.endsWith("_AXE") && !name.equals("BRUSH")) return "AXE";
        if (name.endsWith("_SHOVEL")) return "SHOVEL";
        if (name.endsWith("_HOE")) return "HOE";
        if (name.endsWith("POPPED_CHORUS_FRUIT")) return "POPPED_CHORUS_FRUIT";

        return "OTHER";
    }
}