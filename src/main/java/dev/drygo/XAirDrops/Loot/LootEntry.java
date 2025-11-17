package dev.drygo.XAirDrops.Loot;

import dev.drygo.XAirDrops.Item.Managers.ItemManager;
import dev.drygo.XAirDrops.Utils.DebugUtils;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class LootEntry {
    private final String itemId;
    private final int weight;
    private final int minAmount;
    private final int maxAmount;

    public LootEntry(String itemId, int weight, int minAmount, int maxAmount) {
        this.itemId = itemId;
        this.weight = weight;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
    }

    public static LootEntry fromConfig(Map<?, ?> map) {
        String item = (String) map.get("item");

        int weight = map.get("weight") != null ? ((Number) map.get("weight")).intValue() : 1;

        Map<?, ?> amount = (Map<?, ?>) map.get("amount");
        int min = 1, max = 1;
        if (amount != null) {
            min = amount.get("min") != null ? ((Number) amount.get("min")).intValue() : 1;
            max = amount.get("max") != null ? ((Number) amount.get("max")).intValue() : 1;
        }

        return new LootEntry(item, weight, min, max);
    }

    public ItemStack generate() {
        ItemStack base = ItemManager.getItem(itemId);
        if (base == null) {
            DebugUtils.debug("ERROR: ItemManager.getItem(\"" + itemId + "\") devolvió null");
            return null;
        }
        int amount = ThreadLocalRandom.current().nextInt(minAmount, maxAmount + 1);
        base.setAmount(amount);
        return base;
    }

    public int getWeight() { return weight; }
}
