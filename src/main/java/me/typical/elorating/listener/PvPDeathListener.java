package me.typical.elorating.listener;

import com.tcoded.folialib.FoliaLib;
import me.typical.elorating.EloPlugin;
import me.typical.elorating.config.types.MainConfig;
import me.typical.elorating.config.types.MessageConfig;
import me.typical.elorating.database.MatchRepository;
import me.typical.elorating.database.PlayerRepository;
import me.typical.elorating.elo.EloCalculator;
import me.typical.elorating.elo.Rank;
import me.typical.elorating.elo.RankResolver;
import me.typical.elorating.model.MatchRecord;
import me.typical.elorating.model.PlayerData;
import me.typical.elorating.service.IService;
import me.typical.elorating.tracker.DailyKillTracker;
import me.typical.elorating.util.MessageUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.Map;
import java.util.UUID;

public class PvPDeathListener implements IService, Listener {

    private final EloPlugin plugin;
    private final DailyKillTracker killTracker = new DailyKillTracker();

    public PvPDeathListener(EloPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void setup() {}

    @Override
    public void shutdown() {}

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;

        UUID victimUuid = victim.getUniqueId();
        UUID killerUuid = killer.getUniqueId();
        String killerName = killer.getName();
        String victimName = victim.getName();

        FoliaLib foliaLib = plugin.getFoliaLib();
        PlayerRepository playerRepo = plugin.getPlayerRepository();
        MatchRepository matchRepo = plugin.getMatchRepository();

        foliaLib.getScheduler().runAsync(task -> {
            MainConfig mainConfig = plugin.getConfigManager().getConfig(MainConfig.class);
            MessageConfig messages = plugin.getConfigManager().getConfig(MessageConfig.class);

            PlayerData killerData = playerRepo.getOrCreate(killerUuid);
            PlayerData victimData = playerRepo.getOrCreate(victimUuid);

            // Anti-farm check
            int killCount = killTracker.recordKill(killerUuid, victimUuid);
            if (killCount > mainConfig.getAntiFarmLimit()) {
                foliaLib.getScheduler().runAtEntity(killer, t ->
                        MessageUtil.send(killer, messages.getAntiFarm(),
                                Map.of("victim", victimName))
                );
                return;
            }

            boolean killerLocked = killerData.isLocked();
            boolean victimLocked = victimData.isLocked();
            int kFactor = mainConfig.getKFactor();

            int killerOldElo = killerData.elo();
            int victimOldElo = victimData.elo();

            int killerChange = killerLocked ? 0 : EloCalculator.eloChange(killerOldElo, victimOldElo, true, kFactor);
            int victimChange = victimLocked ? 0 : EloCalculator.eloChange(victimOldElo, killerOldElo, false, kFactor);

            int killerNewElo = killerLocked ? killerOldElo : Math.max(0, killerOldElo + killerChange);
            int victimNewElo = victimLocked ? victimOldElo : Math.max(0, victimOldElo + victimChange);

            PlayerData updatedKiller = killerLocked ? killerData : killerData.withWin(killerNewElo);
            PlayerData updatedVictim = victimLocked ? victimData : victimData.withLoss(victimNewElo);

            playerRepo.save(updatedKiller);
            playerRepo.save(updatedVictim);

            long now = System.currentTimeMillis();
            if (!killerLocked) {
                matchRepo.save(new MatchRecord(0, killerUuid, victimUuid, killerChange, now, true));
            }
            if (!victimLocked) {
                matchRepo.save(new MatchRecord(0, victimUuid, killerUuid, victimChange, now, false));
            }

            plugin.getHookManager().updateCache(killerUuid, updatedKiller);
            plugin.getHookManager().updateCache(victimUuid, updatedVictim);

            String killerRankName = RankResolver.getDisplayName(RankResolver.getRank(killerNewElo), mainConfig);
            String victimRankName = RankResolver.getDisplayName(RankResolver.getRank(victimNewElo), mainConfig);

            // Capture primitives for lambda
            int kOldElo = killerOldElo;
            int kNewElo = killerNewElo;
            int kChange = killerChange;
            int vOldElo = victimOldElo;
            int vNewElo = victimNewElo;
            int vChange = victimChange;

            foliaLib.getScheduler().runAtEntity(killer, t -> {
                if (killerLocked) {
                    MessageUtil.send(killer, messages.getKillerLocked());
                } else {
                    MessageUtil.send(killer, messages.getEloGained(), Map.of(
                            "change", String.valueOf(Math.abs(kChange)),
                            "victim", victimName,
                            "old", String.valueOf(kOldElo),
                            "new", String.valueOf(kNewElo),
                            "rank", killerRankName
                    ));
                }
            });

            foliaLib.getScheduler().runAtEntity(victim, t -> {
                if (victimLocked) {
                    MessageUtil.send(victim, messages.getVictimLocked());
                } else {
                    MessageUtil.send(victim, messages.getEloLost(), Map.of(
                            "change", String.valueOf(Math.abs(vChange)),
                            "killer", killerName,
                            "old", String.valueOf(vOldElo),
                            "new", String.valueOf(vNewElo),
                            "rank", victimRankName
                    ));
                }
            });
        });
    }
}
