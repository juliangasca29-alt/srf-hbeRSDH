package dev.encantamientos;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Guarda el progreso de cada objeto fuera del objeto, así no cambia el ítem (ni se repite la
 * animación de "re-equipar") en cada bloque minado. Solo el nivel se escribe en el objeto.
 */
final class ProgressStore {
    private final File file;
    private final Logger logger;
    private final Map<String, Integer> map = new HashMap<>();
    private boolean dirty;

    ProgressStore(File dataFolder, Logger logger) {
        this.file = new File(dataFolder, "progreso.yml");
        this.logger = logger;
    }

    void load() {
        map.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("p");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            map.put(key, section.getInt(key));
        }
    }

    int get(String id) {
        return map.getOrDefault(id, 0);
    }

    void set(String id, int value) {
        map.put(id, value);
        dirty = true;
    }

    void remove(String id) {
        if (map.remove(id) != null) {
            dirty = true;
        }
    }

    void save() {
        if (!dirty) {
            return;
        }
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            yaml.set("p." + entry.getKey(), entry.getValue());
        }
        try {
            yaml.save(file);
            dirty = false;
        } catch (IOException ex) {
            logger.warning("No se pudo guardar progreso.yml: " + ex.getMessage());
        }
    }
}
