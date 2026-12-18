package net.torosamy.torosamyHeads.listener;

import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyHeads.api.TorosamyHeadsAPI;
import net.torosamy.torosamyHeads.data.MobHead;
import net.torosamy.torosamyHeads.utils.ConfigUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;

public class UpdateHeadListener implements Listener {
    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        ItemStack item = event.getPlayer().getInventory().getItem(event.getNewSlot());

        if (item == null || !TorosamyHeadsAPI.isTorosamyHead(item)) {
            return;
        }

        String name = TorosamyHeadsAPI.getHeadName(item);
        if (name == null) {
            return;
        }

        MobHead head = TorosamyHeadsAPI.getMobHead(name);
        if (head == null) {
            return;
        }

        int oldHashCode = NbtUtil.getInteger(item, TorosamyHeadsAPI.TOROSAMY_HEAD_HASH_CODE_KEY);
        if (oldHashCode == head.getHashCode() || oldHashCode == ConfigUtil.mainConfig.playerHeadRandomCode) {
            return;
        }

        ItemStack newItem = head.getHead();
        newItem.setAmount(Math.min(item.getAmount(), newItem.getMaxStackSize()));
        event.getPlayer().getInventory().setItem(event.getNewSlot(), newItem);
    }
}
