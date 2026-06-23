package bm.b0b0b0.SoulRecycle.config.settings;

import java.util.ArrayList;
import java.util.List;
import net.elytrium.serializer.annotations.Comment;
import net.elytrium.serializer.annotations.CommentValue;
import net.elytrium.serializer.language.object.YamlSerializable;

@Comment(@CommentValue("Чёрный список материалов — нельзя переработать даже при наличии recipe в config.yml."))
public final class MaterialBlacklistSettings extends YamlSerializable {

    public MaterialBlacklistSettings() {
        super(SoulRecycleSerializerConfig.INSTANCE);
    }

    @Comment(@CommentValue("Bukkit Material id. STICK — auto-recipe путает бамбук и доски"))
    public List<String> materials = defaultMaterials();

    public static List<String> defaultMaterials() {
        List<String> materials = new ArrayList<>();
        materials.add("NETHER_STAR");
        materials.add("DRAGON_EGG");
        materials.add("ELYTRA");
        materials.add("TOTEM_OF_UNDYING");
        materials.add("BEACON");
        materials.add("NETHERITE_SWORD");
        materials.add("STICK");
        return materials;
    }
}
