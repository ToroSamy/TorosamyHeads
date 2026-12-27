package net.torosamy.torosamyHeads.commands;

import net.torosamy.torosamyCore.menu.MenuHolder;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyHeads.api.TorosamyHeadsAPI;
import net.torosamy.torosamyHeads.data.Catalog;
import net.torosamy.torosamyHeads.data.MobHead;
import net.torosamy.torosamyHeads.utils.ConfigUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.List;
import java.util.Locale;

public class AdminCommand {
    @Command(value = "heads reload")
    @Permission("torosamyheads.reload")
    @CommandDescription("重载TorosamyHeads配置文件")
    public void reloadConfig(CommandSender sender) {
        ConfigUtil.reloadConfig();

        TorosamyHeadsAPI.load();

        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.reloadMessage));
    }

    @Command(value = "heads spawn-player <victim> <player> [amount]")
    @Permission("torosamyheads.spawn.player")
    @CommandDescription("获取玩家的头颅")
    public void spawnPlayer(CommandSender sender,
                            @Argument("victim")Player victim,
                            @Argument("player")Player player,
                            @Argument("amount")@Default("1") Integer amount) {
        ItemStack head = TorosamyHeadsAPI.generatePlayerHead(victim);

        if (head == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.entityTypeNotFound));
            return;
        }

        head.setAmount(amount);

        player.getInventory().addItem(head);
    }

    @Command(value = "heads catalog <page> <player>")
    @Permission("torosamyheads.catalog.admin")
    @CommandDescription("打开头颅图鉴")
    public void catalogOther(CommandSender sender, @Argument("page")int page, @Argument("player")Player player) {
        Catalog catalog = MenuHolder.getMenu(TorosamyHeadsAPI.TOROSAMY_HEAD_KEY + page, Catalog.class);

        if (catalog == null) {
            sender.sendMessage(MessageUtil.component(MessageUtil.invalidPage()));
            return;
        }

        player.openInventory(catalog.getInventory());
    }

    @Command(value = "heads spawn-mob <mob> <player> [amount]")
    @Permission("torosamyheads.spawn.mob")
    @CommandDescription("获取生物的头颅")
    public void spawnMobs(CommandSender sender,
                          @Argument(value = "mob", suggestions = "mob")String entityTypeName,
                          @Argument("player")Player player,
                          @Argument("amount")@Default("1") Integer amount) {
        EntityType entityType = Registry.ENTITY_TYPE.get(NamespacedKey.minecraft(entityTypeName.toLowerCase(Locale.ROOT)));

        if (entityType == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.entityTypeNotFound));
            return;
        }

        MobHead mobHead = TorosamyHeadsAPI.getMobHead(entityType);

        if (mobHead == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.entityTypeNotFound));
            return;
        }

        ItemStack head = mobHead.getHead();

        if (head == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.entityTypeNotFound));
            return;
        }

        head.setAmount(amount);

        player.getInventory().addItem(head);
    }

    @Suggestions("mob")
    public List<String> suggestMobs(CommandContext<CommandSender> context, CommandInput input) {
        return TorosamyHeadsAPI.getEntityNames();
    }
}
