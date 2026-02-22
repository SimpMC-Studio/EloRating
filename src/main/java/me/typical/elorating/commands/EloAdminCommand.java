package me.typical.elorating.commands;

import com.tcoded.folialib.FoliaLib;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.IntegerArgument;
import dev.jorel.commandapi.arguments.LongArgument;
import dev.jorel.commandapi.arguments.StringArgument;
import dev.jorel.commandapi.executors.CommandExecutor;
import me.typical.elorating.EloPlugin;
import me.typical.elorating.config.types.EloLockConfig;
import me.typical.elorating.config.types.MainConfig;
import me.typical.elorating.config.types.MessageConfig;
import me.typical.elorating.database.PlayerRepository;
import me.typical.elorating.model.PlayerData;
import me.typical.elorating.util.MessageUtil;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;

public class EloAdminCommand {

    private final EloPlugin plugin;

    public EloAdminCommand(EloPlugin plugin) {
        this.plugin = plugin;
    }

    public void register() {
        new CommandAPICommand("eloadmin")
                .withPermission("elorating.admin")
                .withSubcommands(
                        buildSet(),
                        buildAdd(),
                        buildRemove(),
                        buildReset(),
                        buildLock(),
                        buildUnlock(),
                        buildReload()
                )
                .executes((CommandExecutor) (sender, args) ->
                        MessageUtil.send(sender, "&eUsage: /eloadmin <set|add|remove|reset|lock|unlock|reload>"))
                .register();
    }

    private CommandAPICommand buildSet() {
        return new CommandAPICommand("set")
                .withArguments(
                        new StringArgument("player"),
                        new IntegerArgument("elo", 0)
                )
                .executes((sender, args) -> {
                    String playerName = (String) args.get("player");
                    int newElo = (int) args.get("elo");
                    modifyElo(sender, playerName, data -> data.withElo(newElo));
                });
    }

    private CommandAPICommand buildAdd() {
        return new CommandAPICommand("add")
                .withArguments(
                        new StringArgument("player"),
                        new IntegerArgument("amount", 1)
                )
                .executes((sender, args) -> {
                    String playerName = (String) args.get("player");
                    int amount = (int) args.get("amount");
                    modifyElo(sender, playerName, data -> data.withElo(Math.max(0, data.elo() + amount)));
                });
    }

    private CommandAPICommand buildRemove() {
        return new CommandAPICommand("remove")
                .withArguments(
                        new StringArgument("player"),
                        new IntegerArgument("amount", 1)
                )
                .executes((sender, args) -> {
                    String playerName = (String) args.get("player");
                    int amount = (int) args.get("amount");
                    modifyElo(sender, playerName, data -> data.withElo(Math.max(0, data.elo() - amount)));
                });
    }

    private CommandAPICommand buildReset() {
        return new CommandAPICommand("reset")
                .withArguments(new StringArgument("player"))
                .executes((sender, args) -> {
                    String playerName = (String) args.get("player");
                    FoliaLib foliaLib = plugin.getFoliaLib();
                    foliaLib.getScheduler().runAsync(task -> {
                        MainConfig mainConfig = plugin.getConfigManager().getConfig(MainConfig.class);
                        MessageConfig messages = plugin.getConfigManager().getConfig(MessageConfig.class);
                        @SuppressWarnings("deprecation")
                        OfflinePlayer target = plugin.getServer().getOfflinePlayer(playerName);
                        int defaultElo = mainConfig.getDefaultElo();
                        plugin.getPlayerRepository().resetElo(target.getUniqueId(), defaultElo);
                        plugin.getHookManager().invalidateCache(target.getUniqueId());
                        foliaLib.getScheduler().runNextTick(t ->
                                MessageUtil.send(sender, messages.getAdminEloUpdated(), Map.of(
                                        "player", playerName,
                                        "elo", String.valueOf(defaultElo)
                                ))
                        );
                    });
                });
    }

