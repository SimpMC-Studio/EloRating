package me.typical.elorating.config;

import de.exlll.configlib.ConfigLib;
import de.exlll.configlib.NameFormatters;
import de.exlll.configlib.YamlConfigurationProperties;
import de.exlll.configlib.YamlConfigurationStore;
import me.typical.elorating.EloPlugin;
import me.typical.elorating.config.annotations.Folder;
import me.typical.elorating.config.types.EloLockConfig;
import me.typical.elorating.config.types.MainConfig;
import me.typical.elorating.config.types.MessageConfig;
import me.typical.elorating.util.MessageUtil;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {

    private static final Map<Class<?>, Object> configs = new HashMap<>();
    private static ConfigManager instance;

    private final EloPlugin plugin;
    private final List<Class<?>> configClasses = List.of(
            MainConfig.class,
            MessageConfig.class,
            EloLockConfig.class
    );
    private final Map<Class<?>, Path> configPaths = new HashMap<>();
    private final YamlConfigurationProperties properties = ConfigLib.BUKKIT_DEFAULT_PROPERTIES.toBuilder()
            .setNameFormatter(NameFormatters.LOWER_KEBAB_CASE)
            .header("""
                    EloRating @ 2026
                    Made by typical
                    """)
            .build();

    public ConfigManager(EloPlugin plugin) {
        this.plugin = plugin;
        instance = this;
        initPaths();
        registerAll();
    }

    public static ConfigManager getInstance() {
        return instance;
    }

    private void initPaths() {
        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
        for (Class<?> clazz : configClasses) {
            configPaths.put(clazz, getConfigPath(clazz));
        }
    }

    private Path getConfigPath(Class<?> clazz) {
        String fileName = toKebabCase(clazz.getSimpleName()) + ".yml";
        if (clazz.isAnnotationPresent(Folder.class)) {
            String folderName = clazz.getAnnotation(Folder.class).value();
            File folder = new File(plugin.getDataFolder(), folderName);
            if (!folder.exists()) folder.mkdirs();
            return Paths.get(folder.getPath(), fileName);
        }
        return Paths.get(plugin.getDataFolder().getPath(), fileName);
    }

    @SuppressWarnings("unchecked")
    private void registerAll() {
        MessageUtil.info("Loading all configurations");
        for (Class<?> rawClass : configClasses) {
            registerConfig((Class<Object>) rawClass);
        }
        MessageUtil.info("All configurations loaded successfully");
    }

    private <T> void registerConfig(Class<T> cfgClass) {
        Path path = configPaths.get(cfgClass);
        YamlConfigurationStore<T> store = new YamlConfigurationStore<>(cfgClass, properties);
        store.update(path);
        T loaded = store.load(path);
        configs.put(cfgClass, loaded);
    }

    public void reloadAll() {
        configs.clear();
        MessageUtil.info("Reloading all configurations");
        for (Class<?> rawClass : configClasses) {
            //noinspection unchecked
            registerConfig((Class<Object>) rawClass);
        }
        MessageUtil.info("All configurations reloaded successfully");
    }

    @SuppressWarnings("unchecked")
    public <T> T getConfig(Class<T> cls) {
        return (T) configs.get(cls);
    }

    private String toKebabCase(String name) {
        var builder = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (Character.isUpperCase(c)) {
                if (i != 0) builder.append('-');
                builder.append(Character.toLowerCase(c));
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }
}
