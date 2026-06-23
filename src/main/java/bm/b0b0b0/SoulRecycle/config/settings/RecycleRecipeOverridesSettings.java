package bm.b0b0b0.SoulRecycle.config.settings;

import java.util.LinkedHashMap;
import java.util.Map;
import net.elytrium.serializer.annotations.Comment;
import net.elytrium.serializer.annotations.CommentValue;
import net.elytrium.serializer.language.object.YamlSerializable;

@Comment(@CommentValue("Ручные правила и переопределения. Пусто = 13 встроенных (netherite + chainmail) + auto-recipe."))
public final class RecycleRecipeOverridesSettings extends YamlSerializable {

    public RecycleRecipeOverridesSettings() {
        super(SoulRecycleSerializerConfig.INSTANCE);
    }

    @Comment(@CommentValue("id правила → match/outputs/cost. Совпадающий id заменяет дефолт."))
    public Map<String, RecycleRuleSettings> overrides = new LinkedHashMap<>();
}
