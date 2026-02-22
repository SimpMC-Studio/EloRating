package me.typical.elorating.commands;

import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPIPaperConfig;
import me.typical.elorating.EloPlugin;
import me.typical.elorating.util.MessageUtil;

public class CommandHandler {

    private final EloPlugin plugin;

    public CommandHandler(EloPlugin plugin) {
        this.plugin = plugin;
    }

    public void onLoad() {
        CommandAPI.onLoad(new CommandAPIPaperConfig(plugin).silentLogs(true));
    }

    public void onEnable() {
        CommandAPI.onEnable();
        new EloCommand(plugin).register();
        new EloAdminCommand(plugin).register();
        MessageUtil.info("Commands registered.");
    }

    public void onDisable() {
        CommandAPI.onDisable();
    }
}
