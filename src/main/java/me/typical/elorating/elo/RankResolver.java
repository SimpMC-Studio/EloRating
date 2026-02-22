package me.typical.elorating.elo;

import me.typical.elorating.config.ConfigManager;
import me.typical.elorating.config.types.MainConfig;

import java.util.List;

public final class RankResolver {

    private RankResolver() {}

    public static Rank getRank(int elo) {
        Rank[] ranks = Rank.values();
        Rank result = ranks[0];
        for (Rank rank : ranks) {
            if (elo >= rank.getMinElo()) {
                result = rank;
            } else {
                break;
            }
        }
        return result;
    }

    /**
     * Returns the display name for a rank using the configured tier names.
     */
    public static String getDisplayName(Rank rank, MainConfig config) {
        List<String> tierNames = config.getTierNames();
        int index = rank.ordinal();
        if (index < tierNames.size()) {
            return tierNames.get(index);
        }
        return rank.name();
    }
}
