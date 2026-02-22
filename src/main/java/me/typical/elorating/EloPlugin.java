package me.typical.elorating;

import com.tcoded.folialib.FoliaLib;
import lombok.Getter;
import me.typical.elorating.commands.CommandHandler;
import me.typical.elorating.config.ConfigManager;
import me.typical.elorating.config.types.MainConfig;
import me.typical.elorating.database.DatabaseManager;
import me.typical.elorating.database.MatchRepository;
import me.typical.elorating.database.PlayerRepository;
import me.typical.elorating.hook.HookManager;
import me.typical.elorating.listener.PvPDeathListener;
import me.typical.elorating.service.IService;
import me.typical.elorating.util.MessageUtil;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
public class EloPlugin extends JavaPlugin {

    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private PlayerRepository playerRepository;
    private MatchRepository matchRepository;
    private FoliaLib foliaLib;
    private HookManager hookManager;
    private CommandHandler commandHandler;

    private final Map<Class<? extends IService>, IService> services = new LinkedHashMap<>();

    @Override
    public void onLoad() {
        MessageUtil.init(this);
        commandHandler = new CommandHandler(this);
        commandHandler.onLoad();
    }

    @Override
    public void onEnable() {
        // Config
        configManager = new ConfigManager(this);

        // Database
        databaseManager = new DatabaseManager(this);
        MainConfig mainConfig = configManager.getConfig(MainConfig.class);
        playerRepository = new PlayerRepository(databaseManager, mainConfig.getDefaultElo());
        matchRepository = new MatchRepository(databaseManager);

        // FoliaLib
        foliaLib = new FoliaLib(this);

        // Hooks (before commands so PAPI is ready)
        hookManager = new HookManager(this);
        hookManager.setup();

        // Services
        registerServices();

        // Commands
        commandHandler.onEnable();

        MessageUtil.info("EloRating enabled successfully.");
    }

    @Override
    public void onDisable() {
        // Shutdown services in reverse order
        var serviceList = services.values().stream().toList();
        for (int i = serviceList.size() - 1; i >= 0; i--) {
            try {
                serviceList.get(i).shutdown();
            } catch (Exception e) {
                MessageUtil.severe("Error shutting down service: " + e.getMessage());
            }
        }

        if (hookManager != null) hookManager.shutdown();
        if (commandHandler != null) commandHandler.onDisable();
        if (databaseManager != null) databaseManager.close();

        MessageUtil.info("EloRating disabled.");
    }

    private void registerServices() {
        registerService(new PvPDeathListener(this));
    }

    private void registerService(IService service) {
        service.setup();
        if (service instanceof Listener listener) {
            getServer().getPluginManager().registerEvents(listener, this);
        }
        services.put(service.getClass(), service);
    }

    @SuppressWarnings("unchecked")
    public <T extends IService> T getService(Class<T> cls) {
        return (T) services.get(cls);
    }
}
