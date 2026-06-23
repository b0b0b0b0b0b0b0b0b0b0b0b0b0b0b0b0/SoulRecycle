package bm.b0b0b0.SoulRecycle.gui;

import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.integration.VaultEconomyBridge;
import bm.b0b0b0.SoulRecycle.message.MessageService;
import bm.b0b0b0.SoulRecycle.model.RecycleDenyReason;
import bm.b0b0b0.SoulRecycle.model.RecycleOutput;
import bm.b0b0b0.SoulRecycle.model.RecyclePreview;
import bm.b0b0b0.SoulRecycle.service.CooldownService;
import bm.b0b0b0.SoulRecycle.service.RecycleExecutionReport;
import bm.b0b0b0.SoulRecycle.service.RecycleExecutionResult;
import bm.b0b0b0.SoulRecycle.service.RecycleExecutionService;
import bm.b0b0b0.SoulRecycle.service.RecyclePreviewService;
import bm.b0b0b0.SoulRecycle.util.InventoryDelivery;
import bm.b0b0b0.SoulRecycle.util.MaterialDisplay;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class RecycleMenu implements InventoryHolder {

    private final JavaPlugin plugin;
    private final Player player;
    private final GuiLayout layout;
    private final GuiSkin skin;
    private final MessageService messages;
    private final RecyclePreviewService previewService;
    private final RecycleExecutionService executionService;
    private final VaultEconomyBridge economyBridge;
    private final CooldownService cooldownService;
    private final PluginConfig config;
    private final Inventory inventory;
    private boolean previewScheduled;
    private boolean processing;
    private boolean closed;

    public RecycleMenu(
            JavaPlugin plugin,
            Player player,
            PluginConfig config,
            GuiLayout layout,
            GuiSkin skin,
            MessageService messages,
            RecyclePreviewService previewService,
            RecycleExecutionService executionService,
            VaultEconomyBridge economyBridge,
            CooldownService cooldownService
    ) {
        this.plugin = plugin;
        this.player = player;
        this.config = config;
        this.layout = layout;
        this.skin = skin;
        this.messages = messages;
        this.previewService = previewService;
        this.executionService = executionService;
        this.economyBridge = economyBridge;
        this.cooldownService = cooldownService;
        Component title = messages.component(config.mainGui().titleKey, Map.of());
        this.inventory = Bukkit.createInventory(this, layout.size(), title);
        paintIdle();
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public Player player() {
        return player;
    }

    public GuiLayout layout() {
        return layout;
    }

    public boolean isInputHint(ItemStack stack) {
        return skin.isInputHint(stack);
    }

    public boolean isProcessing() {
        return processing;
    }

    public boolean isClosed() {
        return closed;
    }

    public boolean hasInput() {
        return peekInput() != null;
    }

    public boolean tryShiftInsert(ItemStack source) {
        if (source == null || source.isEmpty() || processing || closed || hasInput()) {
            return false;
        }
        inventory.setItem(layout.inputDrop(), source.clone());
        source.setAmount(0);
        schedulePreviewRefresh();
        return true;
    }

    public void schedulePreviewRefresh() {
        if (previewScheduled || closed) {
            return;
        }
        previewScheduled = true;
        Bukkit.getScheduler().runTask(plugin, this::refreshPreview);
    }

    public void handleAction(int slot) {
        if (processing || closed || !hasInput() || !layout.isConfirm(slot)) {
            return;
        }
        confirmRecycle();
    }

    public void onClose() {
        if (closed) {
            return;
        }
        closed = true;
        returnClaimedInput();
        clearAllPlayerItems();
    }

    private void confirmRecycle() {
        if (processing || closed) {
            return;
        }
        ItemStack input = claimInput();
        if (input == null) {
            paintIdle();
            return;
        }

        processing = true;
        try {
            RecycleExecutionReport report = executionService.execute(player, input);
            sendExecutionReport(player, input, report);
        } finally {
            processing = false;
            paintIdle();
        }
    }

    private void sendExecutionReport(Player player, ItemStack input, RecycleExecutionReport report) {
        int total = report.inputAmount();
        int broken = report.brokenAmount();
        int processed = report.processedAmount();
        switch (report.result()) {
            case SUCCESS, PARTIAL_INVENTORY -> {
                if (broken > 0 && total > 1) {
                    sendSuccess(player, "recycle-success-partial-break", report, stackPlaceholders(total, processed, broken));
                } else {
                    sendSuccess(player, "recycle-success", report, Map.of());
                }
                if (report.result() == RecycleExecutionResult.PARTIAL_INVENTORY) {
                    messages.send(player, "recycle-inventory-full");
                }
            }
            case FAILED -> messages.send(player, "recycle-failed");
            case SCAVENGE_BREAK -> {
                if (total <= 1) {
                    messages.send(player, "recycle-failed-break");
                } else {
                    messages.send(player, "recycle-failed-break-stack", stackPlaceholders(total, 0, broken));
                }
            }
            case SCAVENGE_EMPTY -> {
                if (total <= 1) {
                    messages.send(player, "recycle-scavenge-empty");
                } else {
                    messages.send(player, "recycle-scavenge-empty-stack", stackPlaceholders(total, 0, broken));
                }
                InventoryDelivery.deliver(player, input);
            }
            case INSUFFICIENT_FUNDS -> {
                messages.send(player, config.insufficientFundsKey(), moneyPlaceholders(input));
                InventoryDelivery.deliver(player, input);
            }
            case NO_MONEY -> messages.send(player, config.insufficientFundsKey(), moneyPlaceholders(input));
            case COOLDOWN -> {
                messages.send(player, "recycle-cooldown", cooldownPlaceholders());
                InventoryDelivery.deliver(player, input);
            }
            case WORLD_BLOCKED -> {
                messages.send(player, "recycle-world-blocked");
                InventoryDelivery.deliver(player, input);
            }
            case CREATIVE_BLOCKED -> {
                messages.send(player, "no-permission");
                InventoryDelivery.deliver(player, input);
            }
            case DENIED -> {
                sendDeny(player, input);
                InventoryDelivery.deliver(player, input);
            }
            default -> InventoryDelivery.deliver(player, input);
        }
    }

    private void sendSuccess(
            Player player,
            String key,
            RecycleExecutionReport report,
            Map<String, String> placeholders
    ) {
        Map<String, String> merged = new HashMap<>(placeholders);
        if (report.chargedCost() > 0.0D) {
            merged.put("cost", economyBridge.formatCost(report.chargedCost()));
            messages.send(player, key + "-paid", merged);
            return;
        }
        messages.send(player, key, merged);
    }

    private Map<String, String> stackPlaceholders(int total, int processed, int broken) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("total", String.valueOf(total));
        placeholders.put("processed", String.valueOf(processed));
        placeholders.put("broken", String.valueOf(broken));
        placeholders.put("failed", String.valueOf(broken));
        return placeholders;
    }

    private ItemStack claimInput() {
        ItemStack held = takeRealItem(layout.inputHold());
        if (held != null) {
            return held;
        }
        return takeRealItem(layout.inputDrop());
    }

    private ItemStack peekInput() {
        ItemStack held = inventory.getItem(layout.inputHold());
        if (isRealItem(held)) {
            return held;
        }
        ItemStack drop = inventory.getItem(layout.inputDrop());
        if (isRealItem(drop)) {
            return drop;
        }
        return null;
    }

    private void returnClaimedInput() {
        ItemStack input = claimInput();
        if (input != null) {
            InventoryDelivery.deliver(player, input);
        }
    }

    private ItemStack takeRealItem(int slot) {
        ItemStack stack = inventory.getItem(slot);
        if (!isRealItem(stack)) {
            return null;
        }
        inventory.setItem(slot, null);
        return stack.clone();
    }

    private boolean isRealItem(ItemStack stack) {
        return stack != null && !stack.isEmpty() && !skin.isInputHint(stack) && !skin.isGuiDecor(stack);
    }

    private void clearAllPlayerItems() {
        inventory.clear();
    }

    private void paintBackground() {
        paintBackground(false);
    }

    private void paintBackgroundActive() {
        paintBackground(true);
    }

    private void paintBackground(boolean clearWorkbenchSlots) {
        ItemStack filler = skin.filler();
        for (int slot = 0; slot < layout.size(); slot++) {
            if (clearWorkbenchSlots && layout.isPreview(slot)) {
                inventory.setItem(slot, null);
                continue;
            }
            inventory.setItem(slot, filler);
        }
    }

    private void paintIdle() {
        if (closed) {
            return;
        }
        paintBackground();
        inventory.setItem(layout.inputDrop(), skin.inputHint());
        inventory.setItem(layout.help(), skin.helpButton());
    }

    private void refreshPreview() {
        previewScheduled = false;
        if (closed || processing) {
            return;
        }
        promoteDropToHold();

        ItemStack held = inventory.getItem(layout.inputHold());
        if (!isRealItem(held)) {
            paintIdle();
            return;
        }

        paintActive(held);
    }

    private void promoteDropToHold() {
        if (isRealItem(inventory.getItem(layout.inputHold()))) {
            inventory.setItem(layout.inputDrop(), null);
            return;
        }
        ItemStack drop = inventory.getItem(layout.inputDrop());
        if (!isRealItem(drop)) {
            return;
        }
        inventory.setItem(layout.inputHold(), drop.clone());
        inventory.setItem(layout.inputDrop(), null);
    }

    private void paintActive(ItemStack held) {
        paintBackgroundActive();
        inventory.setItem(layout.inputHold(), held);
        inventory.setItem(layout.help(), skin.helpButton());
        inventory.setItem(layout.confirm(), skin.confirmButton());

        RecyclePreview preview = previewService.preview(held);
        if (!preview.allowed()) {
            fillPreviewDenied();
            return;
        }
        paintOutputs(preview);
    }

    private void paintOutputs(RecyclePreview preview) {
        List<RecycleOutput> outputs = preview.outputs();
        List<RecycleOutput> maxOutputs = preview.maxOutputs();
        int[] previewSlots = layout.previewSlots();
        Component previewTitle = skin.previewTitle(messages);
        List<Component> metaLore = buildMetaLore(preview);
        boolean probabilistic = preview.probabilisticOutputs();

        for (int index = 0; index < previewSlots.length; index++) {
            if (index >= outputs.size()) {
                continue;
            }

            RecycleOutput output = outputs.get(index);
            List<Component> lore = new ArrayList<>();
            lore.addAll(MaterialDisplay.previewHeaderLines(output.material()));
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("amount", String.valueOf(output.amount()));
            if (probabilistic && index < maxOutputs.size()) {
                placeholders.put("max", String.valueOf(maxOutputs.get(index).amount()));
                lore.addAll(messages.loreComponents("gui.preview.lore-output-expected", placeholders));
            } else {
                lore.addAll(messages.loreComponents("gui.preview.lore-output", placeholders));
            }
            if (index == 0) {
                lore.addAll(metaLore);
            }
            if (index == previewSlots.length - 1 && outputs.size() > previewSlots.length) {
                lore.addAll(messages.loreComponents(
                        "gui.preview.lore-more",
                        Map.of("count", String.valueOf(outputs.size() - previewSlots.length))
                ));
            }
            inventory.setItem(
                    previewSlots[index],
                    skin.previewOutput(output.material(), output.amount(), previewTitle, lore)
            );
        }
    }

    private List<Component> buildMetaLore(RecyclePreview preview) {
        List<Component> lore = new ArrayList<>();
        double cost = economyBridge.discountedCost(player, preview.cost());
        if (cost > 0.0D && config.vaultEnabled() && economyBridge.available()) {
            Map<String, String> costPlaceholders = new HashMap<>();
            costPlaceholders.put("cost", economyBridge.formatCost(cost));
            lore.addAll(messages.loreComponents("gui.preview.lore-cost", costPlaceholders));
        }
        if (preview.successChance() < 100) {
            Map<String, String> chancePlaceholders = new HashMap<>();
            chancePlaceholders.put("chance", String.valueOf(preview.successChance()));
            lore.addAll(messages.loreComponents("gui.preview.lore-chance", chancePlaceholders));
        }
        if (preview.enchantWarning()) {
            lore.addAll(messages.loreComponents("gui.preview.lore-warning-enchant", Map.of()));
        }
        if (preview.durabilityScaled()) {
            lore.addAll(messages.loreComponents(
                    "gui.preview.lore-warning-damaged",
                    Map.of("percent", String.valueOf(preview.remainingDurabilityPercent()))
            ));
        }
        if (preview.scavenge().active()) {
            var scavenge = preview.scavenge();
            if (scavenge.probabilisticMaterials()) {
                lore.addAll(messages.loreComponents(
                        "gui.preview.lore-stack",
                        Map.of(
                                "stack", String.valueOf(scavenge.stackSize()),
                                "batches", String.valueOf(scavenge.craftBatches())
                        )
                ));
            }
            if (scavenge.breakChance() > 0) {
                lore.addAll(messages.loreComponents(
                        "gui.preview.lore-scavenge-break",
                        Map.of("chance", String.valueOf(scavenge.breakChance()))
                ));
            }
            if (config.scavengeMaterialsEnabled()) {
                lore.addAll(messages.loreComponents(
                        "gui.preview.lore-scavenge-materials",
                        Map.of(
                                "chance", String.valueOf(scavenge.materialExtractChance()),
                                "eligible", String.valueOf(scavenge.eligibleIngredients()),
                                "total", String.valueOf(scavenge.totalIngredients()),
                                "batches", String.valueOf(scavenge.craftBatches())
                        )
                ));
            }
            if (scavenge.enchantBooks()) {
                lore.addAll(messages.loreComponents(
                        "gui.preview.lore-scavenge-enchants",
                        Map.of("count", String.valueOf(scavenge.enchantCount()))
                ));
            }
        }
        return lore;
    }

    private void fillPreviewDenied() {
        ItemStack denied = skin.previewDenied();
        for (int previewSlot : layout.previewSlots()) {
            inventory.setItem(previewSlot, denied.clone());
        }
    }

    private void sendDeny(Player player, ItemStack input) {
        RecycleDenyReason reason = executionService.denyReason(input);
        if (reason == RecycleDenyReason.BLACKLISTED) {
            messages.send(player, "recycle-denied-blacklisted");
            return;
        }
        if (reason == RecycleDenyReason.ENCHANTED) {
            messages.send(player, "recycle-denied-enchanted");
            return;
        }
        if (reason == RecycleDenyReason.NAMED) {
            messages.send(player, "recycle-denied-named");
            return;
        }
        if (reason == RecycleDenyReason.LOW_DURABILITY) {
            messages.send(player, "recycle-denied-damaged");
            return;
        }
        messages.send(player, "recycle-denied-unknown");
    }

    private Map<String, String> moneyPlaceholders(ItemStack input) {
        RecyclePreview preview = previewService.preview(input);
        double cost = economyBridge.discountedCost(player, preview.cost());
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("cost", economyBridge.formatCost(cost));
        return placeholders;
    }

    private Map<String, String> cooldownPlaceholders() {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("seconds", String.valueOf(cooldownService.remainingCooldownSeconds(player)));
        return placeholders;
    }
}
