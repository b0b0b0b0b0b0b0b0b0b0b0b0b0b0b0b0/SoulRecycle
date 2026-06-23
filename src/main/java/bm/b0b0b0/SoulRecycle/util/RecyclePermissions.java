package bm.b0b0b0.SoulRecycle.util;

import org.bukkit.command.CommandSender;

public final class RecyclePermissions {

    private RecyclePermissions() {
    }

    public static boolean canUse(CommandSender sender) {
        return sender.isOp() || sender.hasPermission(RecyclePermissionNodes.USE);
    }

    public static boolean bypassCost(CommandSender sender) {
        return sender.hasPermission(RecyclePermissionNodes.BYPASS);
    }
}
