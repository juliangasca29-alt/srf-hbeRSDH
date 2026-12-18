package dev.encantamientos;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/** Cuenta las acciones de cada objeto y, al subir de nivel, le agrega un encantamiento aleatorio. */
final class Enchanter {
    record Applied(Enchantment enchantment, int level) {}

    private static final String LEVEL_LINE = "\u2726 Nivel";

    private final Settings settings;
    private final ProgressStore store;
    private final NamespacedKey idKey;
    private final NamespacedKey levelKey;
    private final NamespacedKey starterKey;
    private final Random random = new Random();
    private final Map<UUID, Integer> armorTicks = new HashMap<>();

    Enchanter(EncantamientosPlugin plugin, Settings settings, ProgressStore store) {
        this.settings = settings;
        this.store = store;
        this.idKey = new NamespacedKey(plugin, "id");
        this.levelKey = new NamespacedKey(plugin, "nivel");
        this.starterKey = new NamespacedKey(plugin, "inicial");
    }

    // ------------------------------------------------------------------ permisos

    boolean canUse(Player player, Category category) {
        if (!settings.enabled || !settings.category(category) || !player.hasPermission("encantamientos.usar")) {
            return false;
        }
        GameMode mode = player.getGameMode();
        if (mode == GameMode.SPECTATOR) {
            return false;
        }
        return !(settings.ignoreCreative && mode == GameMode.CREATIVE);
    }

    // ------------------------------------------------------------------ acciones

    /** Cuenta una acción del objeto que el jugador lleva en esa ranura. */
    void apply(Player player, EquipmentSlot slot, Category category) {
        if (slot == null || !canUse(player, category)) {
            return;
        }
        ItemStack item = player.getInventory().getItem(slot);
        if (item == null || item.getType().isAir()) {
            return;
        }
        ItemStack result = advance(player, item);
        if (result != null) {
            player.getInventory().setItem(slot, result);
        }
    }

    /** Igual que apply, pero para un ítem suelto (el tridente lanzado). Devuelve el ítem a usar o null si no cambió. */
    ItemStack applyToStack(Player player, ItemStack item, Category category) {
        if (!canUse(player, category) || item == null || item.getType().isAir()) {
            return null;
        }
        return advance(player, item);
    }

    /** Cuenta una acción de cada pieza de armadura puesta, respetando la pausa. */
    void applyArmor(Player player) {
        if (!canUse(player, Category.ARMADURA)) {
            return;
        }
        int now = Bukkit.getCurrentTick();
        Integer last = armorTicks.get(player.getUniqueId());
        if (last != null && now - last < settings.armorCooldown) {
            return;
        }
        armorTicks.put(player.getUniqueId(), now);
        for (EquipmentSlot slot : new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack item = player.getInventory().getItem(slot);
            if (item != null && Items.isArmor(item.getType())) {
                apply(player, slot, Category.ARMADURA);
            }
        }
    }

    void forget(UUID id) {
        armorTicks.remove(id);
    }

    /**
     * Suma una acción al objeto. Devuelve el ítem que hay que dejar en su ranura
     * (cambia al ponerle identificador por primera vez, al subir de nivel o al mejorar de material)
     * o null si no hay nada que escribir.
     */
    private ItemStack advance(Player player, ItemStack item) {
        String id = readId(item);
        boolean firstUse = id == null;
        if (firstUse) {
            id = UUID.randomUUID().toString();
        }
        int level = readLevel(item);
        int required = settings.required(level);
        int progress = store.get(id) + 1;

        if (progress < required) {
            store.set(id, progress);
            if (firstUse) {
                writeData(item, id, level);
            }
            showProgress(player, level, progress, required);
            return firstUse ? item : null;
        }

        store.remove(id);
        int newLevel = level + 1;
        Applied applied = enchantStack(item);
        writeData(item, id, newLevel);
        ItemStack result = upgrade(item, newLevel);
        String tier = result != item ? Kit.tierName(result.getType()) : null;
        levelUp(player, newLevel, applied, tier);
        return result;
    }

    // ------------------------------------------------------------------ kit inicial

    /** Crea un objeto del kit inicial: lleva marca de kit, identificador y nivel 0. */
    ItemStack starterItem(Material material) {
        ItemStack item = new ItemStack(material);
        item.editMeta(meta -> meta.getPersistentDataContainer().set(starterKey, PersistentDataType.BYTE, (byte) 1));
        writeData(item, UUID.randomUUID().toString(), 0);
        return item;
    }

    private boolean isStarter(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(starterKey, PersistentDataType.BYTE);
    }

