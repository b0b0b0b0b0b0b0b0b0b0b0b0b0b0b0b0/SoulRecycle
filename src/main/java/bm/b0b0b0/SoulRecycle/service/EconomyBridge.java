package bm.b0b0b0.SoulRecycle.service;

import org.bukkit.entity.Player;

public interface EconomyBridge {

    boolean available();

    double discountedCost(Player player, double baseCost);

    boolean has(Player player, double amount);

    boolean withdraw(Player player, double amount);

    boolean deposit(Player player, double amount);

    String formatCost(double amount);
}
