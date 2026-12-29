package net.torosamy.torosamyHeads.api;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.item.meta.DisplayName;
import net.torosamy.torosamyCore.item.meta.SkullData;
import net.torosamy.torosamyCore.menu.MenuHolder;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyHeads.TorosamyHeads;
import net.torosamy.torosamyHeads.data.Catalog;
import net.torosamy.torosamyHeads.data.MobHead;
import net.torosamy.torosamyHeads.utils.ConfigUtil;
import net.torosamy.torosamyHeads.utils.DropFormula;
import net.torosamy.torosamyCore.utils.NbtUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;

public class TorosamyHeadsAPI {
    private static final Map<String, MobHead> HEAD_CONFIG = new HashMap<>();

    public static final String TOROSAMY_HEAD_KEY = "TorosamyHead";

    public static final String TOROSAMY_HEAD_HASH_CODE_KEY = "TorosamyHeadHashCode";

    public static void load() {
        HEAD_CONFIG.clear();
        DropFormula.clearWarnings();
        MenuHolder.clearMenus(Catalog.class);

        YamlConfiguration dataFile = new ConfigFile(TorosamyHeads.getInstance(), "mobs.yml").getConfig(true);

        for (String name : dataFile.getKeys(false)) {
            ConfigurationSection section = dataFile.getConfigurationSection(name);

            if (section == null) {
                continue;
            }

            String entityTypeName = section.getString("entity-type", null);

            if (entityTypeName == null) {
                continue;
            }

            EntityType entityType = Registry.ENTITY_TYPE.get(NamespacedKey.minecraft(entityTypeName.toLowerCase(Locale.ROOT)));

            if (entityType == null) {
                continue;
            }

            ItemStack item = TorosamyCoreAPI.generateItem(section);

            if (!(item.getItemMeta() instanceof SkullMeta)) {
                continue;
            }

            MobHead head = new MobHead(section, item, name, entityType);

            Catalog catalog = Catalog.get(HEAD_CONFIG.size());
            catalog.getInventory().addItem(head.getHead());

            HEAD_CONFIG.put(name, head);
        }

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(ConfigUtil.langConfig.loadMobMessage.replace("%amount%", String.valueOf(HEAD_CONFIG.size()))));
    }

    public static List<MobHead> getMobHeads(String texture) {
        return HEAD_CONFIG.values()
                .stream()
                .filter(it->it.getTexture().equals(texture))
                .toList();
    }

    public static List<MobHead> getMobHeads(EntityType type) {
        return HEAD_CONFIG.values()
                .stream()
                .filter(it->it.getEntityType() == type)
                .toList();
    }

    public static MobHead getMobHead(String name) {
        return HEAD_CONFIG.get(name);
    }

    public static String getHeadName(ItemStack itemStack) {
        if (itemStack == null) {
            return null;
        }
        return NbtUtil.getString(itemStack, TOROSAMY_HEAD_KEY);
    }

    public static ItemStack generatePlayerHead(Player player) {
        ItemStack itemStack = new ItemStack(Material.PLAYER_HEAD);

        SkullData.getInstance().setValue(itemStack, player);

        DisplayName.getInstance().setValue(null, itemStack, ConfigUtil.mainConfig.playerHeadName.replace("%entity%", player.getName()));

        NbtUtil.setInteger(itemStack, TorosamyHeadsAPI.TOROSAMY_HEAD_HASH_CODE_KEY, ConfigUtil.mainConfig.playerHeadRandomCode);

        return itemStack;
    }

    public static List<String> getMobNames() {
        return HEAD_CONFIG.keySet().stream().toList();
    }
}
