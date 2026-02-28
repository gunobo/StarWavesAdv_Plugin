package me.starwaves.tasks;

import me.starwaves.StarWavesPlugin;
import me.starwaves.listeners.HeadListener;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class TelescopeTask extends BukkitRunnable {

    private final StarWavesPlugin plugin;
    private static final String ADVANCEMENT_ID = "starwaves:telescope_look";
    private static final String CRITERIA = "look_together";

    public TelescopeTask(StarWavesPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        double range = plugin.getConfig().getDouble("telescope_range", 100.0);

        // 스파이글라스를 주 손에 들고 줌(우클릭 유지) 중인 플레이어 목록
        List<Player> scopeUsers = new ArrayList<>();
        Collection<? extends Player> online = plugin.getServer().getOnlinePlayers();
        for (Player player : online) {
            if (player.getInventory().getItemInMainHand().getType() == Material.SPYGLASS
                    && player.isUsingItem()) {
                scopeUsers.add(player);
            }
        }

        if (scopeUsers.size() < 2) return;

        // 두 명씩 비교: 같은 월드 + 범위 내 + 두 명 모두 아직 발전 과제 미완료
        for (int i = 0; i < scopeUsers.size(); i++) {
            for (int j = i + 1; j < scopeUsers.size(); j++) {
                Player p1 = scopeUsers.get(i);
                Player p2 = scopeUsers.get(j);

                if (!p1.getWorld().equals(p2.getWorld())) continue;
                if (p1.getLocation().distance(p2.getLocation()) > range) continue;

                grantTelescope(p1);
                grantTelescope(p2);
            }
        }
    }

    private void grantTelescope(Player player) {
        NamespacedKey key = NamespacedKey.fromString(ADVANCEMENT_ID);
        if (key == null) return;

        Advancement adv = plugin.getServer().getAdvancement(key);
        if (adv == null) return;

        AdvancementProgress progress = player.getAdvancementProgress(adv);
        if (progress.isDone()) return;

        progress.awardCriteria(CRITERIA);

        String msg = plugin.getConfig().getString("messages.telescope_complete",
                "&6[StarWaves] &e서로 망원경으로 바라봤습니다!");
        player.sendMessage(HeadListener.colorize(msg));
    }
}
