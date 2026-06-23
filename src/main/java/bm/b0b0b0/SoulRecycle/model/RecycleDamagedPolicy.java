package bm.b0b0b0.SoulRecycle.model;

public enum RecycleDamagedPolicy {
    ALLOW,
    DENY,
    SCALE_OUTPUT;

    public static RecycleDamagedPolicy parse(String raw, RecycleDamagedPolicy fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        return switch (raw.trim().toLowerCase()) {
            case "deny" -> DENY;
            case "scale-output", "scale" -> SCALE_OUTPUT;
            default -> ALLOW;
        };
    }
}
