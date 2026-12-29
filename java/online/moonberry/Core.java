package online.moonberry;

import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.event.*;
import org.bukkit.plugin.java.JavaPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import java.util.function.BiConsumer;

public class Core extends JavaPlugin {
    Storage store;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        store = new Storage(this);

        ChatGames games = new ChatGames(this);
        listen(games);
        cmd("chatgame", (s, a) -> { if (!games.start()) s.sendMessage(color("&cA chat game is already running!")); });
        timer(72_000, () -> { if (!Bukkit.getOnlinePlayers().isEmpty()) games.start(); });

        Gifts gift = new Gifts(this);
        getCommand("claimgift").setExecutor(gift);
        getCommand("testgift").setExecutor(gift);

        listen(new GuideBook());
        new Vouchers(this);
        new RanksF(this);
        new Levels(this);
        new ModStaff(this);
        new MiscStuff(this);
        new Exports(this);
    }

    @Override
    public void onDisable() {
        if (store != null) store.save();
    }

    void listen(Listener l) { getServer().getPluginManager().registerEvents(l, this); }

    void cmd(String name, BiConsumer<CommandSender, String[]> run) {
        getCommand(name).setExecutor((s, c, label, args) -> {
            try {
                run.accept(s, args);
            } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
                return false;
            }
            return true;
        });
    }

    void timer(long ticks, Runnable r) { Bukkit.getScheduler().runTaskTimer(this, r, ticks, ticks); }

    void later(long ticks, Runnable r) { Bukkit.getScheduler().runTaskLater(this, r, ticks); }

    static void console(String command) { Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command); }

    static Component color(String s) { return LegacyComponentSerializer.legacyAmpersand().deserialize(s); }

    static Component mm(String s) { return MiniMessage.miniMessage().deserialize(s); }

    static String plain(Component c) { return PlainTextComponentSerializer.plainText().serialize(c); }
}
