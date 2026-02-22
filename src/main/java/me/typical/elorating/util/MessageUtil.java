package me.typical.elorating.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

import java.util.Map;
import java.util.logging.Logger;

public final class MessageUtil {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private static Logger logger;

    private MessageUtil() {}

    public static void init(Plugin plugin) {
        logger = plugin.getLogger();
    }

    public static void info(String message) {
        if (logger != null) logger.info(message);
    }

    public static void warning(String message) {
        if (logger != null) logger.warning(message);
    }

    public static void severe(String message) {
        if (logger != null) logger.severe(message);
    }

    /**
     * Parses a message string. Supports both MiniMessage and legacy & color codes.
     * Replaces {key} placeholders with provided map values.
     */
    public static Component parse(String message, Map<String, String> placeholders) {
        String processed = message;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            processed = processed.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return parse(processed);
    }

    public static Component parse(String message) {
        if (message.contains("<") && message.contains(">")) {
            return MINI_MESSAGE.deserialize(message);
        }
        return LEGACY.deserialize(message);
    }

    public static void send(CommandSender sender, String message, Map<String, String> placeholders) {
        sender.sendMessage(parse(message, placeholders));
    }

    public static void send(CommandSender sender, String message) {
        sender.sendMessage(parse(message));
    }
}
