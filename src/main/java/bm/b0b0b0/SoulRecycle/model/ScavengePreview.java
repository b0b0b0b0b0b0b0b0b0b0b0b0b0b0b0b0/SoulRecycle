package bm.b0b0b0.SoulRecycle.model;

public record ScavengePreview(
        boolean active,
        int breakChance,
        int materialExtractChance,
        int eligibleIngredients,
        int totalIngredients,
        boolean enchantBooks,
        int enchantCount,
        int craftBatches,
        int stackSize,
        boolean probabilisticMaterials
) {
    public static ScavengePreview inactive() {
        return new ScavengePreview(false, 0, 0, 0, 0, false, 0, 0, 0, false);
    }
}
