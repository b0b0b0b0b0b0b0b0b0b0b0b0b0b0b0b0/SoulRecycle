package bm.b0b0b0.SoulRecycle.service;

import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.config.settings.RecycleRuleSettings;
import bm.b0b0b0.SoulRecycle.model.RecycleDamagedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleEnchantedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleMatch;
import bm.b0b0b0.SoulRecycle.model.RecycleNamedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleOutput;
import bm.b0b0b0.SoulRecycle.model.RecycleRule;
import bm.b0b0b0.SoulRecycle.util.MaterialParser;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class RecycleRuleRegistry {

    private PluginConfig config;
    private final VanillaRecipeResolver vanillaRecipeResolver = new VanillaRecipeResolver();
    private EnumMap<Material, RecycleRule> byMaterial = new EnumMap<>(Material.class);
    private List<RecycleRule> orderedRules = List.of();

    public RecycleRuleRegistry(PluginConfig config) {
        this.config = config;
        reload();
    }

    public void reload(PluginConfig config) {
        this.config = config;
        reload();
    }

    public void reload() {
        vanillaRecipeResolver.clearCache();
        EnumMap<Material, RecycleRule> nextByMaterial = new EnumMap<>(Material.class);
        List<RecycleRule> nextOrdered = new ArrayList<>(config.recipes().size());
        RecycleEnchantedPolicy defaultEnchanted = config.defaultEnchantedPolicy();
        RecycleNamedPolicy defaultNamed = config.defaultNamedPolicy();
        RecycleDamagedPolicy defaultDamaged = config.defaultDamagedPolicy();

        for (Map.Entry<String, RecycleRuleSettings> entry : config.recipes().entrySet()) {
            RecycleRule rule = parseRule(
                    entry.getKey(),
                    entry.getValue(),
                    defaultEnchanted,
                    defaultNamed,
                    defaultDamaged
            );
            if (rule == null) {
                continue;
            }
            nextOrdered.add(rule);
            nextByMaterial.put(rule.match().material(), rule);
        }

        byMaterial = nextByMaterial;
        orderedRules = List.copyOf(nextOrdered);
    }

    public RecycleRule find(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        RecycleRule manual = byMaterial.get(stack.getType());
        if (manual != null) {
            return manual;
        }
        if (!config.autoRecipeFallback()) {
            return null;
        }
        return vanillaRecipeResolver.resolve(stack.getType(), config);
    }

    public List<RecycleRule> orderedRules() {
        return orderedRules;
    }

    private RecycleRule parseRule(
            String id,
            RecycleRuleSettings settings,
            RecycleEnchantedPolicy defaultEnchanted,
            RecycleNamedPolicy defaultNamed,
            RecycleDamagedPolicy defaultDamaged
    ) {
        Material material = MaterialParser.parse(settings.match.material);
        if (material == null || material.isAir()) {
            return null;
        }

        RecycleEnchantedPolicy enchanted = RecycleEnchantedPolicy.parse(settings.match.enchanted, defaultEnchanted);
        RecycleNamedPolicy named = RecycleNamedPolicy.parse(settings.match.named, defaultNamed);
        RecycleDamagedPolicy damaged = RecycleDamagedPolicy.parse(settings.match.damaged, defaultDamaged);
        RecycleMatch match = new RecycleMatch(
                material,
                settings.match.minDurabilityPercent,
                enchanted,
                named,
                damaged
        );

        List<RecycleOutput> outputs = new ArrayList<>(settings.outputs.size());
        for (RecycleRuleSettings.RecycleOutputSettings outputSettings : settings.outputs) {
            Material outputMaterial = MaterialParser.parse(outputSettings.material);
            if (outputMaterial == null || outputMaterial.isAir() || outputSettings.amount <= 0) {
                continue;
            }
            outputs.add(new RecycleOutput(outputMaterial, outputSettings.amount));
        }
        if (outputs.isEmpty()) {
            return null;
        }

        return new RecycleRule(
                id,
                match,
                outputs,
                settings.cost,
                settings.successChance,
                settings.experience,
                settings.returnOnFail,
                settings.craftYield
        );
    }
}
