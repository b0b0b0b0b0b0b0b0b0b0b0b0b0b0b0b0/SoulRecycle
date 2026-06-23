package bm.b0b0b0.SoulRecycle.command;

import bm.b0b0b0.SoulRecycle.SoulRecycle;
import bm.b0b0b0.SoulRecycle.SoulRecycleRuntime;
import bm.b0b0b0.SoulRecycle.config.ConfigurationLoader;
import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.integration.VaultEconomyBridge;
import bm.b0b0b0.SoulRecycle.message.MessageService;
import bm.b0b0b0.SoulRecycle.model.RecycleOutput;
import bm.b0b0b0.SoulRecycle.model.RecyclePreview;
import bm.b0b0b0.SoulRecycle.model.RecycleRule;
import bm.b0b0b0.SoulRecycle.util.MaterialParser;
import bm.b0b0b0.SoulRecycle.util.PluginConsole;
import bm.b0b0b0.SoulRecycle.util.RecyclePermissions;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@SuppressWarnings("UnstableApiUsage")
public final class RecycleCommandRegistrar {

    private static final int LIST_PAGE_SIZE = 10;
    private static final String[] COMMAND_ROOTS = {"recycle", "recycler", "soulrecycle"};

    private final SoulRecycle plugin;
    private final SoulRecycleRuntime runtime;
    private final MessageService messages;
    private final ConfigurationLoader configurationLoader;
    private final VaultEconomyBridge economyBridge;

    public RecycleCommandRegistrar(
            SoulRecycle plugin,
            SoulRecycleRuntime runtime,
            MessageService messages,
            ConfigurationLoader configurationLoader,
            VaultEconomyBridge economyBridge
    ) {
        this.plugin = plugin;
        this.runtime = runtime;
        this.messages = messages;
        this.configurationLoader = configurationLoader;
        this.economyBridge = economyBridge;
    }

    public void register() {
        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            for (String root : COMMAND_ROOTS) {
                event.registrar().register(buildRecycleTree(root).build());
            }
        });
    }

    private LiteralArgumentBuilder<CommandSourceStack> buildRecycleTree(String root) {
        return Commands.literal(root)
                .requires(this::canUse)
                .executes(this::openGui)
                .then(Commands.literal("gui").executes(this::openGui))
                .then(Commands.literal("reload")
                        .requires(this::canAdmin)
                        .executes(this::reload))
                .then(Commands.literal("list")
                        .requires(this::canAdmin)
                        .executes(context -> listRules(context, 1))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(context -> listRules(context, IntegerArgumentType.getInteger(context, "page")))))
                .then(Commands.literal("test")
                        .requires(this::canAdmin)
                        .then(Commands.argument("material", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    String remaining = builder.getRemaining().toLowerCase();
                                    for (int index = 0; index < runtime.ruleRegistry().orderedRules().size(); index++) {
                                        RecycleRule rule = runtime.ruleRegistry().orderedRules().get(index);
                                        String name = rule.match().material().name().toLowerCase();
                                        if (name.startsWith(remaining)) {
                                            builder.suggest(name);
                                        }
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(this::testMaterial)));
    }

    private boolean canUse(CommandSourceStack source) {
        return RecyclePermissions.canUse(source.getSender());
    }

    private boolean canAdmin(CommandSourceStack source) {
        return source.getSender().isOp();
    }

    private int openGui(CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.getSource().getSender();
        if (notifyIfNotReady(sender)) {
            return 0;
        }
        if (!(sender instanceof Player player)) {
            messages.send(sender, "player-only");
            return 0;
        }
        runtime.guiService().open(player);
        return Command.SINGLE_SUCCESS;
    }

    private int reload(CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.getSource().getSender();
        PluginConfig config = configurationLoader.load();
        messages.reload();
        economyBridge.hook();
        runtime.refreshConfig(config);
        runtime.ruleRegistry().reload(config);
        runtime.previewService().reload(config, config.materialBlacklist());
        runtime.executionService().reload(config);
        runtime.guiService().reload(config, messages);
        Runnable integrationReload = runtime.integrationReload();
        if (integrationReload != null) {
            integrationReload.run();
        }
        messages.send(sender, "reload-success");
        PluginConsole.step("Reload complete — rules: "
                + runtime.ruleRegistry().orderedRules().size()
                + ", material blacklist: "
                + config.materialBlacklist().size());
        return Command.SINGLE_SUCCESS;
    }

    private int listRules(CommandContext<CommandSourceStack> context, int page) {
        CommandSender sender = context.getSource().getSender();
        if (notifyIfNotReady(sender)) {
            return 0;
        }
        List<RecycleRule> rules = runtime.ruleRegistry().orderedRules();
        if (rules.isEmpty()) {
            messages.send(sender, "admin.list-empty");
            return Command.SINGLE_SUCCESS;
        }
        int pages = (rules.size() + LIST_PAGE_SIZE - 1) / LIST_PAGE_SIZE;
        int safePage = Math.min(Math.max(page, 1), pages);
        int start = (safePage - 1) * LIST_PAGE_SIZE;
        int end = Math.min(start + LIST_PAGE_SIZE, rules.size());
        messages.send(sender, "admin.list-header", "page", String.valueOf(safePage), "pages", String.valueOf(pages));
        for (int index = start; index < end; index++) {
            RecycleRule rule = rules.get(index);
            messages.send(sender, "admin.list-entry", "id", rule.id(), "material", rule.match().material().name());
        }
        return Command.SINGLE_SUCCESS;
    }

    private int testMaterial(CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.getSource().getSender();
        if (notifyIfNotReady(sender)) {
            return 0;
        }
        String raw = StringArgumentType.getString(context, "material");
        Material material = MaterialParser.parse(raw);
        if (material == null || material.isAir()) {
            messages.send(sender, "admin.test-unknown-material", "material", raw);
            return 0;
        }
        ItemStack stack = new ItemStack(material);
        RecyclePreview preview = runtime.previewService().preview(stack);
        if (!preview.allowed()) {
            messages.send(sender, "admin.test-denied", "material", material.name());
            return Command.SINGLE_SUCCESS;
        }
        messages.send(sender, "admin.test-result",
                "material", material.name(),
                "outputs", formatOutputs(preview.outputs()),
                "chance", String.valueOf(preview.successChance()));
        return Command.SINGLE_SUCCESS;
    }

    private String formatOutputs(List<RecycleOutput> outputs) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < outputs.size(); index++) {
            if (index > 0) {
                builder.append(", ");
            }
            RecycleOutput output = outputs.get(index);
            builder.append(output.material().name()).append('×').append(output.amount());
        }
        return builder.toString();
    }

    private boolean notifyIfNotReady(CommandSender sender) {
        if (runtime.isReady()) {
            return false;
        }
        messages.send(sender, "not-ready");
        return true;
    }
}
