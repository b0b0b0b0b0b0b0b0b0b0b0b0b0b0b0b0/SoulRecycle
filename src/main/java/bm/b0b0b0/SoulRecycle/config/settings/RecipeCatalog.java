package bm.b0b0b0.SoulRecycle.config.settings;

import java.util.LinkedHashMap;
import java.util.Map;

public final class RecipeCatalog {

    private RecipeCatalog() {
    }

    /** Встроенные исключения (netherite, chainmail) + ручные overrides на диске. */
    public static Map<String, RecycleRuleSettings> load(RecycleRecipeOverridesSettings overrides) {
        Map<String, RecycleRuleSettings> merged = new LinkedHashMap<>(RecycleRuleDefaults.create());
        merged.putAll(overrides.overrides);
        return Map.copyOf(merged);
    }
}
