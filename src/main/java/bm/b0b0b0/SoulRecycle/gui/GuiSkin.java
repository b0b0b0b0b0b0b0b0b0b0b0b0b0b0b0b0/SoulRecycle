package bm.b0b0b0.SoulRecycle.gui;

import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.message.MessageService;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class GuiSkin {

    private final NamespacedKey inputHintKey;
    private final NamespacedKey guiDecorKey;
    private final ItemStack inputHint;
    private final ItemStack confirmButton;
    private final ItemStack helpButton;
    private final ItemStack previewDenied;
    private final ItemStack filler;

    public GuiSkin(
            PluginConfig config,
            MessageService messages,
            GuiLayout layout,
            NamespacedKey inputHintKey,
            NamespacedKey guiDecorKey
    ) {
        this.inputHintKey = inputHintKey;
        this.guiDecorKey = guiDecorKey;
        var gui = config.mainGui();
        Material fillerMaterial = layout.material(gui, "filler", Material.BLACK_STAINED_GLASS_PANE);
        Material inputHintMaterial = layout.material(gui, "input-hint", Material.HOPPER);
        Material confirmMaterial = layout.material(gui, "confirm", Material.LIME_DYE);
        Material helpMaterial = layout.material(gui, "help", Material.KNOWLEDGE_BOOK);
        Material deniedMaterial = layout.material(gui, "preview-denied", Material.BARRIER);

        inputHint = taggedButton(
                inputHintKey,
                inputHintMaterial,
                messages.component("gui.input.name", Map.of()),
                messages.loreComponents("gui.input.lore", Map.of())
        );
        confirmButton = taggedDecor(
                confirmMaterial,
                messages.component("gui.confirm.name", Map.of()),
                messages.loreComponents("gui.confirm.lore", Map.of())
        );
        helpButton = taggedDecor(
                helpMaterial,
                messages.component("gui.help.name", Map.of()),
                messages.loreComponents("gui.help.lore", Map.of())
        );
        previewDenied = taggedDecor(
                deniedMaterial,
                messages.component("gui.preview.name", Map.of()),
                messages.loreComponents("gui.preview.lore-denied", Map.of())
        );
        filler = taggedPane(fillerMaterial);
    }

    public ItemStack filler() {
        return filler.clone();
    }

    public ItemStack inputHint() {
        return inputHint.clone();
    }

    public ItemStack confirmButton() {
        return confirmButton.clone();
    }

    public ItemStack helpButton() {
        return helpButton.clone();
    }

    public ItemStack previewDenied() {
        return previewDenied.clone();
    }

    public boolean isInputHint(ItemStack stack) {
        return hasKey(stack, inputHintKey);
    }

    public boolean isGuiDecor(ItemStack stack) {
        return hasKey(stack, guiDecorKey);
    }

    public Component previewTitle(MessageService messages) {
        return messages.component("gui.preview.name", Map.of());
    }

    public ItemStack previewOutput(Material icon, int amount, Component title, List<Component> loreLines) {
        ItemStack stack = new ItemStack(icon, Math.max(1, Math.min(amount, icon.getMaxStackSize())));
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(title);
        if (!loreLines.isEmpty()) {
            meta.lore(loreLines);
        }
        stack.setItemMeta(meta);
        return stack;
    }

    private boolean hasKey(ItemStack stack, NamespacedKey key) {
        if (stack == null || stack.isEmpty() || !stack.hasItemMeta()) {
            return false;
        }
        return stack.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    private ItemStack taggedDecor(Material material, Component name, List<Component> lore) {
        ItemStack stack = button(material, name, lore);
        markDecor(stack);
        return stack;
    }

    private ItemStack taggedButton(
            NamespacedKey key,
            Material material,
            Component name,
            List<Component> lore
    ) {
        ItemStack stack = button(material, name, lore);
        ItemMeta meta = stack.getItemMeta();
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        stack.setItemMeta(meta);
        return stack;
    }

    private ItemStack taggedPane(Material material) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.empty());
        stack.setItemMeta(meta);
        markDecor(stack);
        return stack;
    }

    private void markDecor(ItemStack stack) {
        ItemMeta meta = stack.getItemMeta();
        meta.getPersistentDataContainer().set(guiDecorKey, PersistentDataType.BYTE, (byte) 1);
        stack.setItemMeta(meta);
    }

    private ItemStack button(Material material, Component name, List<Component> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(name);
        if (!lore.isEmpty()) {
            meta.lore(lore);
        }
        stack.setItemMeta(meta);
        return stack;
    }
}
