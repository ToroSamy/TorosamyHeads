package net.torosamy.torosamyHeads.data;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.item.meta.SkullData;
import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyHeads.api.TorosamyHeadsAPI;
import net.torosamy.torosamyHeads.utils.ConfigUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class MobHead {
    private static final List<EntityType> VANILLA_ENTITY = List.of(
            EntityType.ZOMBIE,
            EntityType.SKELETON,
            EntityType.WITHER_SKELETON,
            EntityType.CREEPER,
            EntityType.ENDER_DRAGON,
            EntityType.PIGLIN
    );

    private final String name;

    private final Double dropRate;

    private final EntityType entityType;

    private final String dropFormula;

    private final int hashCode;

    private final ItemStack head;

    private final String texture;

    public MobHead(ConfigurationSection config, ItemStack item, String name, EntityType type) {
        this.name = name;
        this.entityType = type;
        this.dropRate = config.getDouble("drop-rate", ConfigUtil.mainConfig.defaultDropRate);
        this.dropFormula =  config.getString("drop-formula", null);
        this.hashCode = TorosamyCoreAPI.saveString(config).hashCode();
        this.texture = SkullData.getInstance().getValue(item);

        NbtUtil.setString(item, TorosamyHeadsAPI.TOROSAMY_HEAD_KEY, name);
        NbtUtil.setInteger(item, TorosamyHeadsAPI.TOROSAMY_HEAD_HASH_CODE_KEY, hashCode);

        this.head = item;
    }

    public ItemStack getHead() {
        return head.clone();
    }

    public String getName() {
        return name;
    }

    public int getHashCode() {
        return hashCode;
    }

    public double getDropRate() {
        return dropRate;
    }

    public String getDropFormula() {
        return dropFormula;
    }


    public boolean rollDrop(double rate) {
        double chance = dropRate * (1.0D + rate);

        if (chance <= 0.0D) {
            return false;
        }

        if (chance >= 1.0D) {
            return true;
        }

        return ThreadLocalRandom.current().nextDouble() < chance;
    }

    public boolean isVanillaEntity() {
        return VANILLA_ENTITY.contains(this.entityType);
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public String getTexture() {
        return texture;
    }
}
