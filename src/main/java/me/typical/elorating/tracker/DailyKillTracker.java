package me.typical.elorating.tracker;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory anti-farm tracker. Resets on restart (acceptable tradeoff for lightweight design).
 * Tracks how many times killer A has killed victim B within a 24-hour window.
 */
public class DailyKillTracker {

    // Key: "killerUUID:victimUUID" -> list of kill timestamps (ms)
    private final Map<String, java.util.List<Long>> killTimes = new ConcurrentHashMap<>();

    private static final long WINDOW_MS = 24 * 60 * 60 * 1000L;

    private String key(UUID killer, UUID victim) {
        return killer + ":" + victim;
    }

    /**
     * Records a kill and returns the total number of kills of this victim by this killer in the last 24h.
     */
    public int recordKill(UUID killer, UUID victim) {
        String key = key(killer, victim);
        long now = System.currentTimeMillis();

        killTimes.compute(key, (k, times) -> {
            if (times == null) times = new java.util.ArrayList<>();
            // Prune entries outside the 24h window
            times.removeIf(t -> now - t > WINDOW_MS);
            times.add(now);
            return times;
        });

        return killTimes.get(key).size();
    }

    /**
     * Returns the current kill count without recording a new kill.
     */
    public int getKillCount(UUID killer, UUID victim) {
        String key = key(killer, victim);
        long now = System.currentTimeMillis();
        var times = killTimes.get(key);
        if (times == null) return 0;
        times.removeIf(t -> now - t > WINDOW_MS);
        return times.size();
    }
}
