package dev.encantamientos;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/** Kit inicial y escalera de materiales (tiers) de sus objetos. */
final class Kit {
    static final String[] TOOL_TIERS = {"WOODEN", "STONE", "IRON", "DIAMOND", "NETHERITE"};
    static final String[] ARMOR_TIERS = {"LEATHER", "CHAINMAIL", "IRON", "DIAMOND", "NETHERITE"};
    static final String[] TOOL_NAMES = {"Madera", "Piedra", "Hierro", "Diamante", "Netherita"};
    static final String[] ARMOR_NAMES = {"Cuero", "Malla", "Hierro", "Diamante", "Netherita"};

    private static final String[] TOOLS = {"PICKAXE", "AXE", "SHOVEL", "SWORD"};
    private static final String[] ARMOR = {"HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS"};
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private Kit() {}

    private static int indexOf(String[] values, String value) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(value)) {
                return i;
            }
        }
        return -1;
    }

    /** Tier (0 a 4) de un objeto de la familia del kit, o -1 si no pertenece. */
    static int tierOf(Material material) {
        String n = material.name();
        for (String piece : TOOLS) {
            if (n.endsWith("_" + piece)) {
                return indexOf(TOOL_TIERS, n.substring(0, n.length() - piece.length() - 1));
            }
        }
        for (String piece : ARMOR) {
            if (n.endsWith("_" + piece)) {
                return indexOf(ARMOR_TIERS, n.substring(0, n.length() - piece.length() - 1));
            }
        }
        return -1;
    }

    /** El mismo tipo de objeto en otro tier (por ejemplo pico de madera -> pico de hierro). */
    static Material atTier(Material material, int tier) {
        if (tier < 0 || tier >= TOOL_TIERS.length) {
            return null;
        }
        String n = material.name();
        for (String piece : TOOLS) {
            if (n.endsWith("_" + piece)) {
                return Material.matchMaterial(TOOL_TIERS[tier] + "_" + piece);
            }
        }
        for (String piece : ARMOR) {
            if (n.endsWith("_" + piece)) {
                return Material.matchMaterial(ARMOR_TIERS[tier] + "_" + piece);
            }
        }
        return null;
    }

    /** Nombre en español del tier de un objeto (Madera, Piedra, Cuero, Malla...). */
    static String tierName(Material material) {
        int tier = tierOf(material);
        if (tier < 0) {
            return "";
        }
        return isArmor(material) ? ARMOR_NAMES[tier] : TOOL_NAMES[tier];
    }

    private static boolean isArmor(Material material) {
        String n = material.name();
        for (String piece : ARMOR) {
            if (n.endsWith("_" + piece)) {
                return true;
            }
        }
        return false;
    }

    /** Entrega el kit: 4 herramientas de madera y armadura completa de cuero (puesta si hay hueco). */
    static void give(Player player, Enchanter enchanter) {
        PlayerInventory inv = player.getInventory();
        List<ItemStack> leftovers = new ArrayList<>();

        for (String piece : TOOLS) {
            Material material = Material.matchMaterial(TOOL_TIERS[0] + "_" + piece);
            if (material != null) {
                leftovers.addAll(inv.addItem(enchanter.starterItem(material)).values());
            }
        }
        for (int i = 0; i < ARMOR.length; i++) {
            Material material = Material.matchMaterial(ARMOR_TIERS[0] + "_" + ARMOR[i]);
            if (material == null) {
                continue;
            }
            ItemStack item = enchanter.starterItem(material);
            ItemStack worn = inv.getItem(ARMOR_SLOTS[i]);
            if (worn == null || worn.getType().isAir()) {
                inv.setItem(ARMOR_SLOTS[i], item);
            } else {
                leftovers.addAll(inv.addItem(item).values());
            }
        }
        for (ItemStack stack : leftovers) {
            player.getWorld().dropItemNaturally(player.getLocation(), stack);
        }
    }
}
