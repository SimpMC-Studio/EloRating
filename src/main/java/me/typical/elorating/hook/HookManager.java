package me.typical.elorating.hook;

import me.typical.elorating.EloPlugin;
import me.typical.elorating.model.PlayerData;
import me.typical.elorating.util.MessageUtil;

import java.util.UUID;

public class HookManager {

    private final EloPlugin plugin;
    private EloPlaceholderExpansion papiExpansion;

    public HookManager(EloPlugin plugin) {
        this.plugin = plugin;
    }

    public void setup() {
        if (plugin.getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            papiExpansion = new EloPlaceholderExpansion(plugin);
            papiExpansion.register();
            MessageUtil.info("PlaceholderAPI hooked successfully.");
        } else {
            MessageUtil.info("PlaceholderAPI not found, skipping hook.");
        }
    }

    public void shutdown() {
        if (papiExpansion != null) {
            papiExpansion.unregister();
        }
    }

    public void updateCache(UUID uuid, PlayerData data) {
        if (papiExpansion != null) {
            papiExpansion.updateCache(uuid, data);
        }
    }

    public void invalidateCache(UUID uuid) {
        if (papiExpansion != null) {
            papiExpansion.invalidateCache(uuid);
        }
    }
}
