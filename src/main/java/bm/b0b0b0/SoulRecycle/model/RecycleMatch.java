package bm.b0b0b0.SoulRecycle.model;

import org.bukkit.Material;

public record RecycleMatch(
        Material material,
        Double minDurabilityPercent,
        RecycleEnchantedPolicy enchanted,
        RecycleNamedPolicy named,
        RecycleDamagedPolicy damaged
) {
}
