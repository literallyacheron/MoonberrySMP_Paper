package online.moonberry;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;

class ChatGames implements Listener {

    private final JavaPlugin plugin;

    ChatGames(JavaPlugin plugin) {
        this.plugin = plugin;
    }
    record Round(Mode mode, String answer) {}
    enum Mode { WORD, NUMBER, TRIVIA }
    private static final List<String> CODES = List.of(
            "27ZWFDQC", "37HHW3GD", "37UHQGJ6", "3A2VEE8G", "4YCW6TLD", "5EXYEWK5",
            "6FEEC4X9", "87A87RNW", "BD3HBCYD", "BF2WW62W", "DZYQ3CP9", "F6SHND5Y",
            "F99TESN6", "FWMX9JXY", "HKB7HWRV", "JBYVDG7K", "MYFDHWPU", "NN3TA3JC",
            "RJT2JT6E", "SLTT7XMQ", "T92HLGB5", "VEX7MW8L", "VS67RG5Z", "W8N495AU",
            "WM5PX8SH", "WUK5AUVA", "WV6LGAQY", "XQ7UPM7B", "XXM6AFTB", "YF23N62G"
    );

    private record Trivia(String question, String answer) {}

    private static final List<Trivia> TRIVIA = List.of(
            new Trivia("Which boss drops a Nether Star?", "wither"),
            new Trivia("What item do you use to tame a wolf?", "bone"),
            new Trivia("Which green mob explodes when it gets close?", "creeper"),
            new Trivia("In which dimension do ghasts spawn?", "nether"),
            new Trivia("How many hearts does a player have at full health?", "10"),
            new Trivia("How many slots does a double chest have?", "54"),
            new Trivia("Which mob drops Ender Pearls?", "enderman"),
            new Trivia("Which Nether mob drops Blaze Rods?", "blaze"),
            new Trivia("What tool gets wool from a sheep without killing it?", "shears"),
            new Trivia("What do you feed cows to breed them?", "wheat"),
            new Trivia("In which dimension do you fight the Ender Dragon? (one word)", "end"),
            new Trivia("What do you get when water touches a lava source block?", "obsidian"),
            new Trivia("Which block can drop flint?", "gravel"),
            new Trivia("Which item found in End Ships lets you glide?", "elytra"),
            new Trivia("Ancient Debris is turned into scrap, then into which ingot?", "netherite")
    );

    private final AtomicReference<Round> current = new AtomicReference<>();

    public boolean start() {
    if (current.get() != null) return false;

    var random = ThreadLocalRandom.current();
    Round round;
    String question;

    switch (random.nextInt(3)) {
        case 0 -> {
            String code = CODES.get(random.nextInt(CODES.size()));
            round = new Round(Mode.WORD, code);
            question = "&7Write out: &b" + code;
        }
        case 1 -> {
            round = new Round(Mode.NUMBER, String.valueOf(random.nextInt(1, 21)));
            question = "&7Guess a number between &e1 and 20";
        }
        default -> {
            Trivia t = TRIVIA.get(random.nextInt(TRIVIA.size()));
            round = new Round(Mode.TRIVIA, t.answer());
            question = "&7" + t.question();
        }
    }


    current.set(round);
    broadcast(question);

    Bukkit.getScheduler().runTaskLater(plugin, () -> {
        if (current.compareAndSet(round, null)) broadcast("&7Time's up!");
    }, 20L * 30);
    return true;
}

private void broadcast(String text) {
    Bukkit.broadcast(LegacyComponentSerializer.legacyAmpersand().deserialize(text));
}
    @EventHandler(ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Round round = current.get();
        if (round == null) return;

        String msg = PlainTextComponentSerializer.plainText().serialize(event.message());
        if (!msg.equalsIgnoreCase(round.answer())) return;
        if (!current.compareAndSet(round, null)) return;

        event.setCancelled(true);
        String name = event.getPlayer().getName();

        Bukkit.getScheduler().runTask(plugin, () -> {
            broadcast("&a" + name + " &7won!");
            var console = Bukkit.getConsoleSender();
            Bukkit.dispatchCommand(console, "money give " + name + " 1000");
            Bukkit.dispatchCommand(console, "cratekey give " + name + " archmage_key 2");
        });
    }
}