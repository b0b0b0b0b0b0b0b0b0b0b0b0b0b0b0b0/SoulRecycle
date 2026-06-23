package bm.b0b0b0.SoulRecycle;

import bm.b0b0b0.SoulRecycle.config.ConfigurationLoader;
import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.gui.RecycleGuiService;
import bm.b0b0b0.SoulRecycle.service.CooldownService;
import bm.b0b0b0.SoulRecycle.service.RecycleExecutionService;
import bm.b0b0b0.SoulRecycle.service.RecyclePreviewService;
import bm.b0b0b0.SoulRecycle.service.RecycleRuleRegistry;
import java.util.concurrent.atomic.AtomicBoolean;

public final class SoulRecycleRuntime {

    private final AtomicBoolean ready = new AtomicBoolean(false);
    private PluginConfig config;
    private ConfigurationLoader configurationLoader;
    private RecycleGuiService guiService;
    private RecycleRuleRegistry ruleRegistry;
    private RecyclePreviewService previewService;
    private RecycleExecutionService executionService;
    private CooldownService cooldownService;
    private Runnable integrationReload;

    public boolean isReady() {
        return ready.get();
    }

    public PluginConfig config() {
        return config;
    }

    public ConfigurationLoader configurationLoader() {
        return configurationLoader;
    }

    public RecycleGuiService guiService() {
        return guiService;
    }

    public RecycleRuleRegistry ruleRegistry() {
        return ruleRegistry;
    }

    public RecyclePreviewService previewService() {
        return previewService;
    }

    public RecycleExecutionService executionService() {
        return executionService;
    }

    public CooldownService cooldownService() {
        return cooldownService;
    }

    public Runnable integrationReload() {
        return integrationReload;
    }

    public void bind(
            PluginConfig config,
            ConfigurationLoader configurationLoader,
            RecycleGuiService guiService,
            RecycleRuleRegistry ruleRegistry,
            RecyclePreviewService previewService,
            RecycleExecutionService executionService,
            CooldownService cooldownService,
            Runnable integrationReload
    ) {
        this.config = config;
        this.configurationLoader = configurationLoader;
        this.guiService = guiService;
        this.ruleRegistry = ruleRegistry;
        this.previewService = previewService;
        this.executionService = executionService;
        this.cooldownService = cooldownService;
        this.integrationReload = integrationReload;
        ready.set(true);
    }

    public void unbind() {
        ready.set(false);
        integrationReload = null;
    }

    public void refreshConfig(PluginConfig config) {
        this.config = config;
    }
}
