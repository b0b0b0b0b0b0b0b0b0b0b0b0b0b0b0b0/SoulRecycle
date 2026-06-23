package bm.b0b0b0.SoulRecycle.service;

import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.model.RecycleDenyReason;
import bm.b0b0b0.SoulRecycle.model.RecycleOutput;
import bm.b0b0b0.SoulRecycle.model.RecyclePreview;
import bm.b0b0b0.SoulRecycle.model.RecycleRule;
import bm.b0b0b0.SoulRecycle.util.InventoryDelivery;
import bm.b0b0b0.SoulRecycle.util.RecyclePermissions;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class RecycleExecutionService {

    private PluginConfig config;
    private final RecyclePreviewService previewService;
    private final ScavengeRollService scavengeRollService;
    private final RecyclePolicyChecker policyChecker;
    private final CooldownService cooldownService;
    private final EconomyBridge economyBridge;

    public RecycleExecutionService(
            PluginConfig config,
            RecyclePreviewService previewService,
            ScavengeRollService scavengeRollService,
            RecyclePolicyChecker policyChecker,
            CooldownService cooldownService,
            EconomyBridge economyBridge
    ) {
        this.config = config;
        this.previewService = previewService;
        this.scavengeRollService = scavengeRollService;
        this.policyChecker = policyChecker;
        this.cooldownService = cooldownService;
        this.economyBridge = economyBridge;
    }

    public void reload(PluginConfig config) {
        this.config = config;
    }

    public RecycleExecutionReport execute(Player player, ItemStack input) {
        if (input == null || input.isEmpty()) {
            return RecycleExecutionReport.of(RecycleExecutionResult.EMPTY_INPUT, 0);
        }
        int inputAmount = input.getAmount();
        if (isWorldBlocked(player)) {
            return RecycleExecutionReport.of(RecycleExecutionResult.WORLD_BLOCKED, inputAmount);
        }
        if (player.getGameMode() == GameMode.CREATIVE && !RecyclePermissions.canUse(player)) {
            return RecycleExecutionReport.of(RecycleExecutionResult.CREATIVE_BLOCKED, inputAmount);
        }
        if (cooldownService.remainingCooldownMs(player) > 0L || cooldownService.isMinuteLimitReached(player)) {
            return RecycleExecutionReport.of(RecycleExecutionResult.COOLDOWN, inputAmount);
        }

        RecyclePreview preview = previewService.preview(input);
        if (!preview.allowed()) {
            return RecycleExecutionReport.of(RecycleExecutionResult.DENIED, inputAmount);
        }

        RecycleRule rule = preview.rule();
        double durabilityRatio = policyChecker.durabilityRatio(input, rule.match());

        double cost = economyBridge.discountedCost(player, preview.cost());
        if (cost > 0.0D && config.vaultEnabled() && economyBridge.available()) {
            if (!economyBridge.has(player, cost)) {
                return RecycleExecutionReport.of(RecycleExecutionResult.INSUFFICIENT_FUNDS, inputAmount);
            }
        }

        ItemStack consumed = input.clone();

        if (preview.successChance() < 100) {
            int roll = ThreadLocalRandom.current().nextInt(100) + 1;
            if (roll > preview.successChance()) {
                if (rule.returnOnFail()) {
                    InventoryDelivery.deliver(player, consumed);
                }
                return RecycleExecutionReport.of(RecycleExecutionResult.FAILED, inputAmount);
            }
        }

        int craftYield = rule.craftYield();
        int survivedBatches = scavengeRollService.rollSurvivingBatches(
                config,
                input,
                durabilityRatio,
                craftYield
        );
        int processedAmount = Math.min(inputAmount, survivedBatches * craftYield);
        int brokenAmount = inputAmount - processedAmount;

        if (processedAmount <= 0) {
            if (rule.returnOnFail()) {
                InventoryDelivery.deliver(player, consumed);
            }
            return RecycleExecutionReport.of(RecycleExecutionResult.SCAVENGE_BREAK, inputAmount, 0, brokenAmount);
        }

        if (cost > 0.0D && config.vaultEnabled() && economyBridge.available()
                && !economyBridge.withdraw(player, cost)) {
            InventoryDelivery.deliver(player, consumed);
            return RecycleExecutionReport.of(RecycleExecutionResult.NO_MONEY, inputAmount);
        }
        double chargedCost = cost > 0.0D && config.vaultEnabled() && economyBridge.available() ? cost : 0.0D;

        ItemStack working = input.clone();
        working.setAmount(processedAmount);

        List<RecycleOutput> outputs = scavengeRollService.rollMaterials(config, working, rule, durabilityRatio);
        List<ItemStack> enchantBooks = scavengeRollService.rollEnchantBooks(config, input, rule);

        if (outputs.isEmpty() && enchantBooks.isEmpty()) {
            if (chargedCost > 0.0D) {
                economyBridge.deposit(player, chargedCost);
            }
            InventoryDelivery.deliver(player, consumed);
            return RecycleExecutionReport.of(RecycleExecutionResult.SCAVENGE_EMPTY, inputAmount, 0, brokenAmount);
        }

        boolean fullDelivery = true;
        for (RecycleOutput output : outputs) {
            ItemStack stack = new ItemStack(output.material(), output.amount());
            if (!InventoryDelivery.deliver(player, stack)) {
                fullDelivery = false;
            }
        }
        for (ItemStack book : enchantBooks) {
            if (!InventoryDelivery.deliver(player, book)) {
                fullDelivery = false;
            }
        }

        if (rule.experience() > 0) {
            player.giveExp(rule.experience());
        }

        cooldownService.markRecycle(player);
        RecycleExecutionResult result = fullDelivery
                ? RecycleExecutionResult.SUCCESS
                : RecycleExecutionResult.PARTIAL_INVENTORY;
        return RecycleExecutionReport.of(result, inputAmount, processedAmount, brokenAmount, chargedCost);
    }

    public RecycleDenyReason denyReason(ItemStack stack) {
        RecyclePreview preview = previewService.preview(stack);
        return preview.denyReason() == null ? RecycleDenyReason.UNKNOWN : preview.denyReason();
    }

    private boolean isWorldBlocked(Player player) {
        List<String> blacklist = config.worldBlacklist();
        if (blacklist.isEmpty()) {
            return false;
        }
        String worldName = player.getWorld().getName();
        for (int index = 0; index < blacklist.size(); index++) {
            if (worldName.equalsIgnoreCase(blacklist.get(index))) {
                return true;
            }
        }
        return false;
    }
}
