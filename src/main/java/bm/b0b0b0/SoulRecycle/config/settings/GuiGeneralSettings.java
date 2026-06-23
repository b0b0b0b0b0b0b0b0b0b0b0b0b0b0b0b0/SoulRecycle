package bm.b0b0b0.SoulRecycle.config.settings;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.elytrium.serializer.annotations.Comment;
import net.elytrium.serializer.annotations.CommentValue;
import net.elytrium.serializer.language.object.YamlSerializable;

@Comment(@CommentValue("SoulRecycle GUI — слоты и материалы. Тексты — messages.yml"))
public final class GuiGeneralSettings extends YamlSerializable {

    public GuiGeneralSettings() {
        super(SoulRecycleSerializerConfig.INSTANCE);
    }

    public MainMenuSettings main = new MainMenuSettings();

    public static final class MainMenuSettings {
        public int size = 45;
        public String titleKey = "gui.main.title";
        public MainSlotsSettings slots = new MainSlotsSettings();
        public Map<String, String> materials = defaultMaterials();

        private static Map<String, String> defaultMaterials() {
            Map<String, String> materials = new LinkedHashMap<>();
            materials.put("filler", "BLACK_STAINED_GLASS_PANE");
            materials.put("input-hint", "HOPPER");
            materials.put("confirm", "LIME_DYE");
            materials.put("preview-denied", "BARRIER");
            materials.put("help", "KNOWLEDGE_BOOK");
            return materials;
        }
    }

    public static final class MainSlotsSettings {
        @Comment(@CommentValue("Фаза 1: воронка по центру — сюда кладут предмет"))
        public int inputDrop = 22;

        @Comment(@CommentValue("Фаза 2: предмет смещается сюда после кладки"))
        public int inputHold = 21;

        @Comment(@CommentValue("Превью — без заливки только после кладки предмета (фаза 2)"))
        public List<Integer> preview = defaultPreviewSlots();

        @Comment(@CommentValue("Фаза 2: подтверждение — лаймовый краситель"))
        public int confirm = 31;

        @Comment(@CommentValue("Справка — всегда видна (верхний ряд)"))
        public int help = 4;

        private static List<Integer> defaultPreviewSlots() {
            List<Integer> slots = new ArrayList<>(4);
            slots.add(14);
            slots.add(15);
            slots.add(23);
            slots.add(24);
            return slots;
        }
    }
}
