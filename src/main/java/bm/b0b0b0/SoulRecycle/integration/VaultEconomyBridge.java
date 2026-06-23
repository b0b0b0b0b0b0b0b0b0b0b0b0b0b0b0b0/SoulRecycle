package bm.b0b0b0.SoulRecycle.integration;

import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.service.EconomyBridge;
import bm.b0b0b0.SoulRecycle.util.RecyclePermissions;
import java.text.DecimalFormat;
import java.util.List;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class VaultEconomyBridge implements EconomyBridge {

    private static final DecimalFormat COST_FORMAT = new DecimalFormat("#0.##");

    private final PluginConfig config;
    private Economy economy;

    public VaultEconomyBridge(PluginConfig config) {
        this.config = config;
        hook();
    }

    public void hook() {
        economy = null;
        if (!config.vaultEnabled()) {
            return;
        }
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return;
        }
        RegisteredServiceProvider<Economy> provider = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (provider != null) {
            economy = provider.getProvider();
        }
    }

    @Override
    public boolean available() {
        return economy != null;
    }

    @Override
    public double discountedCost(Player player, double baseCost) {
        if (baseCost <= 0.0D || RecyclePermissions.bypassCost(player)) {
            return 0.0D;
        }
        List<Integer> tiers = config.discountTiers();
        for (int index = 0; index < tiers.size(); index++) {
            int percent = tiers.get(index);
            if (percent <= 0 || percent > 100) {
                continue;
            }
            if (player.hasPermission("soulrecycle.discount." + percent)) {
                return baseCost * (100 - percent) / 100.0D;
            }
        }
        return baseCost;
    }

    @Override
    public boolean has(Player player, double amount) {
        if (amount <= 0.0D || economy == null) {
            return true;
        }
        return economy.has(player, amount);
    }

    @Override
    public boolean withdraw(Player player, double amount) {
        if (amount <= 0.0D || economy == null) {
            return true;
        }
        return economy.withdrawPlayer(player, amount).transactionSuccess();
    }

    @Override
    public boolean deposit(Player player, double amount) {
        if (amount <= 0.0D || economy == null) {
            return true;
        }
        return economy.depositPlayer(player, amount).transactionSuccess();
    }

    @Override
    public String formatCost(double amount) {
        return COST_FORMAT.format(amount) + config.currencyLabel();
    }
}
