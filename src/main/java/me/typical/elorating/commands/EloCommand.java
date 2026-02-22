package me.typical.elorating.commands;

import com.tcoded.folialib.FoliaLib;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.StringArgument;
import dev.jorel.commandapi.executors.PlayerCommandExecutor;
import me.typical.elorating.EloPlugin;
import me.typical.elorating.config.types.MainConfig;
import me.typical.elorating.config.types.MessageConfig;
import me.typical.elorating.database.PlayerRepository;
import me.typical.elorating.elo.Rank;
import me.typical.elorating.elo.RankResolver;
import me.typical.elorating.gui.MatchHistoryGui;
import me.typical.elorating.model.PlayerData;
import me.typical.elorating.util.MessageUtil;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class EloCommand {

    private final EloPlugin plugin;

    public EloCommand(EloPlugin plugin) {
        this.plugin = plugin;
    }

    public void register() {
        new CommandAPICommand("elo")
                .withPermission("elorating.use")
                .withSubcommands(
                        buildTop(),
                        buildHistory(),
                        buildLookup()
                )
                .executesPlayer((PlayerCommandExecutor) (player, args) -> showSelf(player))
                .register();
    }

    private void showSelf(Player player) {
        FoliaLib foliaLib = plugin.getFoliaLib();
        foliaLib.getScheduler().runAsync(task -> {
            PlayerRepository repo = plugin.getPlayerRepository();
            MainConfig mainConfig = plugin.getConfigManager().getConfig(MainConfig.class);
            MessageConfig messages = plugin.getConfigManager().getConfig(MessageConfig.class);

            PlayerData data = repo.getOrCreate(player.getUniqueId());
            Rank rank = RankResolver.getRank(data.elo());
            String rankName = RankResolver.getDisplayName(rank, mainConfig);
            int elo = data.elo();
            int wins = data.wins();
            int losses = data.losses();
            int streak = data.streak();

            foliaLib.getScheduler().runAtEntity(player, t ->
                    MessageUtil.send(player, messages.getEloSelf(), Map.of(
                            "elo", String.valueOf(elo),
                            "rank", rankName,
                            "wins", String.valueOf(wins),
                            "losses", String.valueOf(losses),
                            "streak", String.valueOf(streak)
                    ))
            );
        });
    }

    private CommandAPICommand buildTop() {
        return new CommandAPICommand("top")
                .withPermission("elorating.top")
                .executes((sender, args) -> {
                    FoliaLib foliaLib = plugin.getFoliaLib();
                    foliaLib.getScheduler().runAsync(task -> {
                        PlayerRepository repo = plugin.getPlayerRepository();
                        MainConfig mainConfig = plugin.getConfigManager().getConfig(MainConfig.class);
                        MessageConfig messages = plugin.getConfigManager().getConfig(MessageConfig.class);

                        List<PlayerData> top = repo.getTopPlayers(10);

                        foliaLib.getScheduler().runNextTick(t -> {
                            if (top.isEmpty()) {
                                MessageUtil.send(sender, messages.getTopEmpty());
                                return;
                            }
                            MessageUtil.send(sender, messages.getTopHeader());
                            for (int i = 0; i < top.size(); i++) {
                                PlayerData pd = top.get(i);
                                String playerName = plugin.getServer().getOfflinePlayer(pd.uuid()).getName();
                                if (playerName == null) playerName = pd.uuid().toString().substring(0, 8);
                                Rank rank = RankResolver.getRank(pd.elo());
                                String rankName = RankResolver.getDisplayName(rank, mainConfig);
                                MessageUtil.send(sender, messages.getTopEntry(), Map.of(
                                        "position", String.valueOf(i + 1),
                                        "player", playerName,
                                        "elo", String.valueOf(pd.elo()),
                                        "rank", rankName
                                ));
                            }
                        });
                    });
                });
    }

    private CommandAPICommand buildHistory() {
        return new CommandAPICommand("history")
                .withPermission("elorating.history")
                .executesPlayer((PlayerCommandExecutor) (player, args) -> {
                    FoliaLib foliaLib = plugin.getFoliaLib();
                    foliaLib.getScheduler().runAsync(task -> {
                        var history = plugin.getMatchRepository().getHistory(player.getUniqueId(), 20);
                        MessageConfig messages = plugin.getConfigManager().getConfig(MessageConfig.class);

                        foliaLib.getScheduler().runAtEntity(player, t -> {
                            if (history.isEmpty()) {
                                MessageUtil.send(player, messages.getHistoryEmpty());
                                return;
                            }
                            MatchHistoryGui gui = new MatchHistoryGui(plugin, history);
                            player.openInventory(gui.getInventory());
                        });
                    });
                });
    }

    private CommandAPICommand buildLookup() {
        return new CommandAPICommand("lookup")
                .withPermission("elorating.lookup")
                .withArguments(new StringArgument("player")
                        .replaceSuggestions(ArgumentSuggestions.strings(info ->
                                plugin.getServer().getOnlinePlayers().stream()
                                        .map(Player::getName)
                                        .toArray(String[]::new)
                        )))
                .executes((sender, args) -> {
                    String targetName = (String) args.get("player");
                    FoliaLib foliaLib = plugin.getFoliaLib();
                    foliaLib.getScheduler().runAsync(task -> {
                        MainConfig mainConfig = plugin.getConfigManager().getConfig(MainConfig.class);
                        MessageConfig messages = plugin.getConfigManager().getConfig(MessageConfig.class);

                        @SuppressWarnings("deprecation")
                        OfflinePlayer target = plugin.getServer().getOfflinePlayer(targetName);
                        Optional<PlayerData> dataOpt = plugin.getPlayerRepository().get(target.getUniqueId());

                        foliaLib.getScheduler().runNextTick(t -> {
                            if (dataOpt.isEmpty()) {
                                MessageUtil.send(sender, messages.getPlayerNotFound(),
                                        Map.of("player", targetName));
                                return;
                            }
                            PlayerData data = dataOpt.get();
                            Rank rank = RankResolver.getRank(data.elo());
                            String rankName = RankResolver.getDisplayName(rank, mainConfig);
                            String displayName = target.getName() != null ? target.getName() : targetName;
                            MessageUtil.send(sender, messages.getEloLookup(), Map.of(
                                    "player", displayName,
                                    "elo", String.valueOf(data.elo()),
                                    "rank", rankName,
                                    "wins", String.valueOf(data.wins()),
                                    "losses", String.valueOf(data.losses())
                            ));
                        });
                    });
                });
    }
}
