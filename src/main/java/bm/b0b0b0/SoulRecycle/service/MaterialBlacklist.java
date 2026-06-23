package bm.b0b0b0.SoulRecycle.service;

import bm.b0b0b0.SoulRecycle.config.settings.MaterialBlacklistSettings;
import bm.b0b0b0.SoulRecycle.util.MaterialParser;
import java.util.EnumSet;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class MaterialBlacklist {

    private EnumSet<Material> blocked = EnumSet.noneOf(Material.class);

    public MaterialBlacklist(MaterialBlacklistSettings settings) {
        reload(settings);
    }

    public void reload(MaterialBlacklistSettings settings) {
        blocked = parse(settings.materials);
    }

    public boolean contains(ItemStack stack) {
        return stack != null && !stack.isEmpty() && blocked.contains(stack.getType());
    }

    public int size() {
        return blocked.size();
    }

    private static EnumSet<Material> parse(List<String> raw) {
        EnumSet<Material> result = EnumSet.noneOf(Material.class);
        for (int index = 0; index < raw.size(); index++) {
            Material material = MaterialParser.parse(raw.get(index));
            if (material != null && !material.isAir()) {
                result.add(material);
            }
        }
        return result;
    }
}
