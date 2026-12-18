package dev.encantamientos;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.bukkit.configuration.file.FileConfiguration;

/** Ajustes del plugin (se leen y se guardan en config.yml). */
final class Settings {
    boolean enabled = true;
    int levelCap = 255;
    boolean curses = false;
    boolean conflicts = false;
    boolean ignoreCreative = true;
    boolean showMessage = true;
    boolean sound = true;
    boolean starterKit = true;
    /** Nivel del objeto en el que pasa a Piedra/Malla, Hierro, Diamante y Netherita. */
    final int[] tierLevels = {5, 10, 20, 35};
    int armorCooldown = 10;
    /** Acciones necesarias para pasar del nivel 0 al 1. */
    int baseActions = 5;
    /** Acciones extra que se piden por cada nivel que ya tiene el objeto. */
    int extraPerLevel = 2;
    final Map<Category, Boolean> categories = new EnumMap<>(Category.class);
    final Set<String> disabled = new HashSet<>();

    void load(FileConfiguration cfg) {
        enabled = cfg.getBoolean("activo", true);
        levelCap = Math.max(1, Math.min(255, cfg.getInt("nivel-maximo", 255)));
        curses = cfg.getBoolean("incluir-maldiciones", false);
        conflicts = cfg.getBoolean("permitir-conflictos", false);
        ignoreCreative = cfg.getBoolean("ignorar-creativo", true);
        showMessage = cfg.getBoolean("mostrar-mensaje", true);
        sound = cfg.getBoolean("sonido", true);
        starterKit = cfg.getBoolean("kit-inicial", true);
        tierLevels[0] = cfg.getInt("mejoras.nivel-piedra", 5);
        tierLevels[1] = cfg.getInt("mejoras.nivel-hierro", 10);
        tierLevels[2] = cfg.getInt("mejoras.nivel-diamante", 20);
        tierLevels[3] = cfg.getInt("mejoras.nivel-netherita", 35);
        normalizeTiers();
        armorCooldown = Math.max(0, cfg.getInt("cooldown-armadura-ticks", 10));
        baseActions = Math.max(1, cfg.getInt("acciones-base", 5));
        extraPerLevel = Math.max(0, cfg.getInt("acciones-extra-por-nivel", 2));
        for (Category c : Category.values()) {
            categories.put(c, cfg.getBoolean("categorias." + c.key, true));
        }
        disabled.clear();
        for (String key : cfg.getStringList("encantamientos-desactivados")) {
            disabled.add(key.toLowerCase(Locale.ROOT));
        }
    }

    void save(FileConfiguration cfg) {
        cfg.set("activo", enabled);
        cfg.set("nivel-maximo", levelCap);
        cfg.set("incluir-maldiciones", curses);
        cfg.set("permitir-conflictos", conflicts);
        cfg.set("ignorar-creativo", ignoreCreative);
        cfg.set("mostrar-mensaje", showMessage);
        cfg.set("sonido", sound);
        cfg.set("kit-inicial", starterKit);
        cfg.set("mejoras.nivel-piedra", tierLevels[0]);
        cfg.set("mejoras.nivel-hierro", tierLevels[1]);
        cfg.set("mejoras.nivel-diamante", tierLevels[2]);
        cfg.set("mejoras.nivel-netherita", tierLevels[3]);
        cfg.set("cooldown-armadura-ticks", armorCooldown);
        cfg.set("acciones-base", baseActions);
        cfg.set("acciones-extra-por-nivel", extraPerLevel);
        for (Category c : Category.values()) {
            cfg.set("categorias." + c.key, category(c));
        }
        cfg.set("encantamientos-desactivados", new ArrayList<>(disabled));
    }

    boolean category(Category c) {
        return categories.getOrDefault(c, true);
    }

    /** Acciones que hacen falta para subir desde el nivel indicado al siguiente. */
    int required(int currentLevel) {
        return Math.max(1, baseActions + extraPerLevel * Math.max(0, currentLevel));
    }

    /** Cada tier debe pedir un nivel mayor que el anterior (y al menos 1). */
    void normalizeTiers() {
        tierLevels[0] = Math.max(1, Math.min(10000, tierLevels[0]));
        for (int i = 1; i < tierLevels.length; i++) {
            tierLevels[i] = Math.max(tierLevels[i - 1] + 1, Math.min(10000, tierLevels[i]));
        }
    }

    /** Tier (0 = madera/cuero ... 4 = netherita) que corresponde a un nivel de objeto. */
    int tierFor(int level) {
        int tier = 0;
        for (int i = 0; i < tierLevels.length; i++) {
            if (level >= tierLevels[i]) {
                tier = i + 1;
            }
        }
        return tier;
    }
}
