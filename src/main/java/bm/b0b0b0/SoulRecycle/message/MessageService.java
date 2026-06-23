package bm.b0b0b0.SoulRecycle.message;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class MessageService {

    private static final int MESSAGES_VERSION = 6;

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private final JavaPlugin plugin;
    private File messagesFile;
    private FileConfiguration messages;
    private YamlConfiguration jarMessages;

    public MessageService(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messages = YamlConfiguration.loadConfiguration(messagesFile);
        loadJarMessages();
        mergeDefaults(messages, "messages.yml");
        mergeMissingKeys();
        upgradeMessagesIfNeeded();
        saveQuietly();
    }

    public void reload() {
        messages = YamlConfiguration.loadConfiguration(messagesFile);
        loadJarMessages();
        mergeDefaults(messages, "messages.yml");
        mergeMissingKeys();
        upgradeMessagesIfNeeded();
        saveQuietly();
    }

    public void send(CommandSender sender, String key) {
        send(sender, key, Map.of());
    }

    public void send(CommandSender sender, String key, String... pairs) {
        send(sender, key, toMap(pairs));
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        sender.sendMessage(component(key, placeholders));
    }

    public Component component(String key, Map<String, String> placeholders) {
        return LEGACY.deserialize(applyPlaceholders(resolveString(key), placeholders));
    }

    public Component component(String key, String... pairs) {
        return component(key, toMap(pairs));
    }

    public List<Component> loreComponents(String key, Map<String, String> placeholders) {
        List<String> lines = lore(key, placeholders);
        List<Component> result = new ArrayList<>(lines.size());
        for (int index = 0; index < lines.size(); index++) {
            result.add(LEGACY.deserialize(lines.get(index)));
        }
        return result;
    }

    public List<String> lore(String key, Map<String, String> placeholders) {
        List<String> source = messages.getStringList(key);
        if (source.isEmpty() && jarMessages != null) {
            source = jarMessages.getStringList(key);
        }
        if (source.isEmpty()) {
            String single = resolveString(key);
            if (single == null || single.equals(key)) {
                return List.of();
            }
            source = List.of(single);
        }
        List<String> result = new ArrayList<>(source.size());
        for (int index = 0; index < source.size(); index++) {
            result.add(applyPlaceholders(source.get(index), placeholders));
        }
        return result;
    }

    public String plain(String key, Map<String, String> placeholders) {
        return applyPlaceholders(resolveString(key), placeholders);
    }

    private String resolveString(String key) {
        String value = messages.getString(key);
        if (value != null) {
            return value;
        }
        if (jarMessages != null) {
            String fromJar = jarMessages.getString(key);
            if (fromJar != null) {
                return fromJar;
            }
        }
        return key;
    }

    private void loadJarMessages() {
        InputStream stream = plugin.getResource("messages.yml");
        if (stream == null) {
            jarMessages = null;
            return;
        }
        jarMessages = YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }

    private Map<String, String> toMap(String... pairs) {
        Map<String, String> map = new HashMap<>();
        for (int index = 0; index + 1 < pairs.length; index += 2) {
            map.put(pairs[index], pairs[index + 1]);
        }
        return map;
    }

    private String applyPlaceholders(String raw, Map<String, String> placeholders) {
        if (raw == null) {
            return "";
        }
        String prefix = messages.getString("prefix", "");
        Map<String, String> merged = new HashMap<>(placeholders);
        merged.putIfAbsent("prefix", prefix);
        for (Map.Entry<String, String> entry : merged.entrySet()) {
            raw = raw.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return raw;
    }

    private void mergeDefaults(FileConfiguration target, String resourceName) {
        InputStream stream = plugin.getResource(resourceName);
        if (stream == null) {
            return;
        }
        YamlConfiguration defaults = YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
        target.setDefaults(defaults);
        target.options().copyDefaults(true);
    }

    private void mergeMissingKeys() {
        if (jarMessages == null) {
            loadJarMessages();
        }
        if (jarMessages == null) {
            return;
        }
        for (String key : jarMessages.getKeys(true)) {
            if (key.startsWith("_meta") || jarMessages.isConfigurationSection(key)) {
                continue;
            }
            if (!messages.contains(key)) {
                messages.set(key, jarMessages.get(key));
            }
        }
    }

    private void upgradeMessagesIfNeeded() {
        int version = messages.getInt("_meta.version", 0);
        if (version >= MESSAGES_VERSION) {
            return;
        }
        mergeMissingKeys();
        messages.set("_meta.version", MESSAGES_VERSION);
    }

    private void saveQuietly() {
        try {
            messages.save(messagesFile);
        } catch (IOException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not save messages.yml", exception);
        }
    }
}
