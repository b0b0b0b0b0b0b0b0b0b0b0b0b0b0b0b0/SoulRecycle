package bm.b0b0b0.SoulRecycle.util;

import org.bukkit.Bukkit;

public final class PluginConsole {

    public static final String PREFIX = "\u001B[37m[\u001B[90mSoulRecycle\u001B[37m]\u001B[0m ";

    private static final String GRAY = "\u001B[90m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RESET = "\u001B[0m";

    private PluginConsole() {
    }

    public static void step(String message) {
        Bukkit.getConsoleSender().sendMessage(PREFIX + GRAY + message + RESET);
    }

    public static void warn(String message) {
        Bukkit.getConsoleSender().sendMessage(PREFIX + YELLOW + message + RESET);
    }

    public static void success(String message) {
        Bukkit.getConsoleSender().sendMessage(PREFIX + GREEN + message + RESET);
    }
}
