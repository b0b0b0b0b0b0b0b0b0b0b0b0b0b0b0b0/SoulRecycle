package bm.b0b0b0.SoulRecycle.service;

import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Player;

public final class CooldownService {

    private static final long MINUTE_MS = 60_000L;

    private final PluginConfig config;
    private final Map<UUID, Long> lastRecycleMs = new HashMap<>();
    private final Map<UUID, MinuteWindow> minuteWindows = new HashMap<>();

    public CooldownService(PluginConfig config) {
        this.config = config;
    }

    public void clear(UUID playerId) {
        lastRecycleMs.remove(playerId);
        minuteWindows.remove(playerId);
    }

    public long remainingCooldownMs(Player player) {
        if (player.isOp()) {
            return 0L;
        }
        Long last = lastRecycleMs.get(player.getUniqueId());
        if (last == null) {
            return 0L;
        }
        long elapsed = System.currentTimeMillis() - last;
        long cooldown = config.cooldownMs();
        return elapsed >= cooldown ? 0L : cooldown - elapsed;
    }

    public long remainingCooldownSeconds(Player player) {
        long ms = remainingCooldownMs(player);
        if (ms <= 0L) {
            return 0L;
        }
        return (ms + 999L) / 1000L;
    }

    public boolean isMinuteLimitReached(Player player) {
        int limit = config.maxRecyclesPerMinute();
        if (limit <= 0 || player.isOp()) {
            return false;
        }
        long now = System.currentTimeMillis();
        UUID id = player.getUniqueId();
        MinuteWindow window = minuteWindows.get(id);
        if (window == null || now - window.startMs >= MINUTE_MS) {
            return false;
        }
        return window.count >= limit;
    }

    public void markRecycle(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        lastRecycleMs.put(id, now);

        int limit = config.maxRecyclesPerMinute();
        if (limit <= 0) {
            return;
        }
        MinuteWindow window = minuteWindows.get(id);
        if (window == null || now - window.startMs >= MINUTE_MS) {
            minuteWindows.put(id, new MinuteWindow(now, 1));
            return;
        }
        window.count++;
    }

    private static final class MinuteWindow {
        private final long startMs;
        private int count;

        private MinuteWindow(long startMs, int count) {
            this.startMs = startMs;
            this.count = count;
        }
    }
}
