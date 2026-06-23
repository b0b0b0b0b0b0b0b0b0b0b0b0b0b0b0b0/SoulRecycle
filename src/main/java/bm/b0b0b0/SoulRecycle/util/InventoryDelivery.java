package bm.b0b0b0.SoulRecycle.util;

import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class InventoryDelivery {

    private InventoryDelivery() {
    }

    public static boolean deliver(Player player, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return true;
        }
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(stack);
        if (leftover.isEmpty()) {
            return true;
        }
        for (ItemStack drop : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
        return false;
    }
}
