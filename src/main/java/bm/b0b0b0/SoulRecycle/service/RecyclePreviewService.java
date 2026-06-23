package bm.b0b0b0.SoulRecycle.service;

import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.model.RecycleDamagedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleDenyReason;
import bm.b0b0b0.SoulRecycle.model.RecycleEnchantedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleOutput;
import bm.b0b0b0.SoulRecycle.model.RecyclePreview;
import bm.b0b0b0.SoulRecycle.model.RecycleRule;
import bm.b0b0b0.SoulRecycle.model.ScavengePreview;
import bm.b0b0b0.SoulRecycle.util.RecycleOutputMath;
import java.util.List;
import org.bukkit.inventory.ItemStack;

public final class RecyclePreviewService {

    private final RecycleRuleRegistry registry;
    private final RecyclePolicyChecker policyChecker;
    private final ScavengeRollService scavengeRollService;
    private MaterialBlacklist materialBlacklist;
    private PluginConfig config;

    public RecyclePreviewService(
            PluginConfig config,
            RecycleRuleRegistry registry,
            RecyclePolicyChecker policyChecker,
            ScavengeRollService scavengeRollService,
            MaterialBlacklist materialBlacklist
    ) {
        this.config = config;
        this.registry = registry;
        this.policyChecker = policyChecker;
        this.scavengeRollService = scavengeRollService;
        this.materialBlacklist = materialBlacklist;
    }

    public void reload(PluginConfig config, MaterialBlacklist materialBlacklist) {
        this.config = config;
        this.materialBlacklist = materialBlacklist;
    }

    public RecyclePreview preview(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return RecyclePreview.denied(RecycleDenyReason.UNKNOWN);
        }
        if (materialBlacklist.contains(stack)) {
            return RecyclePreview.denied(RecycleDenyReason.BLACKLISTED);
        }

        RecycleRule rule = registry.find(stack);
        if (rule == null) {
            return RecyclePreview.denied(RecycleDenyReason.UNKNOWN);
        }

        RecycleDenyReason denyReason = policyChecker.denyReason(stack, rule);
        if (denyReason != null) {
            return RecyclePreview.denied(denyReason);
        }

        double ratio = policyChecker.durabilityRatio(stack, rule.match());
        if (ratio <= 0.0D) {
            return RecyclePreview.denied(RecycleDenyReason.NO_OUTPUT);
        }

        int stackSize = Math.max(1, stack.getAmount());
        int craftBatches = RecycleOutputMath.craftBatches(stackSize, rule.craftYield());
        if (craftBatches <= 0) {
            return RecyclePreview.denied(RecycleDenyReason.NO_OUTPUT);
        }

        boolean scavengeMaterials = config.scavengeMaterialsEnabled();
        ScavengePreview scavenge = scavengeRollService.preview(config, stack, rule, ratio, stackSize, craftBatches);

        List<RecycleOutput> maxOutputs;
        List<RecycleOutput> displayOutputs;

        if (scavengeMaterials) {
            maxOutputs = RecycleOutputMath.scavengeMax(
                    rule.outputs(),
                    stackSize,
                    rule.craftYield(),
                    scavenge.eligibleIngredients()
            );
            if (maxOutputs.isEmpty()) {
                return RecyclePreview.denied(RecycleDenyReason.NO_OUTPUT);
            }
            displayOutputs = RecycleOutputMath.scavengeExpected(
                    rule.outputs(),
                    stackSize,
                    rule.craftYield(),
                    scavenge.eligibleIngredients(),
                    scavenge.materialExtractChance(),
                    config.scavenge().materials.guaranteeMinOne
            );
            if (displayOutputs.isEmpty()) {
                displayOutputs = maxOutputs;
            }
        } else {
            double outputRatio = ratio;
            maxOutputs = RecycleOutputMath.scale(rule.outputs(), outputRatio, stackSize, rule.craftYield());
            if (maxOutputs.isEmpty()) {
                return RecyclePreview.denied(RecycleDenyReason.NO_OUTPUT);
            }
            displayOutputs = maxOutputs;
        }

        boolean enchantBooks = scavenge.enchantBooks();
        boolean enchantWarning = stack.getItemMeta() != null
                && stack.getItemMeta().hasEnchants()
                && rule.match().enchanted() == RecycleEnchantedPolicy.STRIP
                && !enchantBooks;
        boolean durabilityScaled = !scavengeMaterials
                && rule.match().damaged() == RecycleDamagedPolicy.SCALE_OUTPUT
                && ratio < 1.0D;
        int remainingPercent = policyChecker.remainingDurabilityPercent(stack);

        return new RecyclePreview(
                true,
                null,
                rule,
                displayOutputs,
                maxOutputs,
                rule.cost(),
                rule.successChance(),
                enchantWarning,
                durabilityScaled,
                remainingPercent,
                stackSize,
                scavenge
        );
    }
}
