package bm.b0b0b0.SoulRecycle.service;

import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.config.settings.SoulRecycleSettings;
import bm.b0b0b0.SoulRecycle.model.RecycleEnchantedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleOutput;
import bm.b0b0b0.SoulRecycle.model.RecycleRule;
import bm.b0b0b0.SoulRecycle.model.ScavengePreview;
import bm.b0b0b0.SoulRecycle.util.RecycleOutputMath;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

public final class ScavengeRollService {

    public ScavengePreview preview(
            PluginConfig config,
            ItemStack stack,
            RecycleRule rule,
            double durabilityRatio,
            int stackSize,
            int craftBatches
    ) {
        if (!config.scavengeEnabled()) {
            return ScavengePreview.inactive();
        }
        SoulRecycleSettings.ScavengeSettings scavenge = config.scavenge();
        int totalIngredients = rule.outputs().size();
        int eligible = eligibleIngredientCount(config, durabilityRatio, totalIngredients);
        int enchantCount = enchantCount(stack);
        boolean enchantBooks = config.scavengeEnchantsEnabled()
                && rule.match().enchanted() == RecycleEnchantedPolicy.STRIP
                && enchantCount > 0;
        boolean probabilistic = config.scavengeMaterialsEnabled();
        return new ScavengePreview(
                true,
                totalBreakChance(config, stack, durabilityRatio),
                scavenge.materials.extractChance,
                eligible,
                totalIngredients,
                enchantBooks,
                enchantCount,
                craftBatches,
                stackSize,
                probabilistic
        );
    }

    public int rollSurvivingBatches(
            PluginConfig config,
            ItemStack stack,
            double durabilityRatio,
            int craftYield
    ) {
        int batches = RecycleOutputMath.craftBatches(stack.getAmount(), craftYield);
        if (batches <= 0) {
            return 0;
        }
        if (!config.scavengeEnabled()) {
            return batches;
        }
        int survived = 0;
        for (int index = 0; index < batches; index++) {
            if (!rollBreak(config, stack, durabilityRatio)) {
                survived++;
            }
        }
        return survived;
    }

    public boolean rollBreak(PluginConfig config, ItemStack stack, double durabilityRatio) {
        if (!config.scavengeEnabled()) {
            return false;
        }
        int chance = totalBreakChance(config, stack, durabilityRatio);
        if (chance <= 0) {
            return false;
        }
        if (chance >= 100) {
            return true;
        }
        return ThreadLocalRandom.current().nextInt(100) < chance;
    }

    public List<RecycleOutput> rollMaterials(
            PluginConfig config,
            ItemStack stack,
            RecycleRule rule,
            double durabilityRatio
    ) {
        List<RecycleOutput> base = rule.outputs();
        int multiplier = Math.max(1, stack.getAmount());
        if (!config.scavengeEnabled() || !config.scavengeMaterialsEnabled()) {
            return RecycleOutputMath.scale(base, durabilityRatio, multiplier, rule.craftYield());
        }

        int eligible = eligibleIngredientCount(config, durabilityRatio, base.size());
        if (eligible <= 0) {
            return List.of();
        }

        int batches = RecycleOutputMath.craftBatches(multiplier, rule.craftYield());
        if (batches <= 0) {
            return List.of();
        }

        int extractChance = config.scavenge().materials.extractChance;
        List<RecycleOutput> result = new ArrayList<>(eligible);
        for (int index = 0; index < eligible; index++) {
            RecycleOutput output = base.get(index);
            int perBatch = output.amount();
            if (perBatch <= 0) {
                continue;
            }
            int total = 0;
            for (int batch = 0; batch < batches; batch++) {
                if (extractChance >= 100 || ThreadLocalRandom.current().nextInt(100) < extractChance) {
                    total += perBatch;
                }
            }
            if (total > 0) {
                result.add(new RecycleOutput(output.material(), total));
            }
        }
        if (result.isEmpty() && config.scavenge().materials.guaranteeMinOne) {
            RecycleOutput fallback = base.get(ThreadLocalRandom.current().nextInt(eligible));
            if (fallback.amount() > 0) {
                result.add(new RecycleOutput(fallback.material(), fallback.amount()));
            }
        }
        return result;
    }

