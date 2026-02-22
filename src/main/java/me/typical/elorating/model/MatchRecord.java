package me.typical.elorating.model;

import java.util.UUID;

public record MatchRecord(
        long id,
        UUID playerUuid,
        UUID opponentUuid,
        int eloChange,
        long timestamp,
        boolean won
) {}
