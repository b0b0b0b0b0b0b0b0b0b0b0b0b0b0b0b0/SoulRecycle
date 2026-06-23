package bm.b0b0b0.SoulRecycle.config;

import bm.b0b0b0.SoulRecycle.config.settings.GuiGeneralSettings;
import bm.b0b0b0.SoulRecycle.config.settings.RecycleRuleSettings;
import bm.b0b0b0.SoulRecycle.config.settings.SoulRecycleSettings;
import bm.b0b0b0.SoulRecycle.service.MaterialBlacklist;
import bm.b0b0b0.SoulRecycle.model.RecycleDamagedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleEnchantedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleNamedPolicy;
import java.util.List;
import java.util.Map;

public final class PluginConfig {

    private final SoulRecycleSettings main;
    private final GuiGeneralSettings gui;
    private final MaterialBlacklist materialBlacklist;
    private final Map<String, RecycleRuleSettings> recipes;

    public PluginConfig(
            SoulRecycleSettings main,
            GuiGeneralSettings gui,
            MaterialBlacklist materialBlacklist,
            Map<String, RecycleRuleSettings> recipes
    ) {
        this.main = main;
        this.gui = gui;
        this.materialBlacklist = materialBlacklist;
        this.recipes = recipes;
    }

    public Map<String, RecycleRuleSettings> recipes() {
        return recipes;
    }

    public GuiGeneralSettings.MainMenuSettings mainGui() {
        return gui.main;
    }

    public long cooldownMs() {
        return main.limits.cooldownMs;
    }

    public int maxRecyclesPerMinute() {
        return main.limits.maxRecyclesPerMinute;
    }

    public boolean vaultEnabled() {
        return main.economy.vaultEnabled;
    }

    public String insufficientFundsKey() {
        return main.economy.insufficientFundsKey;
    }

    public String currencyLabel() {
        return main.economy.currencyLabel;
    }

    public List<Integer> discountTiers() {
        return main.economy.discountTiers;
    }

    public RecycleEnchantedPolicy defaultEnchantedPolicy() {
        return RecycleEnchantedPolicy.parse(main.policy.enchanted, RecycleEnchantedPolicy.DENY);
    }

    public RecycleNamedPolicy defaultNamedPolicy() {
        return RecycleNamedPolicy.parse(main.policy.named, RecycleNamedPolicy.DENY);
    }

    public RecycleDamagedPolicy defaultDamagedPolicy() {
        return RecycleDamagedPolicy.parse(main.policy.damaged, RecycleDamagedPolicy.SCALE_OUTPUT);
    }

    public SoulRecycleSettings.ScavengeSettings scavenge() {
        return main.scavenge;
    }

    public boolean scavengeEnabled() {
        return main.scavenge.enabled;
    }

    public boolean scavengeMaterialsEnabled() {
        return main.scavenge.enabled && main.scavenge.materials.enabled;
    }

    public boolean scavengeEnchantsEnabled() {
        return main.scavenge.enabled && main.scavenge.enchants.enabled;
    }

    public List<String> worldBlacklist() {
        return main.worlds.blacklist;
    }

    public MaterialBlacklist materialBlacklist() {
        return materialBlacklist;
    }

    public boolean loggingEnabled() {
        return main.logging.enabled;
    }

    public boolean debug() {
        return main.general.debug;
    }

    public boolean autoRecipeFallback() {
        return main.general.autoRecipeFallback;
    }

    public double defaultRecycleCost() {
        return main.general.defaultRecycleCost;
    }
}
