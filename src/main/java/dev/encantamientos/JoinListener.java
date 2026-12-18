package dev.encantamientos;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/** Entrega el kit inicial a quien entra por primera vez al mundo. */
final class JoinListener implements Listener {
    private final EncantamientosPlugin plugin;

    JoinListener(EncantamientosPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        if (player.hasPlayedBefore() || !plugin.settings().starterKit) {
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                Kit.give(player, plugin.enchanter());
            }
        });
    }
}
