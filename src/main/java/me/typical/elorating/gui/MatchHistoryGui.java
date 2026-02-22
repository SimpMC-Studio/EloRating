package me.typical.elorating.gui;

import me.typical.elorating.EloPlugin;
import me.typical.elorating.config.types.MessageConfig;
import me.typical.elorating.model.MatchRecord;
import me.typical.elorating.util.MessageUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.NotNull;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class MatchHistoryGui implements InventoryHolder {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private static final int SIZE = 27;

    private final Inventory inventory;

    public MatchHistoryGui(EloPlugin plugin, List<MatchRecord> records) {
        MessageConfig messages = plugin.getConfigManager().getConfig(MessageConfig.class);
        Component title = MessageUtil.parse(messages.getHistoryTitle());
        this.inventory = Bukkit.createInventory(this, SIZE, title);
        populate(plugin, records, messages);
    }

    private void populate(EloPlugin plugin, List<MatchRecord> records, MessageConfig messages) {
        int slot = 0;
        for (MatchRecord record : records) {
            if (slot >= SIZE) break;

            @SuppressWarnings("deprecation")
            OfflinePlayer opponent = Bukkit.getOfflinePlayer(record.opponentUuid());
            String opponentName = opponent.getName() != null
                    ? opponent.getName()
                    : record.opponentUuid().toString().substring(0, 8);

            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            if (meta != null) {
                meta.setOwningPlayer(opponent);

                Component displayName = record.won()
                        ? MessageUtil.parse(messages.getHistoryWon(), Map.of("opponent", opponentName))
                        : MessageUtil.parse(messages.getHistoryLost(), Map.of("opponent", opponentName));
                meta.displayName(displayName);

                String changeStr = (record.eloChange() >= 0 ? "+" : "") + record.eloChange();
                String dateStr = DATE_FORMAT.format(new Date(record.timestamp()));

                List<Component> lore = new ArrayList<>();
                lore.add(MessageUtil.parse(messages.getHistoryEloChange(), Map.of("change", changeStr)));
                lore.add(MessageUtil.parse(messages.getHistoryDate(), Map.of("date", dateStr)));
                meta.lore(lore);

                head.setItemMeta(meta);
            }

            inventory.setItem(slot++, head);
        }
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}
