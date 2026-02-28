package me.starwaves.tasks;

import me.starwaves.StarWavesPlugin;
import me.starwaves.listeners.HeadListener;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TelescopeTask extends BukkitRunnable {

    private final StarWavesPlugin plugin;
    private static final String ADVANCEMENT_ID = "starwaves:telescope_look";
    private static final String CRITERIA = "look_together";

    // 바라보는 각도 허용 범위 (cos 값): cos(20°) ≈ 0.940
    private static final double LOOK_THRESHOLD = 0.940;

    // 줌 시작 시간 기록 (UUID → 시작 시각 ms)
    private final Map<UUID, Long> zoomStartTimes = new HashMap<>();

    public TelescopeTask(StarWavesPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        long now = System.currentTimeMillis();

        Collection<? extends Player> online = plugin.getServer().getOnlinePlayers();

        // 현재 줌 중인 플레이어 UUID 수집 + 시작 시간 기록
        Set<UUID> currentlyZooming = new HashSet<>();
        for (Player player : online) {
            if (player.getInventory().getItemInMainHand().getType() == Material.SPYGLASS
                    && player.isUsingItem()) {
                UUID uuid = player.getUniqueId();
                currentlyZooming.add(uuid);
                zoomStartTimes.putIfAbsent(uuid, now);
            }
        }

        // 줌을 멈춘 플레이어 기록 제거
        zoomStartTimes.keySet().retainAll(currentlyZooming);

        // 1초(1000ms) 이상 줌을 유지한 플레이어만 추출
        List<Player> scopeUsers = new ArrayList<>();
        for (Player player : online) {
            Long startTime = zoomStartTimes.get(player.getUniqueId());
            if (startTime != null && now - startTime >= 1000L) {
                scopeUsers.add(player);
            }
        }

        if (scopeUsers.size() < 2) return;

        // 두 명씩 비교: 같은 월드 + 서로를 바라보고 있음
        for (int i = 0; i < scopeUsers.size(); i++) {
            for (int j = i + 1; j < scopeUsers.size(); j++) {
                Player p1 = scopeUsers.get(i);
                Player p2 = scopeUsers.get(j);

                if (!p1.getWorld().equals(p2.getWorld())) continue;
                if (!isLookingAt(p1, p2)) continue;  // p1이 p2를 바라보는지
                if (!isLookingAt(p2, p1)) continue;  // p2가 p1을 바라보는지

                grantTelescope(p1);
                grantTelescope(p2);
            }
        }
    }

    /**
     * watcher가 target을 바라보고 있는지 판단
     * (시선 방향과 상대방 방향의 내적이 LOOK_THRESHOLD 이상이면 true)
     */
    private boolean isLookingAt(Player watcher, Player target) {
        Vector toTarget = target.getEyeLocation().toVector()
                .subtract(watcher.getEyeLocation().toVector());
        if (toTarget.lengthSquared() == 0) return false;
        toTarget.normalize();

        Vector direction = watcher.getEyeLocation().getDirection();
        double dot = direction.dot(toTarget);
        return dot >= LOOK_THRESHOLD;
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