    public List<ItemStack> rollEnchantBooks(PluginConfig config, ItemStack stack, RecycleRule rule) {
        if (!config.scavengeEnabled() || !config.scavengeEnchantsEnabled()) {
            return List.of();
        }
        if (rule.match().enchanted() != RecycleEnchantedPolicy.STRIP) {
            return List.of();
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null || !meta.hasEnchants()) {
            return List.of();
        }

        SoulRecycleSettings.ScavengeEnchantSettings enchants = config.scavenge().enchants;
        List<ItemStack> books = new ArrayList<>();
        for (Map.Entry<Enchantment, Integer> entry : meta.getEnchants().entrySet()) {
            ItemStack book = rollEnchantBook(
                    entry.getKey(),
                    entry.getValue(),
                    enchants.baseFailChance,
                    enchants.levelFailScale,
                    enchants.degrade
            );
            if (book != null) {
                books.add(book);
            }
        }
        return books;
    }

    public int totalBreakChance(PluginConfig config, ItemStack stack, double durabilityRatio) {
        if (!config.scavengeEnabled()) {
            return 0;
        }
        SoulRecycleSettings.ScavengeBreakSettings breakSettings = config.scavenge().breakChance;
        int chance = breakSettings.baseChance + breakSettings.perEnchant * enchantCount(stack);
        if (breakSettings.durabilityExtraMax > 0) {
            double missingRatio = 1.0D - Math.max(0.0D, Math.min(1.0D, durabilityRatio));
            chance += (int) Math.round(missingRatio * breakSettings.durabilityExtraMax);
        }
        return Math.min(Math.max(chance, 0), breakSettings.maxChance);
    }

    private ItemStack rollEnchantBook(
            Enchantment enchantment,
            int level,
            int baseFail,
            int levelFailScale,
            SoulRecycleSettings.ScavengeDegradeSettings degrade
    ) {
        int failChance = enchantFailChance(enchantment, level, baseFail, levelFailScale);
        if (rollPercent(failChance)) {
            if (!degrade.enabled || level <= 1) {
                return null;
            }
            int degradeFail = enchantFailChance(enchantment, level, degrade.baseFailChance, degrade.levelFailScale);
            if (rollPercent(degradeFail)) {
                return null;
            }
            return createEnchantedBook(enchantment, level - 1);
        }
        return createEnchantedBook(enchantment, level);
    }

    private int enchantFailChance(Enchantment enchantment, int level, int baseFail, int levelFailScale) {
        int maxLevel = Math.max(1, enchantment.getMaxLevel());
        int scaled = (int) Math.round(levelFailScale * (level / (double) maxLevel));
        return Math.min(100, Math.max(0, baseFail + scaled));
    }

    private int eligibleIngredientCount(PluginConfig config, double durabilityRatio, int total) {
        if (total <= 0) {
            return 0;
        }
        if (!config.scavengeMaterialsEnabled() || !config.scavenge().materials.durabilityLimitsSlots) {
            return total;
        }
        double ratio = Math.max(0.0D, Math.min(1.0D, durabilityRatio));
        int eligible = Math.max(0, (int) Math.floor(ratio * total));
        if (eligible == 0 && ratio > 0.0D) {
            return 1;
        }
        return eligible;
    }

    private ItemStack createEnchantedBook(Enchantment enchantment, int level) {
        if (level <= 0) {
            return null;
        }
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) book.getItemMeta();
        meta.addStoredEnchant(enchantment, level, true);
        book.setItemMeta(meta);
        return book;
    }

    private int enchantCount(ItemStack stack) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null || !meta.hasEnchants()) {
            return 0;
        }
        return meta.getEnchants().size();
    }

    private boolean rollPercent(int chance) {
        if (chance <= 0) {
            return false;
        }
        if (chance >= 100) {
            return true;
        }
        return ThreadLocalRandom.current().nextInt(100) < chance;
    }

    public double durabilityRatio(ItemStack stack) {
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
}
