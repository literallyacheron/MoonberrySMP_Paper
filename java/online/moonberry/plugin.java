package online.moonberry;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;

public final class plugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        ChatGames games = new ChatGames(this);
        getServer().getPluginManager().registerEvents(games, this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            if (!Bukkit.getOnlinePlayers().isEmpty()) games.start();
        }, 72_000L, 72_000L);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
