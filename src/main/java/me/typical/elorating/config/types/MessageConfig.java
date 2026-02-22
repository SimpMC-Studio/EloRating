package me.typical.elorating.config.types;

import de.exlll.configlib.Comment;
import de.exlll.configlib.Configuration;

@Configuration
public class MessageConfig {

    @Comment("Shown to the killer after a PvP kill")
    private String eloGained = "&aYou gained &e{change} Elo &afrom killing &e{victim}&a! &7({old} -> {new})";

    @Comment("Shown to the victim after dying to a player")
    private String eloLost = "&cYou lost &e{change} Elo &cfrom being killed by &e{killer}&c! &7({old} -> {new})";

    @Comment("Shown when anti-farm limit is reached")
    private String antiFarm = "&cNo elo change: you have already killed &e{victim} &ctoo many times today.";

    @Comment("Shown when killer is elo-locked")
    private String killerLocked = "&cYou cannot gain elo while your account is locked.";

    @Comment("Shown when victim is elo-locked")
    private String victimLocked = "&cYou cannot lose elo while your account is locked.";

    @Comment("Shown when viewing own elo stats (/elo)")
    private String eloSelf = "&7Your Elo: &e{elo} &7| Rank: {rank} &7| W/L: &a{wins}&7/&c{losses} &7| Streak: &e{streak}";

    @Comment("Shown when looking up another player (/elo lookup)")
    private String eloLookup = "&7{player}&7's Elo: &e{elo} &7| Rank: {rank} &7| W/L: &a{wins}&7/&c{losses}";

    @Comment("Header for /elo top leaderboard")
    private String topHeader = "&6--- &eElo Leaderboard &6---";

    @Comment("Each line in the leaderboard (index starts at 1)")
    private String topEntry = "&7#{position} &e{player} &7- &b{elo} &7({rank})";

    @Comment("Shown when no leaderboard data is available")
    private String topEmpty = "&cNo players found on the leaderboard.";

    @Comment("History GUI title")
    private String historyTitle = "Match History";

    @Comment("Lore line for a won match in history GUI")
    private String historyWon = "&aWon vs {opponent}";

    @Comment("Lore line for a lost match in history GUI")
    private String historyLost = "&cLost to {opponent}";

    @Comment("Lore line showing elo change in history GUI")
    private String historyEloChange = "&7Elo: {change}";

    @Comment("Lore line showing date in history GUI")
    private String historyDate = "&7Date: {date}";

    @Comment("Shown when a player is not found")
    private String playerNotFound = "&cPlayer not found: &e{player}";

    @Comment("Shown when player does not have permission")
    private String noPermission = "&cYou do not have permission to use this command.";

    @Comment("Shown on /eloadmin reload success")
    private String reloadSuccess = "&aConfiguration reloaded successfully.";

    @Comment("Shown on /eloadmin set/add/remove/reset success")
    private String adminEloUpdated = "&aElo for &e{player} &ahas been updated to &e{elo}&a.";

    @Comment("Shown on /eloadmin lock success")
    private String adminLocked = "&aElo for &e{player} &ahas been locked for &e{duration}&a.";

    @Comment("Shown on /eloadmin unlock success")
    private String adminUnlocked = "&aElo lock for &e{player} &ahas been removed.";

    @Comment("Shown when no match history exists")
    private String historyEmpty = "&cNo match history found.";

    // Getters
    public String getEloGained() { return eloGained; }
    public String getEloLost() { return eloLost; }
    public String getAntiFarm() { return antiFarm; }
    public String getKillerLocked() { return killerLocked; }
    public String getVictimLocked() { return victimLocked; }
    public String getEloSelf() { return eloSelf; }
    public String getEloLookup() { return eloLookup; }
    public String getTopHeader() { return topHeader; }
    public String getTopEntry() { return topEntry; }
    public String getTopEmpty() { return topEmpty; }
    public String getHistoryTitle() { return historyTitle; }
    public String getHistoryWon() { return historyWon; }
    public String getHistoryLost() { return historyLost; }
    public String getHistoryEloChange() { return historyEloChange; }
    public String getHistoryDate() { return historyDate; }
    public String getPlayerNotFound() { return playerNotFound; }
    public String getNoPermission() { return noPermission; }
    public String getReloadSuccess() { return reloadSuccess; }
    public String getAdminEloUpdated() { return adminEloUpdated; }
    public String getAdminLocked() { return adminLocked; }
    public String getAdminUnlocked() { return adminUnlocked; }
    public String getHistoryEmpty() { return historyEmpty; }
}