    private CommandAPICommand buildLock() {
        return new CommandAPICommand("lock")
                .withArguments(
                        new StringArgument("player"),
                        new LongArgument("hours", 1)
                )
                .executes((sender, args) -> {
                    String playerName = (String) args.get("player");
                    long hours = (long) args.get("hours");
                    long lockUntil = System.currentTimeMillis() + hours * 3_600_000L;

                    FoliaLib foliaLib = plugin.getFoliaLib();
                    foliaLib.getScheduler().runAsync(task -> {
                        MessageConfig messages = plugin.getConfigManager().getConfig(MessageConfig.class);
                        @SuppressWarnings("deprecation")
                        OfflinePlayer target = plugin.getServer().getOfflinePlayer(playerName);
                        PlayerRepository repo = plugin.getPlayerRepository();
                        PlayerData data = repo.getOrCreate(target.getUniqueId());
                        PlayerData updated = data.withLock(lockUntil);
                        repo.save(updated);
                        plugin.getHookManager().updateCache(target.getUniqueId(), updated);
                        foliaLib.getScheduler().runNextTick(t ->
                                MessageUtil.send(sender, messages.getAdminLocked(), Map.of(
                                        "player", playerName,
                                        "duration", hours + "h"
                                ))
                        );
                    });
                });
    }

    private CommandAPICommand buildUnlock() {
        return new CommandAPICommand("unlock")
                .withArguments(new StringArgument("player"))
                .executes((sender, args) -> {
                    String playerName = (String) args.get("player");
                    FoliaLib foliaLib = plugin.getFoliaLib();
                    foliaLib.getScheduler().runAsync(task -> {
                        MessageConfig messages = plugin.getConfigManager().getConfig(MessageConfig.class);
                        @SuppressWarnings("deprecation")
                        OfflinePlayer target = plugin.getServer().getOfflinePlayer(playerName);
                        PlayerRepository repo = plugin.getPlayerRepository();
                        PlayerData data = repo.getOrCreate(target.getUniqueId());
                        PlayerData updated = data.withLock(0L);
                        repo.save(updated);
                        plugin.getHookManager().updateCache(target.getUniqueId(), updated);
                        foliaLib.getScheduler().runNextTick(t ->
                                MessageUtil.send(sender, messages.getAdminUnlocked(),
                                        Map.of("player", playerName))
                        );
                    });
                });
    }

    private CommandAPICommand buildReload() {
        return new CommandAPICommand("reload")
                .executes((sender, args) -> {
                    plugin.getConfigManager().reloadAll();
                    MessageConfig messages = plugin.getConfigManager().getConfig(MessageConfig.class);
                    MessageUtil.send(sender, messages.getReloadSuccess());
                });
    }

    /**
     * Helper: fetch player data, apply transform, save, and notify sender.
     */
    private void modifyElo(CommandSender sender, String playerName, UnaryOperator<PlayerData> transform) {
        FoliaLib foliaLib = plugin.getFoliaLib();
        foliaLib.getScheduler().runAsync(task -> {
            MessageConfig messages = plugin.getConfigManager().getConfig(MessageConfig.class);
            @SuppressWarnings("deprecation")
            OfflinePlayer target = plugin.getServer().getOfflinePlayer(playerName);
            PlayerRepository repo = plugin.getPlayerRepository();
            Optional<PlayerData> opt = repo.get(target.getUniqueId());
            if (opt.isEmpty()) {
                foliaLib.getScheduler().runNextTick(t ->
                        MessageUtil.send(sender, messages.getPlayerNotFound(),
                                Map.of("player", playerName))
                );
                return;
            }
            PlayerData updated = transform.apply(opt.get());
            repo.save(updated);
            plugin.getHookManager().updateCache(target.getUniqueId(), updated);
            foliaLib.getScheduler().runNextTick(t ->
                    MessageUtil.send(sender, messages.getAdminEloUpdated(), Map.of(
                            "player", playerName,
                            "elo", String.valueOf(updated.elo())
                    ))
            );
        });
    }
}