    /** Mejora el material de un objeto del kit según su nivel. Devuelve el mismo ítem si no cambia. */
    private ItemStack upgrade(ItemStack item, int newLevel) {
        if (!isStarter(item)) {
            return item;
        }
        int current = Kit.tierOf(item.getType());
        int target = settings.tierFor(newLevel);
        if (current < 0 || target <= current) {
            return item;
        }
        Material next = Kit.atTier(item.getType(), target);
        if (next == null) {
            return item;
        }
        ItemStack result = item.withType(next);
        result.editMeta(meta -> {
            if (meta instanceof Damageable damageable) {
                damageable.setDamage(0);
            }
        });
        return result;
    }

    // ------------------------------------------------------------------ datos del objeto

    private String readId(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        return meta.getPersistentDataContainer().get(idKey, PersistentDataType.STRING);
    }

    private int readLevel(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return 0;
        }
        Integer level = meta.getPersistentDataContainer().get(levelKey, PersistentDataType.INTEGER);
        return level == null ? 0 : level;
    }

    /** Escribe el identificador y el nivel en el objeto y deja una línea "Nivel N" en la descripción. */
    private void writeData(ItemStack item, String id, int level) {
        item.editMeta(meta -> {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(idKey, PersistentDataType.STRING, id);
            pdc.set(levelKey, PersistentDataType.INTEGER, level);

            List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
            lore.removeIf(line -> PlainTextComponentSerializer.plainText().serialize(line).startsWith(LEVEL_LINE));
            if (level > 0) {
                lore.add(Component.text(LEVEL_LINE + " " + level, NamedTextColor.GOLD)
                        .decoration(TextDecoration.ITALIC, false));
            }
            meta.lore(lore.isEmpty() ? null : lore);
        });
    }

    /** Texto con el nivel y el progreso de un objeto (para el menú y el comando). */
    List<String> describe(ItemStack item) {
        List<String> lines = new ArrayList<>();
        if (item == null || item.getType().isAir() || !Items.isSupported(item.getType())) {
            lines.add("Sostén una herramienta, arma o armadura.");
            return lines;
        }
        String id = readId(item);
        int level = readLevel(item);
        int progress = id == null ? 0 : store.get(id);
        lines.add("Nivel: " + level);
        lines.add("Progreso: " + progress + " / " + settings.required(level));
        return lines;
    }

    // ------------------------------------------------------------------ encantamientos

    private Applied enchantStack(ItemStack item) {
        Applied applied = choose(item);
        if (applied != null) {
            item.editMeta(meta -> meta.addEnchant(applied.enchantment(), applied.level(), true));
        }
        return applied;
    }

    private Applied choose(ItemStack item) {
        Map<Enchantment, Integer> current = item.getEnchantments();
        List<Enchantment> options = new ArrayList<>();
        List<Enchantment> noBenefit = new ArrayList<>();

        for (Enchantment enchantment : RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT)) {
            if (!enchantment.canEnchantItem(item)) {
                continue;
            }
            if (settings.disabled.contains(enchantment.getKey().asString())) {
                continue;
            }
            if (!settings.curses && enchantment.isCursed()) {
                continue;
            }
            int level = current.getOrDefault(enchantment, 0);
            if (level >= settings.levelCap) {
                continue;
            }
            if (level == 0 && !settings.conflicts && conflictsWithAny(enchantment, current)) {
                continue;
            }
            if (level > 0 && enchantment.getMaxLevel() <= 1) {
                noBenefit.add(enchantment);
                continue;
            }
            options.add(enchantment);
        }

        List<Enchantment> pool = options.isEmpty() ? noBenefit : options;
        if (pool.isEmpty()) {
            return null;
        }
        Enchantment chosen = pool.get(random.nextInt(pool.size()));
        return new Applied(chosen, current.getOrDefault(chosen, 0) + 1);
    }

    private boolean conflictsWithAny(Enchantment candidate, Map<Enchantment, Integer> current) {
        for (Enchantment existing : current.keySet()) {
            if (!existing.equals(candidate) && candidate.conflictsWith(existing)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ avisos

    private void showProgress(Player player, int level, int progress, int required) {
        if (!settings.showMessage) {
            return;
        }
        player.sendActionBar(Component.text("\u2692 Nivel " + level + " \u00b7 " + progress + "/" + required,
                NamedTextColor.GRAY));
    }

    private void levelUp(Player player, int newLevel, Applied applied, String tier) {
        if (settings.sound) {
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.6f, 1.4f);
        }
        if (!settings.showMessage) {
            return;
        }
        Component text = Component.text("\u2726 \u00a1Nivel " + newLevel + "! ", NamedTextColor.GOLD);
        if (applied != null) {
            text = text.append(applied.enchantment().displayName(applied.level()));
        } else {
            text = text.append(Component.text("(sin más encantamientos disponibles)", NamedTextColor.GRAY));
        }
        if (tier != null) {
            text = text.append(Component.text(" \u00b7 \u2b06 " + tier, NamedTextColor.AQUA));
        }
        player.sendActionBar(text);
    }
}
