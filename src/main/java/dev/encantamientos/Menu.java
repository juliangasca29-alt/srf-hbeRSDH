package dev.encantamientos;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/** Ventana de control del plugin. */
final class Menu {
    static final int S_POWER = 10;
    static final int S_MSG = 11;
    static final int S_SOUND = 12;
    static final int S_CURSE = 13;
    static final int S_CONFLICT = 14;
    static final int S_CREATIVE = 15;
    static final int S_INFO = 16;
    static final int S_BASE = 19;
    static final int S_EXTRA = 20;
    static final int S_CAT_MINING = 22;
    static final int S_CAT_WEAPONS = 23;
    static final int S_CAT_ARMOR = 24;
    static final int S_CAT_OTHER = 25;
    static final int S_TIER_STONE = 28;
    static final int S_TIER_IRON = 29;
    static final int S_TIER_DIAMOND = 30;
    static final int S_TIER_NETHERITE = 31;
    static final int S_KIT = 33;
    static final int S_GIVE = 34;
    static final int S_CLOSE = 40;

    private Menu() {}

    static void open(Player player, EncantamientosPlugin plugin) {
        MenuHolder holder = new MenuHolder();
        Inventory inv = Bukkit.createInventory(holder, 45, Component.text("Encantamientos por uso"));
        holder.setInventory(inv);
        fill(inv, plugin, player);
        player.openInventory(inv);
    }

    static void fill(Inventory inv, EncantamientosPlugin plugin, Player viewer) {
        Settings s = plugin.settings();
        Enchanter enchanter = plugin.enchanter();

        ItemStack filler = Ui.filler();
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, filler);
        }

        inv.setItem(S_POWER, s.enabled
                ? Ui.item(Material.LIME_DYE, "Plugin: ACTIVADO", NamedTextColor.GREEN,
                        "Clic para detenerlo", "(los objetos dejan de ganar progreso)")
                : Ui.item(Material.RED_DYE, "Plugin: DETENIDO", NamedTextColor.RED,
                        "Clic para iniciarlo"));
        inv.setItem(S_MSG, toggle(Material.OAK_SIGN, "Mensajes en pantalla", s.showMessage,
                "Progreso y subidas de nivel en la barra de acción"));
        inv.setItem(S_SOUND, toggle(Material.NOTE_BLOCK, "Sonido al subir de nivel", s.sound));
        inv.setItem(S_CURSE, toggle(Material.WITHER_ROSE, "Incluir maldiciones", s.curses,
                "Ligadura y desaparición pueden salir"));
        inv.setItem(S_CONFLICT, toggle(Material.ANVIL, "Permitir encantamientos incompatibles", s.conflicts,
                "Por ejemplo Filo junto con Aniquilación"));
        inv.setItem(S_CREATIVE, toggle(Material.GRASS_BLOCK, "Ignorar modo creativo", s.ignoreCreative));

        List<String> info = new ArrayList<>(enchanter.describe(viewer.getInventory().getItemInMainHand()));
        inv.setItem(S_INFO, Ui.item(Material.SPYGLASS, 1, "Objeto en tu mano", NamedTextColor.AQUA, info));

        inv.setItem(S_BASE, Ui.item(Material.CLOCK, Math.min(64, s.baseActions),
                "Acciones para el nivel 1: " + s.baseActions, NamedTextColor.GOLD,
                List.of("Clic izq: +1 · Clic der: -1", "Shift: de 5 en 5")));
        inv.setItem(S_EXTRA, Ui.item(Material.REPEATER, Math.max(1, Math.min(64, s.extraPerLevel)),
                "Acciones extra por nivel: " + s.extraPerLevel, NamedTextColor.GOLD,
                List.of("Clic izq: +1 · Clic der: -1", "Shift: de 5 en 5",
                        "Niveles: " + s.required(0) + ", " + s.required(1) + ", " + s.required(2)
                                + ", " + s.required(3) + "...")));

        inv.setItem(S_CAT_MINING, category(Material.IRON_PICKAXE, Category.MINERIA, s,
                "Pico, hacha, pala, azada, tijeras"));
        inv.setItem(S_CAT_WEAPONS, category(Material.IRON_SWORD, Category.ARMAS, s,
                "Espada, hacha, maza, lanza, tridente, arco, ballesta"));
        inv.setItem(S_CAT_ARMOR, category(Material.IRON_CHESTPLATE, Category.ARMADURA, s,
                "Armadura, élitros y escudo"));
        inv.setItem(S_CAT_OTHER, category(Material.FISHING_ROD, Category.OTROS, s,
                "Caña de pescar, mechero y tijeras al esquilar"));

        inv.setItem(S_TIER_STONE, tier(Material.STONE_PICKAXE, 1, s));
        inv.setItem(S_TIER_IRON, tier(Material.IRON_PICKAXE, 2, s));
        inv.setItem(S_TIER_DIAMOND, tier(Material.DIAMOND_PICKAXE, 3, s));
        inv.setItem(S_TIER_NETHERITE, tier(Material.NETHERITE_PICKAXE, 4, s));

        inv.setItem(S_KIT, toggle(Material.CHEST, "Kit inicial al entrar por primera vez", s.starterKit,
                "Herramientas de madera y armadura de cuero"));
        inv.setItem(S_GIVE, Ui.item(Material.LEATHER_CHESTPLATE, "Darme el kit ahora", NamedTextColor.AQUA,
                "Te entrega el kit inicial a ti"));

        inv.setItem(S_CLOSE, Ui.item(Material.BARRIER, "Cerrar", NamedTextColor.GRAY));
    }

    private static ItemStack toggle(Material material, String name, boolean on, String... lore) {
        List<String> lines = new ArrayList<>(List.of(lore));
        lines.add(on ? "Activado · clic para desactivar" : "Desactivado · clic para activar");
        return Ui.item(material, 1, name, on ? NamedTextColor.GREEN : NamedTextColor.RED, lines);
    }

    private static ItemStack category(Material icon, Category category, Settings s, String description) {
        boolean on = s.category(category);
        return Ui.item(icon, 1, category.label + ": " + (on ? "SÍ" : "NO"),
                on ? NamedTextColor.GREEN : NamedTextColor.RED,
                List.of(description, on ? "Clic para desactivar" : "Clic para activar"));
    }

    /** Botón de un tier: tier 1 = Piedra/Malla ... tier 4 = Netherita. */
    private static ItemStack tier(Material icon, int tier, Settings s) {
        int level = s.tierLevels[tier - 1];
        return Ui.item(icon, 1,
                "Mejora a " + Kit.TOOL_NAMES[tier] + " / " + Kit.ARMOR_NAMES[tier] + ": nivel " + level,
                NamedTextColor.AQUA,
                List.of("Herramientas: " + Kit.TOOL_NAMES[tier - 1] + " → " + Kit.TOOL_NAMES[tier],
                        "Armadura: " + Kit.ARMOR_NAMES[tier - 1] + " → " + Kit.ARMOR_NAMES[tier],
                        "Clic izq: +1 · Clic der: -1 · Shift: de 5 en 5"));
    }
}
