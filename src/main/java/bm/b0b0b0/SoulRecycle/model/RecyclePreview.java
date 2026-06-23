package bm.b0b0b0.SoulRecycle.model;

import java.util.List;

public record RecyclePreview(
        boolean allowed,
        RecycleDenyReason denyReason,
        RecycleRule rule,
        List<RecycleOutput> outputs,
        List<RecycleOutput> maxOutputs,
        double cost,
        int successChance,
        boolean enchantWarning,
        boolean durabilityScaled,
        int remainingDurabilityPercent,
        int stackMultiplier,
        ScavengePreview scavenge
) {
    public static RecyclePreview denied(RecycleDenyReason reason) {
        return new RecyclePreview(
                false,
                reason,
                null,
                List.of(),
                List.of(),
                0.0D,
                0,
                false,
                false,
                100,
                0,
                ScavengePreview.inactive()
        );
    }

    public boolean probabilisticOutputs() {
        return scavenge().probabilisticMaterials();
    }
}
