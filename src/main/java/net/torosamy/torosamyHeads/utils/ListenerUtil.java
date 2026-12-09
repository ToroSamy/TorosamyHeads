package net.torosamy.torosamyHeads.utils;


import net.torosamy.torosamyHeads.TorosamyHeads;
import net.torosamy.torosamyHeads.listener.DeathListener;

public class ListenerUtil {
    public static void registerListener() {
        TorosamyHeads.getInstance().getServer().getPluginManager().registerEvents(new DeathListener(), TorosamyHeads.getInstance());
    }
}
