package net.torosamy.torosamyHeads.api;

import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyHeads.TorosamyHeads;
import net.torosamy.torosamyHeads.data.MobHead;
import net.torosamy.torosamyHeads.utils.ConfigUtil;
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

    public static final String TEXTURE_URL = "https://textures.minecraft.net/texture/";

    public static final String TEXTURE_OWNER_NAME = "TorosamyHead";

    public static void load() {
        HEAD_CONFIG.clear();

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


            HEAD_CONFIG.put(entityType, new MobHead(dropRate, entityType, texture));

        }

        Bukkit.getConsoleSender().sendMessage(MessageUtil.format(ConfigUtil.langConfig.loadMobMessage.replace("%amount%", String.valueOf(HEAD_CONFIG.size()))));
    }

    public static MobHead getMobHead(EntityType type) {
        return HEAD_CONFIG.get(type);
    }

    public static ItemStack generatePlayerHead(Player player) {
        ItemStack itemStack = new ItemStack(Material.PLAYER_HEAD);

        if (!(itemStack.getItemMeta() instanceof SkullMeta meta)) {
            return null;
        }

        meta.setOwningPlayer(player);

        String name = ConfigUtil.langConfig.playerHeadName.replace("%entity%", player.getName());

        meta.setDisplayName(MessageUtil.format(name));

        itemStack.setItemMeta(meta);

        return itemStack;
    }

    public static List<String> getEntityNames() {
        List<String> names = new ArrayList<>();

        for (EntityType type : HEAD_CONFIG.keySet()) {
            names.add(type.name());
        }

        return names;
    }
}
