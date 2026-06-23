package bm.b0b0b0.SoulRecycle.gui;

import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.integration.VaultEconomyBridge;
import bm.b0b0b0.SoulRecycle.message.MessageService;
import bm.b0b0b0.SoulRecycle.service.CooldownService;
import bm.b0b0b0.SoulRecycle.service.RecycleExecutionService;
import bm.b0b0b0.SoulRecycle.service.RecyclePreviewService;
import bm.b0b0b0.SoulRecycle.util.RecyclePermissions;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class RecycleGuiService {

    private final JavaPlugin plugin;
    private PluginConfig config;
    private GuiLayout layout;
    private GuiSkin skin;
    private final MessageService messages;
    private final RecyclePreviewService previewService;
    private final RecycleExecutionService executionService;
    private final VaultEconomyBridge economyBridge;
    private final CooldownService cooldownService;
    private final NamespacedKey inputHintKey;
    private final NamespacedKey guiDecorKey;

    public RecycleGuiService(
            JavaPlugin plugin,
            PluginConfig config,
            MessageService messages,
            RecyclePreviewService previewService,
            RecycleExecutionService executionService,
            VaultEconomyBridge economyBridge,
            CooldownService cooldownService
    ) {
        this.plugin = plugin;
        this.config = config;
        this.messages = messages;
        this.previewService = previewService;
        this.executionService = executionService;
        this.economyBridge = economyBridge;
        this.cooldownService = cooldownService;
        this.inputHintKey = new NamespacedKey(plugin, "input-hint");
        this.guiDecorKey = new NamespacedKey(plugin, "gui-decor");
        this.layout = new GuiLayout(config.mainGui());
        this.skin = new GuiSkin(config, messages, layout, inputHintKey, guiDecorKey);
    }

    public void open(Player player) {
        if (!RecyclePermissions.canUse(player)) {
            messages.send(player, "no-permission");
            return;
        }
        RecycleMenu menu = new RecycleMenu(
                plugin,
                player,
                config,
                layout,
                skin,
                messages,
                previewService,
                executionService,
                economyBridge,
                cooldownService
        );
        player.openInventory(menu.getInventory());
    }

    public void reload(PluginConfig config, MessageService messages) {
        this.config = config;
        this.layout = new GuiLayout(config.mainGui());
        this.skin = new GuiSkin(config, messages, layout, inputHintKey, guiDecorKey);
    }
}
