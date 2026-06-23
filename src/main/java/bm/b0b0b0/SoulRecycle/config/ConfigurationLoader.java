package bm.b0b0b0.SoulRecycle.config;

import bm.b0b0b0.SoulRecycle.config.settings.GuiGeneralSettings;
import bm.b0b0b0.SoulRecycle.config.settings.MaterialBlacklistSettings;
import bm.b0b0b0.SoulRecycle.config.settings.RecipeCatalog;
import bm.b0b0b0.SoulRecycle.config.settings.RecycleRecipeOverridesSettings;
import bm.b0b0b0.SoulRecycle.config.settings.RecycleRuleSettings;
import bm.b0b0b0.SoulRecycle.config.settings.SoulRecycleSettings;
import bm.b0b0b0.SoulRecycle.service.MaterialBlacklist;
import java.nio.file.Path;
import org.bukkit.plugin.java.JavaPlugin;

public final class ConfigurationLoader {

    private final JavaPlugin plugin;
    private final SoulRecycleSettings mainSettings = new SoulRecycleSettings();
    private final GuiGeneralSettings guiSettings = new GuiGeneralSettings();
    private final MaterialBlacklistSettings materialBlacklistSettings = new MaterialBlacklistSettings();
    private final RecycleRecipeOverridesSettings recipeOverrides = new RecycleRecipeOverridesSettings();
    private MaterialBlacklist materialBlacklist;

    public ConfigurationLoader(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public PluginConfig load() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        SerializedConfigReloader.reload(plugin, mainSettings, Path.of("config.yml"));
        SerializedConfigReloader.reload(plugin, guiSettings, Path.of("gui", "general.yml"));
        SerializedConfigReloader.reload(plugin, materialBlacklistSettings, Path.of("blacklist", "materials.yml"));
        SerializedConfigReloader.reload(plugin, recipeOverrides, Path.of("recipes", "overrides.yml"));
        if (materialBlacklist == null) {
            materialBlacklist = new MaterialBlacklist(materialBlacklistSettings);
        } else {
            materialBlacklist.reload(materialBlacklistSettings);
        }
        return new PluginConfig(
                mainSettings,
                guiSettings,
                materialBlacklist,
                RecipeCatalog.load(recipeOverrides)
        );
    }
}
