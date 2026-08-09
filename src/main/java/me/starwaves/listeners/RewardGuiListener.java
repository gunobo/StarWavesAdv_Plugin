package me.starwaves.listeners;

import me.starwaves.StarWavesPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class RewardGuiListener implements Listener {

    private final StarWavesPlugin plugin;
    private final String MAIN_TITLE = "§8보상 설정: 발전 과제 선택";
    private final String EDIT_PREFIX = "§8보상 편집: ";

    public RewardGuiListener(StarWavesPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onGuiClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        if (!title.equals(MAIN_TITLE) && !title.startsWith(EDIT_PREFIX)) return;

        if (title.equals(MAIN_TITLE)) {
            event.setCancelled(true);
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.AIR) return;

            String advId = clicked.getItemMeta().getDisplayName().replace("§e", "");
            openRewardEditor((Player) event.getWhoClicked(), advId);
        }
    }

    private void openRewardEditor(Player player, String advId) {
        Inventory inv = Bukkit.createInventory(null, 27, EDIT_PREFIX + advId);
        List<?> list = plugin.getConfig().getList("rewards." + advId);
        if (list != null) {
            ItemStack[] contents = list.toArray(new ItemStack[0]);
            inv.setContents(contents);
        }
        player.openInventory(inv);
    }

    @EventHandler
    public void onGuiClose(InventoryCloseEvent event) {
        String title = event.getView().getTitle();
        if (!title.startsWith(EDIT_PREFIX)) return;

        String advId = title.replace(EDIT_PREFIX, "");
        List<ItemStack> rewards = new ArrayList<>();
        for (ItemStack item : event.getInventory().getContents()) {
            if (item != null && item.getType() != Material.AIR) rewards.add(item);
        }

        plugin.getConfig().set("rewards." + advId, rewards);
        plugin.saveConfig();
        event.getPlayer().sendMessage("§a" + advId + " 보상 저장 완료!");
    }
}