package net.torosamy.torosamyHeads.utils;


import net.torosamy.torosamyHeads.TorosamyHeads;
import net.torosamy.torosamyHeads.listener.DeathListener;
import net.torosamy.torosamyHeads.listener.UpdateHeadListener;

public class ListenerUtil {
    public static void registerListener() {
        TorosamyHeads.getInstance().getServer().getPluginManager().registerEvents(new DeathListener(), TorosamyHeads.getInstance());
        TorosamyHeads.getInstance().getServer().getPluginManager().registerEvents(new UpdateHeadListener(), TorosamyHeads.getInstance());
    }
}
