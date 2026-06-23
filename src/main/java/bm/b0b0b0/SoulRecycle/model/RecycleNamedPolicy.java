package bm.b0b0b0.SoulRecycle.model;

public enum RecycleNamedPolicy {
    DENY,
    ALLOW;

    public static RecycleNamedPolicy parse(String raw, RecycleNamedPolicy fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        return "allow".equalsIgnoreCase(raw.trim()) ? ALLOW : DENY;
    }
}
