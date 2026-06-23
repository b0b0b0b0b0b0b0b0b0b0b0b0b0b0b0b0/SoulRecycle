package bm.b0b0b0.SoulRecycle.service;

import bm.b0b0b0.SoulRecycle.model.RecycleDamagedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleDenyReason;
import bm.b0b0b0.SoulRecycle.model.RecycleEnchantedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleMatch;
import bm.b0b0b0.SoulRecycle.model.RecycleNamedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleRule;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

public final class RecyclePolicyChecker {

    public RecycleDenyReason denyReason(ItemStack stack, RecycleRule rule) {
        if (stack == null || stack.isEmpty() || rule == null) {
            return RecycleDenyReason.UNKNOWN;
        }
        RecycleMatch match = rule.match();
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return null;
        }

        if (meta.hasEnchants() && match.enchanted() == RecycleEnchantedPolicy.DENY) {
            return RecycleDenyReason.ENCHANTED;
        }
        if (meta.hasDisplayName() && match.named() == RecycleNamedPolicy.DENY) {
            return RecycleDenyReason.NAMED;
        }

        int maxDurability = stack.getType().getMaxDurability();
        if (maxDurability <= 0 || !(meta instanceof Damageable damageable)) {
            return null;
        }

        int damage = damageable.getDamage();
        if (match.damaged() == RecycleDamagedPolicy.DENY && damage > 0) {
            return RecycleDenyReason.LOW_DURABILITY;
        }

        Double minPercent = match.minDurabilityPercent();
        if (minPercent != null) {
            double remainingPercent = (maxDurability - damage) * 100.0D / maxDurability;
            if (remainingPercent < minPercent) {
                return RecycleDenyReason.LOW_DURABILITY;
            }
        }

        return null;
    }

    public double durabilityRatio(ItemStack stack, RecycleMatch match) {
        if (match.damaged() != RecycleDamagedPolicy.SCALE_OUTPUT) {
            return 1.0D;
        }
        int max = stack.getType().getMaxDurability();
        if (max <= 0) {
            return 1.0D;
        }
        ItemMeta meta = stack.getItemMeta();
        if (!(meta instanceof Damageable damageable)) {
            return 1.0D;
        }
        return Math.max(0.0D, (max - damageable.getDamage()) / (double) max);
    }

    public int remainingDurabilityPercent(ItemStack stack) {
        int max = stack.getType().getMaxDurability();
        if (max <= 0) {
            return 100;
        }
        ItemMeta meta = stack.getItemMeta();
        if (!(meta instanceof Damageable damageable)) {
            return 100;
        }
        return (int) Math.floor((max - damageable.getDamage()) * 100.0D / max);
    }
}
