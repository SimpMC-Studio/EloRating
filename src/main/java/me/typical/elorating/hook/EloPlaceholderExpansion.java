package me.typical.elorating.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.typical.elorating.EloPlugin;
import me.typical.elorating.config.types.MainConfig;
import me.typical.elorating.elo.Rank;
import me.typical.elorating.elo.RankResolver;
import me.typical.elorating.model.PlayerData;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EloPlaceholderExpansion extends PlaceholderExpansion {

    private final EloPlugin plugin;
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();

    public EloPlaceholderExpansion(EloPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "elo";
    }

    @Override
    public @NotNull String getAuthor() {
        return "typical";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) return "";

        PlayerData data = cache.get(player.getUniqueId());
        if (data == null) {
            // Synchronously fetch and cache on first request
            data = plugin.getPlayerRepository().getOrCreate(player.getUniqueId());
            cache.put(player.getUniqueId(), data);
        }

        MainConfig mainConfig = plugin.getConfigManager().getConfig(MainConfig.class);

        return switch (params) {
            case "rating" -> String.valueOf(data.elo());
            case "rank" -> {
                Rank rank = RankResolver.getRank(data.elo());
                yield RankResolver.getDisplayName(rank, mainConfig);
            }
            case "wins" -> String.valueOf(data.wins());
            case "losses" -> String.valueOf(data.losses());
            case "streak" -> String.valueOf(data.streak());
            default -> null;
        };
    }

    public void updateCache(UUID uuid, PlayerData data) {
        cache.put(uuid, data);
    }

    public void invalidateCache(UUID uuid) {
        cache.remove(uuid);
    }
}
