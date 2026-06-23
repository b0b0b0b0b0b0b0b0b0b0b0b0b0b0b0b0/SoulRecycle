package bm.b0b0b0.SoulRecycle.util;

import org.bukkit.Material;

public final class MaterialParser {

    private MaterialParser() {
    }

    public static Material parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return Material.matchMaterial(raw.trim());
    }
}
