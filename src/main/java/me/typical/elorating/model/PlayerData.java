package me.typical.elorating.model;

import java.util.UUID;

public record PlayerData(
        UUID uuid,
        int elo,
        int wins,
        int losses,
        int streak,
        long lockUntil
) {
    public boolean isLocked() {
        return lockUntil > System.currentTimeMillis();
    }

    public PlayerData withElo(int newElo) {
        return new PlayerData(uuid, newElo, wins, losses, streak, lockUntil);
    }

    public PlayerData withWin(int newElo) {
        return new PlayerData(uuid, newElo, wins + 1, losses, Math.max(streak + 1, 1), lockUntil);
    }

    public PlayerData withLoss(int newElo) {
        return new PlayerData(uuid, newElo, wins, losses + 1, Math.min(streak - 1, -1), lockUntil);
    }

    public PlayerData withLock(long lockUntil) {
        return new PlayerData(uuid, elo, wins, losses, streak, lockUntil);
    }
}
