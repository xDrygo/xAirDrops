package dev.drygo.XAirDrops.Loot;

import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.List;

public class LootTable {
    private final List<LootEntry> entries = new ArrayList<>();
    private final int minItems, maxItems;

    public LootTable(List<LootEntry> entries, int minItems, int maxItems) {
        this.entries.addAll(entries);
        this.minItems = minItems;
        this.maxItems = maxItems;
    }

    public static LootTable load(YamlConfiguration yml) {
        List<LootEntry> entries = new ArrayList<>();
        for (var e : yml.getMapList("table.entries")) {
            entries.add(LootEntry.fromConfig(e));
        }
        int min = yml.getInt("table.min-items", 1);
        int max = yml.getInt("table.max-items", 3);
        return new LootTable(entries, min, max);
    }

    public List<LootEntry> getEntries() { return entries; }
    public int getMinItems() { return minItems; }
    public int getMaxItems() { return maxItems; }
}
