package dev.drygo.XAirDrops.Item.Models;

import dev.drygo.XAirDrops.Utils.ChatUtils;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class CustomItem {

    private static Logger logger;
    private final Material material;
    private final String name;
    private final List<String> lore;
    private final String customModelData;
    private final Map<String, Integer> enchants;
    private final Map<String, AttributeData> attributes;
    private final int amount;

    public CustomItem(Material material, String name, List<String> lore, String customModelData,
                      Map<String, Integer> enchants, Map<String, AttributeData> attributes, int amount) {
        this.material = material;
        this.name = name;
        this.lore = lore;
        this.customModelData = customModelData;
        this.enchants = enchants;
        this.attributes = attributes;
        this.amount = amount;
    }

    public static void init(JavaPlugin plugin) {
        logger = plugin.getLogger();
    }

    public static CustomItem fromConfig(ConfigurationSection sec) {
        Material material = Material.matchMaterial(sec.getString("material", "STONE"));
        String name = sec.getString("name", null);
        List<String> lore = sec.getStringList("lore");
        String cmd = sec.getString("custom_model_data", "none");
        int amount = sec.getInt("amount", 1);

        // Cargar enchants
        Map<String, Integer> enchants = new HashMap<>();
        if (sec.isConfigurationSection("enchants")) {
            for (String ench : sec.getConfigurationSection("enchants").getKeys(false)) {
                enchants.put(ench, sec.getInt("enchants." + ench));
            }
        }

        // Cargar atributos
        Map<String, AttributeData> attributes = new HashMap<>();
        if (sec.isConfigurationSection("attributes")) {
            for (String attr : sec.getConfigurationSection("attributes").getKeys(false)) {
                ConfigurationSection attrSec = sec.getConfigurationSection("attributes." + attr);
                double amount_attr = attrSec.getDouble("amount", 0.0);
                String operation = attrSec.getString("operation", "ADD_NUMBER");
                String slot = attrSec.getString("slot", "ANY");

                attributes.put(attr, new AttributeData(amount_attr, operation, slot));
            }
        }

        return new CustomItem(material, name, lore, cmd, enchants, attributes, amount);
    }

    public ItemStack toItemStack() {
        ItemStack item = new ItemStack(material, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        // Nombre y lore
        if (name != null) meta.setDisplayName(ChatUtils.formatColor(name));
        if (lore != null && !lore.isEmpty()) {
            List<String> loreToSet = new ArrayList<>();
            for (String l : lore) {
                loreToSet.add(ChatUtils.formatColor(l));
            }
            meta.setLore(loreToSet);
        }

        // Atributos
        Registry<Attribute> attributeRegistry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ATTRIBUTE);

        attributes.forEach((attrName, attrData) -> {
            try {
                // Usar Registry para obtener el atributo (reemplaza valueOf deprecado)
                NamespacedKey attrKey = NamespacedKey.minecraft(attrName.toLowerCase().replace("generic_", ""));
                Attribute attribute = attributeRegistry.get(attrKey);

                if (attribute == null) {
                    if (logger != null) {
                        logger.warning("Atributo no encontrado: " + attrName);
                    }
                    return;
                }

                // Convertir slot a EquipmentSlotGroup
                EquipmentSlotGroup slotGroup = parseSlotGroup(attrData.slot);

                // Convertir operation
                AttributeModifier.Operation operation = parseOperation(attrData.operation);

                // Crear NamespacedKey para el modifier
                NamespacedKey modifierKey = new NamespacedKey("xairdrops", attrName.toLowerCase());

                // Crear el AttributeModifier
                AttributeModifier modifier = new AttributeModifier(
                        modifierKey,
                        attrData.amount,
                        operation,
                        slotGroup
                );

                meta.addAttributeModifier(attribute, modifier);
            } catch (Exception e) {
                if (logger != null) {
                    logger.warning("Error al cargar atributo " + attrName + ": " + e.getMessage());
                }
            }
        });

        item.setItemMeta(meta);

        // Custom Model Data
        if (!customModelData.equals("none")) {
            item.setData(DataComponentTypes.CUSTOM_MODEL_DATA,
                    CustomModelData.customModelData().addString(customModelData).build());
        }

        // Enchantments
        enchants.forEach((ench, lvl) -> {
            Enchantment e = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft(ench.toLowerCase()));
            if (e != null) item.addUnsafeEnchantment(e, lvl);
        });

        return item;
    }

    private EquipmentSlotGroup parseSlotGroup(String slot) {
        // Usar los valores estáticos en lugar de valueOf
        switch (slot.toUpperCase()) {
            case "MAINHAND":
            case "MAIN_HAND":
                return EquipmentSlotGroup.MAINHAND;
            case "OFFHAND":
            case "OFF_HAND":
                return EquipmentSlotGroup.OFFHAND;
            case "HAND":
                return EquipmentSlotGroup.HAND;
            case "FEET":
            case "BOOTS":
                return EquipmentSlotGroup.FEET;
            case "LEGS":
            case "LEGGINGS":
                return EquipmentSlotGroup.LEGS;
            case "CHEST":
            case "CHESTPLATE":
                return EquipmentSlotGroup.CHEST;
            case "HEAD":
            case "HELMET":
                return EquipmentSlotGroup.HEAD;
            case "ARMOR":
                return EquipmentSlotGroup.ARMOR;
            case "BODY":
                return EquipmentSlotGroup.BODY;
            case "ANY":
            default:
                return EquipmentSlotGroup.ANY;
        }
    }

    private AttributeModifier.Operation parseOperation(String operation) {
        switch (operation.toUpperCase()) {
            case "ADD_NUMBER":
            case "ADDITION":
                return AttributeModifier.Operation.ADD_NUMBER;
            case "ADD_SCALAR":
            case "MULTIPLY_BASE":
                return AttributeModifier.Operation.ADD_SCALAR;
            case "MULTIPLY_SCALAR_1":
            case "MULTIPLY_TOTAL":
                return AttributeModifier.Operation.MULTIPLY_SCALAR_1;
            default:
                return AttributeModifier.Operation.ADD_NUMBER;
        }
    }

    // Clase interna para almacenar datos de atributos
    public static class AttributeData {
        private final double amount;
        private final String operation;
        private final String slot;

        public AttributeData(double amount, String operation, String slot) {
            this.amount = amount;
            this.operation = operation;
            this.slot = slot;
        }
    }
}