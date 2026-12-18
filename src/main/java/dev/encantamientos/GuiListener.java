package dev.encantamientos;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

final class GuiListener implements Listener {
    private final EncantamientosPlugin plugin;

    GuiListener(EncantamientosPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder(false) instanceof MenuHolder) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        Inventory top = e.getView().getTopInventory();
        InventoryHolder holder = top.getHolder(false);
        if (!(holder instanceof MenuHolder)) {
            return;
        }
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!player.hasPermission(Msg.PERM)) {
            player.closeInventory();
            return;
        }
        int slot = e.getRawSlot();
        if (slot < 0 || slot >= top.getSize()) {
            return;
        }
        Settings s = plugin.settings();
        int step = e.isShiftClick() ? 5 : 1;
        int delta = e.isRightClick() ? -step : step;

        switch (slot) {
            case Menu.S_POWER -> s.enabled = !s.enabled;
            case Menu.S_MSG -> s.showMessage = !s.showMessage;
            case Menu.S_SOUND -> s.sound = !s.sound;
            case Menu.S_CURSE -> s.curses = !s.curses;
            case Menu.S_CONFLICT -> s.conflicts = !s.conflicts;
            case Menu.S_CREATIVE -> s.ignoreCreative = !s.ignoreCreative;
            case Menu.S_BASE -> s.baseActions = Math.max(1, Math.min(10000, s.baseActions + delta));
            case Menu.S_EXTRA -> s.extraPerLevel = Math.max(0, Math.min(10000, s.extraPerLevel + delta));
            case Menu.S_CAT_MINING -> toggle(s, Category.MINERIA);
            case Menu.S_CAT_WEAPONS -> toggle(s, Category.ARMAS);
            case Menu.S_CAT_ARMOR -> toggle(s, Category.ARMADURA);
            case Menu.S_CAT_OTHER -> toggle(s, Category.OTROS);
            case Menu.S_TIER_STONE -> changeTier(s, 0, delta);
            case Menu.S_TIER_IRON -> changeTier(s, 1, delta);
            case Menu.S_TIER_DIAMOND -> changeTier(s, 2, delta);
            case Menu.S_TIER_NETHERITE -> changeTier(s, 3, delta);
            case Menu.S_KIT -> s.starterKit = !s.starterKit;
            case Menu.S_GIVE -> {
                Kit.give(player, plugin.enchanter());
                Msg.send(player, "Kit inicial entregado.", NamedTextColor.GREEN);
            }
            case Menu.S_INFO -> { }
            case Menu.S_CLOSE -> {
                Bukkit.getScheduler().runTask(plugin, () -> player.closeInventory());
                return;
            }
            default -> {
                return;
            }
        }
        plugin.saveSettings();
        Menu.fill(top, plugin, player);
    }

    private static void toggle(Settings s, Category category) {
        s.categories.put(category, !s.category(category));
    }

    /** Cambia el nivel de un tier; cada tier siempre pide más nivel que el anterior. */
    private static void changeTier(Settings s, int index, int delta) {
        s.tierLevels[index] += delta;
        s.normalizeTiers();
    }
}
