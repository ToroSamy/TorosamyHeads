package net.torosamy.torosamyHeads.data;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.menu.MenuHolder;
import net.torosamy.torosamyHeads.api.TorosamyHeadsAPI;
import net.torosamy.torosamyHeads.utils.ConfigUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class Catalog extends MenuHolder {
    private static final List<Integer> fillItemSlots = List.of(
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 17, 18, 26, 27, 35, 36, 44,
            45, 46, 47, 48, 49, 50, 51, 52, 53
    );

    private final int page;

    public static Catalog get(int headIndex) {
        int page = (headIndex / 28) + 1;
        Catalog catalog = Catalog.getMenu(TorosamyHeadsAPI.TEXTURE_OWNER_NAME + page, Catalog.class);

        if (catalog == null) {
            return new Catalog(page);
        }

        return catalog;
    }

    public Catalog(int page) {
        super(TorosamyHeadsAPI.TEXTURE_OWNER_NAME + page, ConfigUtil.langConfig.catalogTitle, 54, true, fillItemSlots);
        inventory.setItem(53, ConfigUtil.mainConfig.nextPage);
        inventory.setItem(52, ConfigUtil.mainConfig.previousPage);
        this.page = page;

        register(false);
    }

    private boolean clickPreviousPage(Player player, int slot) {
        if (slot != 52) {
            return false;
        }

        if (page > 1) {
            Catalog menu = MenuHolder.getMenu(TorosamyHeadsAPI.TEXTURE_OWNER_NAME + (page - 1), Catalog.class);

            if (menu == null) {
                return true;
            }

            player.openInventory(menu.inventory);
        }

        return true;
    }

    private boolean clickNextPage(Player player, int slot) {
        if (slot != 53) {
            return false;
        }

        if (page < TorosamyCoreAPI.getTotalPage(TorosamyHeadsAPI.getEntityNames().size(), 28)) {
            Catalog menu = MenuHolder.getMenu(TorosamyHeadsAPI.TEXTURE_OWNER_NAME + (page + 1), Catalog.class);

            if (menu == null) {
                return true;
            }

            player.openInventory(menu.inventory);
        }
        return true;
    }

    @Override
    protected void handleClick(@NonNull InventoryClickEvent event, @NonNull Player player) {
        int slot = event.getSlot();
        if (clickNextPage(player, slot)) {
            return;
        }

        if (clickPreviousPage(player, slot)) {
            return;
        }

        if (fillItemSlots.contains(slot) || !player.isOp()) {
            return;
        }

        ItemStack item = inventory.getItem(slot);
        if (item == null || item.getType() == Material.AIR) {
            return;
        }

        player.getInventory().addItem(item.clone());
    }

    @Override
    protected void handleCloseGUI(@NonNull InventoryCloseEvent event, @NonNull Player player) {
        return;
    }
}
