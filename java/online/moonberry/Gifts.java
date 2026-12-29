package online.moonberry;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

class HourlyGift implements CommandExecutor {
    private static final long HOUR = 3_600_000L, EXPIRY = 300_000L;

    private enum Reward {
        MONEY_1000(45, false, "money give %s 1000", "<yellow>You received $1,000!"),
        MANA_15(45, false, "mana give %s 15", "<aqua>You received 15 Mana!"),
        MANA_25(25, true, "mana give %s 25", "<light_purple>You received 25 Mana! (Rare Find!)"),
        MONEY_1500(25, false, "money give %s 1500", "<yellow>You received $1,500!"),
        CLAIMS(30, false, "acb %s 2000", "<green>You received 2,000 Claimblocks!"),
        ARCHMAGE(40, true, "ckey give %s archmage_key", "<dark_purple>Archmage Key"),
        BEWITCHED(30, true, "ckey give %s bewitched_key", "<dark_purple>Bewitched Key"),
        TIDE(15, true, "ckey give %s tide_key", "<blue>Tidal Key"),
        LUNAR(20, true, "ckey give %s lunar_key", "<white>Lunar Key");

        final int weight;
        final boolean rare; // resets pity, gets +100 weight at pity 4
        final String command, text;

        Reward(int weight, boolean rare, String command, String text) {
            this.weight = weight;
            this.rare = rare;
            this.command = command;
            this.text = text;
        }

        boolean isKey() { return command.startsWith("ckey"); }
    }

    private final JavaPlugin plugin;
    private final NamespacedKey timer, pity, pending, expires;

    HourlyGift(JavaPlugin plugin) {
        this.plugin = plugin;
        timer = new NamespacedKey(plugin, "gift_timer");
        pity = new NamespacedKey(plugin, "gift_pity");
        pending = new NamespacedKey(plugin, "gift_pending");
        expires = new NamespacedKey(plugin, "gift_expires");

        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
        new Placeholders().register();
    }

    private void tick() {
        long now = System.currentTimeMillis();
        for (Player p : Bukkit.getOnlinePlayers()) {
            var data = p.getPersistentDataContainer();
            Long last = data.get(timer, PersistentDataType.LONG);
            if (last != null && now - last < HOUR) continue;
            data.set(timer, PersistentDataType.LONG, now);
            if (last != null) give(p);
        }
    }

    private void give(Player p) {
        PersistentDataContainer data = p.getPersistentDataContainer();
        int streak = data.getOrDefault(pity, PersistentDataType.INTEGER, 0);
        Reward won = roll(streak >= 4);
        data.set(pity, PersistentDataType.INTEGER, won.rare ? 0 : streak + 1);

        String prefix = "<gold><bold>HOURLY REWARD:</bold> ";
        if (!won.isKey()) {
            run(won, p);
            p.sendRichMessage(prefix + won.text);
        } else if (p.getInventory().firstEmpty() != -1) {
            run(won, p);
            p.sendRichMessage(prefix + "You received 1 " + won.text + "!");
        } else {
            long until = System.currentTimeMillis() + EXPIRY;
            data.set(pending, PersistentDataType.STRING, won.name());
            data.set(expires, PersistentDataType.LONG, until);
            p.sendRichMessage(prefix + "<red>Inventory full! Use <yellow>/claimgift <red>within 5 minutes.");

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                Long current = data.get(expires, PersistentDataType.LONG);
                if (p.isOnline() && current != null && current == until) {
                    data.remove(pending);
                    data.remove(expires);
                    p.sendRichMessage("<red>Your pending key reward has expired!");
                }
            }, 20L * 300);
        }
    }

    private Reward roll(boolean boosted) {
        int total = 0;
        for (Reward r : Reward.values()) total += r.weight + (boosted && r.rare ? 100 : 0);

        int pick = ThreadLocalRandom.current().nextInt(total);
        for (Reward r : Reward.values()) {
            pick -= r.weight + (boosted && r.rare ? 100 : 0);
            if (pick < 0) return r;
        }
        throw new IllegalStateException();
    }

    private void run(Reward r, Player p) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), r.command.formatted(p.getName()));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) return true;
        if (cmd.getName().equalsIgnoreCase("testgift")) {
            give(p);
            return true;
        }

        var data = p.getPersistentDataContainer();
        String key = data.get(pending, PersistentDataType.STRING);
        Long until = data.get(expires, PersistentDataType.LONG);

        if (key == null || until == null || System.currentTimeMillis() > until) {
            p.sendRichMessage("<red>You do not have any pending rewards to claim!");
        } else if (p.getInventory().firstEmpty() == -1) {
            p.sendRichMessage("<red>Your inventory is still full!");
        } else {
            data.remove(pending);
            data.remove(expires);
            Reward r = Reward.valueOf(key);
            run(r, p);
            p.sendRichMessage("<gold><bold>CLAIMED:</bold> 1 " + r.text);
        }
        return true;
    }

    private class Placeholders extends PlaceholderExpansion {
        @Override public String getIdentifier() { return "skriptplaceholders"; }
        @Override public String getAuthor() { return "Moonberry"; }
        @Override public String getVersion() { return "1.0"; }
        @Override public boolean persist() { return true; }

        @Override
        public String onRequest(OfflinePlayer offline, String params) {
            if (!params.equals("nextgift_minutes")) return null;
            Player p = offline == null ? null : offline.getPlayer();
            if (p == null) return "0";
            Long last = p.getPersistentDataContainer().get(timer, PersistentDataType.LONG);
            if (last == null) return "0";
            return String.valueOf(Math.max(0, HOUR - (System.currentTimeMillis() - last)) / 60_000);
        }
    }
}