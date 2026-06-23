package bm.b0b0b0.SoulRecycle.util;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class MaterialDisplay {

    private static final TextColor ACCENT = TextColor.color(0xB865FF);
    private static final TextColor ID_KEY = TextColor.color(0x9B7EDE);

    private MaterialDisplay() {
    }

    public static List<Component> previewHeaderLines(ItemStack stack) {
        List<Component> lines = new ArrayList<>(4);
        lines.add(Component.empty());
        lines.add(previewNameLine(stack));
        lines.add(previewIdLine(stack.getType()));
        lines.add(Component.empty());
        return lines;
    }

    public static List<Component> previewHeaderLines(Material material) {
        List<Component> lines = new ArrayList<>(4);
        lines.add(Component.empty());
        lines.add(previewNameLine(material));
        lines.add(previewIdLine(material));
        lines.add(Component.empty());
        return lines;
    }

    private static Component previewNameLine(ItemStack stack) {
        ItemMeta meta = stack.getItemMeta();
        if (meta != null && meta.hasDisplayName()) {
            Component custom = meta.displayName();
            if (custom != null) {
                return Component.text("◆ ", ACCENT).append(custom);
            }
        }
        return previewNameLine(stack.getType());
    }

    private static Component previewNameLine(Material material) {
        return Component.text("◆ ", ACCENT)
                .append(Component.translatable(material.translationKey()).color(NamedTextColor.WHITE));
    }

    private static Component previewIdLine(Material material) {
        String key = material.getKey().toString();
        int colon = key.indexOf(':');
        if (colon >= 0) {
            return Component.text("   ⌁ ", NamedTextColor.GRAY)
                    .append(Component.text(key.substring(0, colon + 1), NamedTextColor.GRAY))
                    .append(Component.text(key.substring(colon + 1), ID_KEY));
        }
        return Component.text("   ⌁ ", NamedTextColor.GRAY)
                .append(Component.text(key, ID_KEY));
    }
}
