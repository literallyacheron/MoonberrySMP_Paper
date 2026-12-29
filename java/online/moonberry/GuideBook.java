package online.moonberry;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

class GuideBook implements Listener {

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.BOOK) return;

        var name = item.getItemMeta().displayName();
        if (name == null) return;

        String plain = PlainTextComponentSerializer.plainText().serialize(name);
        if (!plain.toLowerCase(Locale.ROOT).contains("moonberry guide")) return;

        event.setCancelled(true);
        event.getPlayer().performCommand("guide");
    }
}
