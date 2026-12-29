package online.moonberry;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

class ClaimVoucher implements Listener, CommandExecutor {
    private final NamespacedKey key;

    ClaimVoucher(JavaPlugin plugin) {
        key = new NamespacedKey(plugin, "claim_blocks");
    }

    private static Component color(String s) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(s);
    }

    private static String plain(Component c) {
        return PlainTextComponentSerializer.plainText().serialize(c);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length < 1) return false;

        int amount;
        try {
            amount = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            return false;
        }

        Player target = args.length > 1 ? Bukkit.getPlayerExact(args[1])
                : sender instanceof Player p ? p : null;
        if (amount <= 0 || target == null) {
            sender.sendMessage(color("&cUse a positive amount and an online player."));
            return true;
        }

        ItemStack item = new ItemStack(Material.EMERALD);
        item.editMeta(meta -> {
            meta.displayName(color("&2&lClaim Block Voucher"));
            meta.lore(List.of(
                    color("&7Right-click to redeem"),
                    color("&aValue: &f" + amount + " Claim Blocks"),
                    Component.empty(),
                    color("&8Claim Block Voucher")));
            meta.setEnchantmentGlintOverride(true);
            meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, amount);
        });

        target.getInventory().addItem(item).values()
                .forEach(left -> target.getWorld().dropItem(target.getLocation(), left));
        sender.sendMessage(color("&aGave a &f" + amount + " &avoucher to &f" + target.getName()));
        return true;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.EMERALD) return;

        var meta = item.getItemMeta();
        Component name = meta.displayName();
        if (name == null || !plain(name).equals("Claim Block Voucher")) return;
        event.setCancelled(true);

        Integer amount = meta.getPersistentDataContainer().get(key, PersistentDataType.INTEGER);
        List<Component> lore = meta.lore();
        if (amount == null && lore != null && lore.size() > 1) { // old Skript vouchers
            try {
                amount = Integer.parseInt(plain(lore.get(1))
                        .replace("Value: ", "").replace(" Claim Blocks", "").trim());
            } catch (NumberFormatException ignored) {}
        }

        Player player = event.getPlayer();
        if (amount == null || amount <= 0) {
            player.sendMessage(color("&cThis voucher is broken. Ask a staff member for help."));
            return;
        }

        item.subtract(1);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                "adjustbonusclaimblocks " + player.getName() + " " + amount);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
        player.sendMessage(color("&aYou redeemed &f" + amount + " Claim Blocks&a!"));
    }
}