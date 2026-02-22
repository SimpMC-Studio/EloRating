package me.typical.elorating.config.types;

import de.exlll.configlib.Comment;
import de.exlll.configlib.Configuration;

import java.util.List;

@Configuration
public class MainConfig {

    @Comment("Elo K-factor - controls how much elo changes per match (default: 32)")
    private int kFactor = 32;

    @Comment("Default starting elo for new players")
    private int defaultElo = 1000;

    @Comment("Maximum number of times you can kill the same player in 24 hours before anti-farm activates")
    private int antiFarmLimit = 3;

    @Comment("Tier display names in order from lowest to highest (10 tiers)")
    private List<String> tierNames = List.of(
            "&7LT5", "&7HT5", "&6LT4", "&6HT4", "&eLT3", "&eHT3", "&aLT2", "&aHT2", "&bLT1", "&bHT1"
    );

    public int getKFactor() { return kFactor; }
    public int getDefaultElo() { return defaultElo; }
    public int getAntiFarmLimit() { return antiFarmLimit; }
    public List<String> getTierNames() { return tierNames; }
}
