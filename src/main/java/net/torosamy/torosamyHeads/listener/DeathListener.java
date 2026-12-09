package net.torosamy.torosamyHeads.listener;

import net.torosamy.torosamyHeads.api.TorosamyHeadsAPI;
import net.torosamy.torosamyHeads.data.MobHead;
import net.torosamy.torosamyHeads.utils.ConfigUtil;
import org.bukkit.Material;
import org.bukkit.damage.DamageSource;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;


public final class DeathListener implements Listener {
    private static final List<Material> VANILLA_HEADS = List.of(
            Material.ZOMBIE_HEAD,
            Material.SKELETON_SKULL,
            Material.WITHER_SKELETON_SKULL,
            Material.CREEPER_HEAD,
            Material.DRAGON_HEAD,
            Material.PIGLIN_HEAD
    );

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (ConfigUtil.mainConfig.dropRate < 0.0D) {
            return;
        }

        for (String blackWorldName : ConfigUtil.mainConfig.blackWorlds) {
            if (event.getEntity().getWorld().getName().equalsIgnoreCase(blackWorldName)) {
                return;
            }
        }

        Player victim = event.getEntity();

        if (ConfigUtil.mainConfig.ignorePlayerHead.contains(victim.getName())) {
            return;
        }

        ItemStack head = TorosamyHeadsAPI.generatePlayerHead(victim);

        if (head == null) {
            return;
        }

        Player killer = victim.getKiller();

        if (ConfigUtil.mainConfig.chargedCreeperHeads && isChargedCreeperKill(event)) {
            event.getDrops().add(head);
            return;
        }


        if (!ConfigUtil.mainConfig.pkOnly && killer == null) {
            if (ThreadLocalRandom.current().nextDouble() < ConfigUtil.mainConfig.dropRate) {
                event.getDrops().add(head);
            }
            return;
        }

        if (killer == null) {
            return;
        }

        if (killer.hasPermission(ConfigUtil.mainConfig.permissionAlwaysBehead)) {
            event.getDrops().add(head);
            return;
        }

        if (!killer.hasPermission(ConfigUtil.mainConfig.permissionCanBehead)) {
            return;
        }


        if (ThreadLocalRandom.current().nextDouble() > ConfigUtil.mainConfig.dropRate) {
            return;
        }

        event.getDrops().add(head);
    }


    @EventHandler(priority = EventPriority.HIGHEST)
    public void onMobDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Player) {
            return;
        }

        for (String blackWorldName : ConfigUtil.mainConfig.blackWorlds) {
            if (event.getEntity().getWorld().getName().equalsIgnoreCase(blackWorldName)) {
                return;
            }
        }



        MobHead head = TorosamyHeadsAPI.getMobHead(event.getEntity().getType());

        if (head == null) {
            return;
        }

        ItemStack headItem = head.generateHead();

        if (headItem == null) {
            return;
        }

        if (ConfigUtil.mainConfig.chargedCreeperHeadsMob && isChargedCreeperKill(event)) {
            if (ConfigUtil.mainConfig.dropVanillaHeads && head.isVanillaEntity()) {
                return;
            }
            event.getDrops().add(headItem);
            return;
        }

        Player killer = event.getEntity().getKiller();

        if (killer == null && !ConfigUtil.mainConfig.mobPkOnly && head.rollDrop()) {
            event.getDrops().add(headItem);
            return;
        }

        if (killer == null || !killer.isOnline()) {
            return;
        }

        if (killer.hasPermission(ConfigUtil.mainConfig.permissionAlwaysBeheadMob)) {
            event.getDrops().add(headItem);
            return;
        }

        if (!killer.hasPermission(ConfigUtil.mainConfig.permissionCanBeheadMob)) {
            return;
        }


        int level = killer.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.LOOTING);

        if (!head.rollDrop(level * ConfigUtil.mainConfig.lootingRate)) {
            return;
        }

        event.getDrops().add(headItem);
    }


    private static boolean isChargedCreeperKill(EntityDeathEvent event) {
        DamageSource source = event.getDamageSource();

        Entity causing = source.getCausingEntity() != null ? source.getCausingEntity() : source.getDirectEntity();

        return causing instanceof Creeper creeper && creeper.isPowered();
    }


    // 材质属于原版自带头颅材质并且没有自定义名字
    private static boolean isVanillaMobHead(ItemStack stack) {
        if (stack == null) {
            return false;
        }

        Material type = stack.getType();

        if (type == Material.PLAYER_HEAD || VANILLA_HEADS.contains(type)) {
            return false;
        }

        ItemMeta meta = stack.getItemMeta();

        return meta == null || !meta.hasDisplayName();
    }

}
