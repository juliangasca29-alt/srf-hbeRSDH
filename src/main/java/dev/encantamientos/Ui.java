package dev.encantamientos;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

final class Ui {
    private Ui() {}

    static ItemStack filler() {
        ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        item.editMeta(meta -> meta.displayName(Component.empty()));
        return item;
    }

    static ItemStack item(Material material, int amount, String name, NamedTextColor color, List<String> lore) {
        ItemStack item = new ItemStack(material, Math.max(1, Math.min(64, amount)));
        item.editMeta(meta -> {
            meta.displayName(Msg.plain(name, color));
            if (!lore.isEmpty()) {
                List<Component> lines = new ArrayList<>();
                for (String line : lore) {
                    lines.add(Msg.plain(line, NamedTextColor.GRAY));
                }
                meta.lore(lines);
            }
        });
        return item;
    }

    static ItemStack item(Material material, String name, NamedTextColor color, String... lore) {
        return item(material, 1, name, color, List.of(lore));
    }
}
