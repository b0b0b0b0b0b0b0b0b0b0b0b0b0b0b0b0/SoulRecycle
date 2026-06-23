package bm.b0b0b0.SoulRecycle.gui;

import bm.b0b0b0.SoulRecycle.config.settings.GuiGeneralSettings;
import bm.b0b0b0.SoulRecycle.util.MaterialParser;
import org.bukkit.Material;

public final class GuiLayout {

    private final int size;
    private final int inputDrop;
    private final int inputHold;
    private final int[] preview;
    private final int confirm;
    private final int help;

    public GuiLayout(GuiGeneralSettings.MainMenuSettings settings) {
        this.size = settings.size;
        GuiGeneralSettings.MainSlotsSettings slots = settings.slots;
        this.inputDrop = slots.inputDrop;
        this.inputHold = slots.inputHold;
        this.preview = toIntArray(slots.preview);
        this.confirm = slots.confirm;
        this.help = slots.help;
    }

    public int size() {
        return size;
    }

    public int inputDrop() {
        return inputDrop;
    }

    public int inputHold() {
        return inputHold;
    }

    public int[] previewSlots() {
        return preview;
    }

    public int confirm() {
        return confirm;
    }

    public int help() {
        return help;
    }

    public boolean isInputDrop(int slot) {
        return slot == inputDrop;
    }

    public boolean isInputHold(int slot) {
        return slot == inputHold;
    }

    public boolean isPreview(int slot) {
        for (int previewSlot : preview) {
            if (previewSlot == slot) {
                return true;
            }
        }
        return false;
    }

    public boolean isConfirm(int slot) {
        return slot == confirm;
    }

    public boolean isHelp(int slot) {
        return slot == help;
    }

    public Material material(GuiGeneralSettings.MainMenuSettings settings, String key, Material fallback) {
        String raw = settings.materials.get(key);
        Material parsed = MaterialParser.parse(raw);
        return parsed == null ? fallback : parsed;
    }

    private static int[] toIntArray(java.util.List<Integer> slots) {
        int[] result = new int[slots.size()];
        for (int index = 0; index < slots.size(); index++) {
            result[index] = slots.get(index);
        }
        return result;
    }
}
