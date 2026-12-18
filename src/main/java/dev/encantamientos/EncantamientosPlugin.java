package dev.encantamientos;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class EncantamientosPlugin extends JavaPlugin {
    private Settings settings;
    private ProgressStore store;
    private Enchanter enchanter;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        settings = new Settings();
        settings.load(getConfig());

        store = new ProgressStore(getDataFolder(), getLogger());
        store.load();

        enchanter = new Enchanter(this, settings, store);

        getServer().getPluginManager().registerEvents(new UseListener(this, enchanter), this);
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getServer().getPluginManager().registerEvents(new JoinListener(this), this);

        PluginCommand command = getCommand("encantamientos");
        if (command != null) {
            EncantamientosCommand handler = new EncantamientosCommand(this);
            command.setExecutor(handler);
            command.setTabCompleter(handler);
        }

        // Guarda el progreso cada 5 minutos.
        Bukkit.getScheduler().runTaskTimer(this, () -> store.save(), 6000L, 6000L);
    }

    @Override
    public void onDisable() {
        if (store != null) {
            store.save();
        }
    }

    Settings settings() {
        return settings;
    }

    Enchanter enchanter() {
        return enchanter;
    }

    /** Guarda los ajustes actuales en config.yml. */
    void saveSettings() {
        settings.save(getConfig());
        saveConfig();
    }

    void reload() {
        reloadConfig();
        settings.load(getConfig());
    }
}
