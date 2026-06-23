package bm.b0b0b0.SoulRecycle;

import bm.b0b0b0.SoulRecycle.command.RecycleCommandRegistrar;
import bm.b0b0b0.SoulRecycle.config.ConfigurationLoader;
import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.gui.RecycleGuiListener;
import bm.b0b0b0.SoulRecycle.gui.RecycleGuiService;
import bm.b0b0b0.SoulRecycle.integration.VaultEconomyBridge;
import bm.b0b0b0.SoulRecycle.message.MessageService;
import bm.b0b0b0.SoulRecycle.service.CooldownService;
import bm.b0b0b0.SoulRecycle.service.RecycleExecutionService;
import bm.b0b0b0.SoulRecycle.service.RecyclePolicyChecker;
import bm.b0b0b0.SoulRecycle.service.RecyclePreviewService;
import bm.b0b0b0.SoulRecycle.service.RecycleRuleRegistry;
import bm.b0b0b0.SoulRecycle.service.ScavengeRollService;
import bm.b0b0b0.SoulRecycle.util.PluginConsole;
import org.bukkit.plugin.java.JavaPlugin;

public final class SoulRecycle extends JavaPlugin {

    private ConfigurationLoader configurationLoader;
    private MessageService messageService;
    private SoulRecycleRuntime runtime;
    private VaultEconomyBridge economyBridge;

    @Override
    public void onEnable() {
        configurationLoader = new ConfigurationLoader(this);
        PluginConfig config = configurationLoader.load();
        PluginConsole.step("Config loaded — manual rules: " + config.recipes().size()
                + ", auto-recipe: " + config.autoRecipeFallback()
                + ", scavenge: " + config.scavengeEnabled());

        messageService = new MessageService(this);
        messageService.load();
        PluginConsole.step("Messages loaded");

        RecyclePolicyChecker policyChecker = new RecyclePolicyChecker();
        ScavengeRollService scavengeRollService = new ScavengeRollService();
        RecycleRuleRegistry ruleRegistry = new RecycleRuleRegistry(config);
        RecyclePreviewService previewService = new RecyclePreviewService(
                config,
                ruleRegistry,
                policyChecker,
                scavengeRollService,
                config.materialBlacklist()
        );
        CooldownService cooldownService = new CooldownService(config);
        economyBridge = new VaultEconomyBridge(config);
        RecycleExecutionService executionService = new RecycleExecutionService(
                config,
                previewService,
                scavengeRollService,
                policyChecker,
                cooldownService,
                economyBridge
        );
        RecycleGuiService guiService = new RecycleGuiService(
                this,
                config,
                messages(),
                previewService,
                executionService,
                economyBridge,
                cooldownService
        );

        runtime = new SoulRecycleRuntime();
        runtime.bind(
                config,
                configurationLoader,
                guiService,
                ruleRegistry,
                previewService,
                executionService,
                cooldownService,
                economyBridge::hook
        );

        getServer().getPluginManager().registerEvents(new RecycleGuiListener(cooldownService), this);
        new RecycleCommandRegistrar(this, runtime, messageService, configurationLoader, economyBridge).register();
        PluginConsole.step("Commands and GUI listener registered");
        PluginConsole.success("SoulRecycle enabled");
    }

    @Override
    public void onDisable() {
        if (runtime != null) {
            runtime.unbind();
        }
        PluginConsole.success("SoulRecycle disabled");
    }

    public MessageService messages() {
        return messageService;
    }
}
