package online.moonberry;

import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class plugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        ChatGames games = new ChatGames(this);
        getServer().getPluginManager().registerEvents(games, this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            if (!Bukkit.getOnlinePlayers().isEmpty()) games.start();
        }, 72_000L, 72_000L);
        ClaimVoucher voucher = new ClaimVoucher(this);
        getServer().getPluginManager().registerEvents(voucher, this);
        getCommand("claimvoucher").setExecutor(voucher);
        getServer().getPluginManager().registerEvents(new GuideBook(), this);
        HourlyGift gift = new HourlyGift(this);
        getCommand("claimgift").setExecutor(gift);
        getCommand("testgift").setExecutor(gift);
    }

    @Override
    public void onDisable() {

    }
}
