package net.torosamy.torosamyHeads.utils;


import net.torosamy.torosamyCore.commands.CommandManager;
import net.torosamy.torosamyHeads.TorosamyHeads;
import net.torosamy.torosamyHeads.commands.AdminCommand;

public class CommandUtil {
    private static final CommandManager commandManager = new CommandManager(TorosamyHeads.getInstance());

    public static final AdminCommand ADMIN_COMMAND = new AdminCommand();

    public static void registerCommand() {
        commandManager.annotationParser.parse(ADMIN_COMMAND);
    }
}
