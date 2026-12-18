package net.torosamy.torosamyHeads.api;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.item.meta.DisplayName;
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
    private static final Map<EntityType, MobHead> HEAD_CONFIG = new HashMap<>();
    private static final Map<String, MobHead> HEAD_CONFIG_BY_NAME = new HashMap<>();

    public static final String TEXTURE_URL = "https://textures.minecraft.net/texture/";

    public static final String TEXTURE_OWNER_NAME = "TorosamyHead";

    public static final String TOROSAMY_HEAD_KEY = "TorosamyHead";

    public static final String TOROSAMY_HEAD_HASH_CODE_KEY = "TorosamyHeadHashCode";

    public static void load() {
        HEAD_CONFIG.clear();
        HEAD_CONFIG_BY_NAME.clear();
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

            String texture = section.getString("texture", null);

            if (texture == null) {
                continue;
            }

            double dropRate = section.getDouble("drop-rate", ConfigUtil.mainConfig.defaultDropRate);
            String dropFormula = section.getString("drop-formula", null);
            int hashCode = TorosamyCoreAPI.saveString(section).hashCode();

            MobHead head = new MobHead(name, dropRate, entityType, texture, dropFormula, hashCode);

            Catalog catalog = Catalog.get(HEAD_CONFIG.size());
            catalog.getInventory().addItem(head.getHead());

            HEAD_CONFIG.put(entityType, head);
            HEAD_CONFIG_BY_NAME.put(name, head);
        }

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(ConfigUtil.langConfig.loadMobMessage.replace("%amount%", String.valueOf(HEAD_CONFIG.size()))));
    }

    public static MobHead getMobHead(EntityType type) {
        return HEAD_CONFIG.get(type);
    }

    public static MobHead getMobHead(String name) {
        return HEAD_CONFIG_BY_NAME.get(name);
    }

    public static String getHeadName(ItemStack itemStack) {
        if (itemStack == null) {
            return null;
        }
        return NbtUtil.getString(itemStack, TOROSAMY_HEAD_KEY);
    }

    public static boolean isTorosamyHead(ItemStack itemStack) {
        return getHeadName(itemStack) != null;
    }

    public static ItemStack generatePlayerHead(Player player) {
        ItemStack itemStack = new ItemStack(Material.PLAYER_HEAD);

        if (!(itemStack.getItemMeta() instanceof SkullMeta meta)) {
            return null;
        }

        meta.setOwningPlayer(player);

        itemStack.setItemMeta(meta);

        DisplayName.getInstance().setValue(null, itemStack, ConfigUtil.langConfig.playerHeadName.replace("%entity%", player.getName()));

        return itemStack;
    }

    public static List<String> getEntityNames() {
        return HEAD_CONFIG.keySet()
                .stream()
                .map(Enum::name)
                .toList();
    }
}
