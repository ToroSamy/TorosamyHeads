package net.torosamy.torosamyHeads;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyHeads.api.TorosamyHeadsAPI;
import net.torosamy.torosamyHeads.utils.CommandUtil;
import net.torosamy.torosamyHeads.utils.ConfigUtil;
import net.torosamy.torosamyHeads.utils.ListenerUtil;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class TorosamyHeads extends JavaPlugin {
    private static TorosamyHeads instance;


    @Override
    public void onEnable() {
        instance = this;
        ConfigUtil.initConfig();
        ConfigUtil.reloadConfig();

        ListenerUtil.registerListener();
        CommandUtil.registerCommand();

        TorosamyHeadsAPI.load();


        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a插件 &eTorosamyHeads &a成功开启喵~"));
    }

    @Override
    public void onDisable() {
        instance = null;

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c插件 &eTorosamyHeads &c成功关闭喵~"));
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c作者 &eTorosamy|yweiyang"));
    }

    public static TorosamyHeads getInstance() {
        return instance;
    }
}
