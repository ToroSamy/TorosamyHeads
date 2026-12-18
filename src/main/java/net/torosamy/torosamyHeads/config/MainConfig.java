package net.torosamy.torosamyHeads.config;

import net.torosamy.torosamyCore.config.IConfigManage;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class MainConfig implements IConfigManage {
    public Double dropRate;

    public Boolean pkOnly;

    public Double lootingRate;

    public Boolean mobPkOnly;

    public Boolean dropVanillaHeads;

    public Boolean chargedCreeperHeads;

    public Boolean chargedCreeperHeadsMob;

    public Double defaultDropRate;

    public String dropFormula;

    public List<String> blackWorlds;

    public List<String> ignorePlayerHead;

    public String permissionCanBehead;

    public String permissionCanBeheadMob;

    public String permissionAlwaysBehead;

    public String permissionAlwaysBeheadMob;

    public ItemStack previousPage;

    public ItemStack nextPage;

    public Boolean opAlwaysBehead;
    
    public Boolean opAlwaysBeheadMob;

    public String playerHeadName;

    public Integer playerHeadRandomCode;
}
