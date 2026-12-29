package net.torosamy.torosamyHeads.listener;

import net.torosamy.torosamyCore.TorosamyCore;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.item.meta.SkullData;
import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyHeads.api.TorosamyHeadsAPI;
import net.torosamy.torosamyHeads.data.MobHead;
import net.torosamy.torosamyHeads.utils.ConfigUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;

public class UpdateHeadListener implements Listener {
    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        ItemStack item = event.getPlayer().getInventory().getItem(event.getNewSlot());

        if (item == null || !(item.getItemMeta() instanceof SkullMeta meta)) {
            return;
        }

        String name = TorosamyHeadsAPI.getHeadName(item);
        if (name == null) {
            update(event, item);
            return;
        }

        MobHead head = TorosamyHeadsAPI.getMobHead(name);
        if (head == null) {
            update(event, item);
            return;
        }

        int oldHashCode = NbtUtil.getInteger(item, TorosamyHeadsAPI.TOROSAMY_HEAD_HASH_CODE_KEY);
        if (oldHashCode == head.getHashCode() || oldHashCode == ConfigUtil.mainConfig.playerHeadRandomCode) {
            return;
        }

        update(event, item, head.getHead());
    }

    private void update(PlayerItemHeldEvent event, ItemStack oldItem, ItemStack newItem) {
        newItem.setAmount(Math.min(oldItem.getAmount(), newItem.getMaxStackSize()));
        event.getPlayer().getInventory().setItem(event.getNewSlot(), newItem);
    }

    private void update(PlayerItemHeldEvent event, ItemStack oldItem) {
        String texture = SkullData.getInstance().getValue(oldItem);

        if (texture == null) {
            return;
        }

        for (MobHead head : TorosamyHeadsAPI.getMobHeads(texture)) {
            update(event, oldItem, head.getHead());
        }
    }
}
