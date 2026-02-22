package me.typical.elorating.config.types;

import de.exlll.configlib.Comment;
import de.exlll.configlib.Configuration;

@Configuration
public class EloLockConfig {

    @Comment("Minimum elo threshold below which a player's elo is locked from going lower (0 = disabled)")
    private int lockThreshold = 0;

    @Comment("Default lock duration in hours when using /eloadmin lock without specifying a duration")
    private int defaultLockDurationHours = 24;

    public int getLockThreshold() { return lockThreshold; }
    public int getDefaultLockDurationHours() { return defaultLockDurationHours; }
}
