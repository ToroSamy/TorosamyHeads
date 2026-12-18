package net.torosamy.torosamyHeads.data;

import com.destroystokyo.paper.profile.PlayerProfile;
import net.torosamy.torosamyCore.item.meta.DisplayName;
import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyHeads.api.TorosamyHeadsAPI;
import net.torosamy.torosamyHeads.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerTextures;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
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

    private final String texture;

    private final String dropFormula;

    private final int hashCode;

    private final UUID uuid;

    private final ItemStack head;

    public MobHead(double dropRate, EntityType type, String texture) {
        this(type.name(), dropRate, type, texture, null, 0);
    }

    public MobHead(double dropRate, EntityType type, String texture, String dropFormula) {
        this(type.name(), dropRate, type, texture, dropFormula, 0);
    }

    public MobHead(String name, double dropRate, EntityType type, String texture, String dropFormula, int hashCode) {
        this.name = name;
        this.dropRate = dropRate;
        this.entityType = type;
        this.texture = texture;
        this.dropFormula = dropFormula;
        this.hashCode = hashCode;
        this.uuid = UUID.nameUUIDFromBytes(("torosamyheads:" + type.name()).getBytes(StandardCharsets.UTF_8));

        ItemStack item = new ItemStack(Material.PLAYER_HEAD);

        if (!(item.getItemMeta() instanceof SkullMeta skullMeta)) {
            this.head = item;
            return;
        }

        applyTexture(skullMeta);
        item.setItemMeta(skullMeta);
        applyDisplay(item);
        applyIdentifier(item);

        this.head = item;
    }

    private void applyIdentifier(ItemStack item) {
        NbtUtil.setString(item, TorosamyHeadsAPI.TOROSAMY_HEAD_KEY, name);
        NbtUtil.setInteger(item, TorosamyHeadsAPI.TOROSAMY_HEAD_HASH_CODE_KEY, hashCode);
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

    private void applyDisplay(ItemStack item) {
        String name = ConfigUtil.langConfig.mobHeadName.replace("%entity%", this.name);

        DisplayName.getInstance().setValue(null, item, name);
    }

    private void applyLore(SkullMeta skullMeta) {
        //TODO
//        skullMeta.setLore(ConfigUtil.langConfig.mobHeadLore);
    }

    private void applyTexture(SkullMeta meta) {
        try {
            URL skin = URI.create(TorosamyHeadsAPI.TEXTURE_URL + texture).toURL();
            PlayerProfile profile = Bukkit.createProfile(uuid, TorosamyHeadsAPI.TEXTURE_OWNER_NAME);
            PlayerTextures textures = profile.getTextures();
            textures.setSkin(skin);
            profile.setTextures(textures);

            meta.setOwnerProfile(profile);
        } catch (MalformedURLException _) {
        }
    }

    public boolean rollDrop() {
        return rollDrop(0.0);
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
}
