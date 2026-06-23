package bm.b0b0b0.SoulRecycle.model;

public enum RecycleEnchantedPolicy {
    DENY,
    ALLOW,
    STRIP;

    public static RecycleEnchantedPolicy parse(String raw, RecycleEnchantedPolicy fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        return switch (raw.trim().toLowerCase()) {
            case "allow" -> ALLOW;
            case "strip" -> STRIP;
            default -> DENY;
        };
    }
}
