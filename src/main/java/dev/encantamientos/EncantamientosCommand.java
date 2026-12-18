package dev.encantamientos;

import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.Bukkit;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

/** /encantamientos [menu|estado|activar|desactivar|info|recargar] */
final class EncantamientosCommand implements TabExecutor {
    private static final List<String> SUBS = List.of("menu", "estado", "activar", "desactivar", "info", "kit", "recargar");

    private final EncantamientosPlugin plugin;

    EncantamientosCommand(EncantamientosPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(Msg.PERM)) {
            Msg.send(sender, "No tienes permiso para usar este comando.", NamedTextColor.RED);
            return true;
        }
        Settings s = plugin.settings();
        String sub = args.length == 0 ? "menu" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "menu" -> {
                if (sender instanceof Player player) {
                    Menu.open(player, plugin);
                } else {
                    Msg.send(sender, "Solo un jugador puede abrir ventanas.", NamedTextColor.RED);
                }
            }
            case "estado" -> Msg.send(sender, "Plugin " + (s.enabled ? "activado" : "detenido")
                    + " · nivel 1: " + s.required(0) + " acciones, nivel 2: " + s.required(1)
                    + ", nivel 3: " + s.required(2) + "...", NamedTextColor.GRAY);
            case "activar" -> {
                s.enabled = true;
                plugin.saveSettings();
                Msg.send(sender, "Plugin activado.", NamedTextColor.GREEN);
            }
            case "desactivar" -> {
                s.enabled = false;
                plugin.saveSettings();
                Msg.send(sender, "Plugin detenido.", NamedTextColor.RED);
            }
            case "info" -> {
                if (sender instanceof Player player) {
                    for (String line : plugin.enchanter().describe(player.getInventory().getItemInMainHand())) {
                        Msg.send(sender, line, NamedTextColor.AQUA);
                    }
                } else {
                    Msg.send(sender, "Solo un jugador puede usar este subcomando.", NamedTextColor.RED);
                }
            }
            case "kit" -> {
                Player target = args.length > 1 ? Bukkit.getPlayerExact(args[1])
                        : (sender instanceof Player self ? self : null);
                if (target == null) {
                    Msg.send(sender, "Uso: /" + label + " kit [jugador] (el jugador debe estar conectado)",
                            NamedTextColor.GRAY);
                } else {
                    Kit.give(target, plugin.enchanter());
                    Msg.send(sender, "Kit inicial entregado a " + target.getName() + ".", NamedTextColor.GREEN);
                }
            }
            case "recargar" -> {
                plugin.reload();
                Msg.send(sender, "Configuración recargada.", NamedTextColor.GREEN);
            }
            default -> Msg.send(sender, "Uso: /" + label + " [" + String.join("|", SUBS) + "]", NamedTextColor.GRAY);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(Msg.PERM)) {
            return List.of();
        }
        if (args.length == 1) {
            String p = args[0].toLowerCase(Locale.ROOT);
            return SUBS.stream().filter(s -> s.startsWith(p)).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("kit")) {
            String p = args[1].toLowerCase(Locale.ROOT);
            return Bukkit.getOnlinePlayers().stream().map(Player::getName)
                    .filter(n -> n.toLowerCase(Locale.ROOT).startsWith(p)).toList();
        }
        return List.of();
    }
}
