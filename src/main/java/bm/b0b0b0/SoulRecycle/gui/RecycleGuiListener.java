package bm.b0b0b0.SoulRecycle.gui;

import bm.b0b0b0.SoulRecycle.service.CooldownService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class RecycleGuiListener implements Listener {

    private final CooldownService cooldownService;

    public RecycleGuiListener(CooldownService cooldownService) {
        this.cooldownService = cooldownService;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder(false) instanceof RecycleMenu menu)) {
            return;
        }

        if (isBlockedClick(event)) {
            event.setCancelled(true);
            return;
        }

        int rawSlot = event.getRawSlot();
        int topSize = top.getSize();
        GuiLayout layout = menu.layout();

        if (rawSlot >= 0 && rawSlot < topSize) {
            event.setCancelled(true);
            if (menu.isProcessing() || menu.isClosed()) {
                return;
            }
            if (!menu.hasInput() && layout.isInputDrop(rawSlot)) {
                handleDropSlotClick(event, menu, top, rawSlot);
                return;
            }
            if (menu.hasInput() && layout.isInputHold(rawSlot)) {
                if (!menu.isProcessing()) {
                    event.setCancelled(false);
                    menu.schedulePreviewRefresh();
                }
                return;
            }
            menu.handleAction(rawSlot);
            return;
        }

        if (isShiftToTop(event)) {
            event.setCancelled(true);
            if (menu.isProcessing() || menu.isClosed() || menu.hasInput()) {
                return;
            }
            if (!(event.getWhoClicked() instanceof Player)) {
                return;
            }
            ItemStack moving = event.getCurrentItem();
            if (moving == null || moving.isEmpty()) {
                return;
            }
            menu.tryShiftInsert(moving);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder(false) instanceof RecycleMenu menu)) {
            return;
        }

        event.setCancelled(true);
        if (menu.isProcessing() || menu.isClosed() || menu.hasInput()) {
            return;
        }

        GuiLayout layout = menu.layout();
        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < top.getSize() && rawSlot != layout.inputDrop()) {
                return;
            }
        }
        menu.schedulePreviewRefresh();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder(false) instanceof RecycleMenu menu) {
            menu.onClose();
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cooldownService.clear(event.getPlayer().getUniqueId());
    }

    private boolean isBlockedClick(InventoryClickEvent event) {
        InventoryAction action = event.getAction();
        ClickType click = event.getClick();
        return action == InventoryAction.COLLECT_TO_CURSOR
                || action == InventoryAction.UNKNOWN
                || click == ClickType.DOUBLE_CLICK
                || click == ClickType.SWAP_OFFHAND
                || click == ClickType.CREATIVE
                || (click == ClickType.NUMBER_KEY && event.getRawSlot() >= 0
                && event.getRawSlot() < event.getView().getTopInventory().getSize());
    }

    private boolean isShiftToTop(InventoryClickEvent event) {
        return event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY
                || event.getClick() == ClickType.SHIFT_LEFT
                || event.getClick() == ClickType.SHIFT_RIGHT;
    }

    private void handleDropSlotClick(
            InventoryClickEvent event,
            RecycleMenu menu,
            Inventory top,
            int rawSlot
    ) {
        ItemStack current = top.getItem(rawSlot);
        if (menu.isInputHint(current)) {
            ItemStack cursor = event.getCursor();
            if (cursor != null && !cursor.isEmpty()) {
                top.setItem(rawSlot, cursor.clone());
                event.getView().setCursor(null);
                menu.schedulePreviewRefresh();
            }
            return;
        }
        menu.schedulePreviewRefresh();
    }
}
