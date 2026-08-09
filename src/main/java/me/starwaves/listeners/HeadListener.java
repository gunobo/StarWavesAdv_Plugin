package me.starwaves.listeners;

import me.starwaves.StarWavesPlugin;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

import java.util.List;
import java.util.Map;

public class HeadListener implements Listener {

    private final StarWavesPlugin plugin;

    public HeadListener(StarWavesPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        // ─── 단계별 디버그 (비OP만) ───
        if (!player.isOp()) {
            plugin.getLogger().info("[HEAD-DEBUG] " + player.getName()
                    + " action=" + event.getAction()
                    + " hand=" + event.getHand()
                    + " cancelled=" + event.isCancelled()
                    + " block=" + (event.getClickedBlock() != null
                            ? event.getClickedBlock().getType() + "@"
                              + event.getClickedBlock().getX() + ","
                              + event.getClickedBlock().getY() + ","
                              + event.getClickedBlock().getZ()
                            : "null"));
        }

        // 오른쪽 클릭 + 주 손만 처리 (중복 실행 방지)
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Block block = event.getClickedBlock();
        if (block == null) return;
        if (block.getType() != Material.PLAYER_HEAD
                && block.getType() != Material.PLAYER_WALL_HEAD) return;

        int bx = block.getX(), by = block.getY(), bz = block.getZ();
        String bw = block.getWorld().getName();

        List<Map<?, ?>> heads = plugin.getConfig().getMapList("registered_heads");
        for (Map<?, ?> head : heads) {
            if (!bw.equals(head.get("world"))) continue;
            if (((Number) head.get("x")).intValue() != bx) continue;
            if (((Number) head.get("y")).intValue() != by) continue;
            if (((Number) head.get("z")).intValue() != bz) continue;

            String advId = (String) head.get("advancement");
            String criteria = (String) head.get("criteria");
            grantCriteria(player, advId, criteria);
            return;
        }

        plugin.getLogger().info("[HEAD-DEBUG] PLAYER_HEAD 인식됐지만 registered_heads에서 좌표 불일치");
    }

    public void grantCriteria(Player player, String advancementId, String criteria) {
        NamespacedKey key = NamespacedKey.fromString(advancementId);
        if (key == null) {
            plugin.getLogger().warning("잘못된 발전 과제 ID: " + advancementId);
            return;
        }

        Advancement adv = plugin.getServer().getAdvancement(key);
        if (adv == null) {
            plugin.getLogger().warning("발전 과제를 찾을 수 없음: " + advancementId
                    + " (데이터팩이 로드됐는지 확인하세요)");
            return;
        }

        AdvancementProgress progress = player.getAdvancementProgress(adv);

        if (progress.getAwardedCriteria().contains(criteria)) {
            String msg = plugin.getConfig().getString("messages.already_found", "&a이미 찾은 머리입니다!");
            player.sendMessage(colorize(msg));
            return;
        }

        progress.awardCriteria(criteria);

        // 현재 진행 상황 계산
        int current = progress.getAwardedCriteria().size();
        int total = adv.getCriteria().size();

        String msg = plugin.getConfig().getString("messages.head_found",
                "&6[StarWaves] &e머리를 발견했습니다! &7({current}/{total})");
        msg = msg.replace("{current}", String.valueOf(current))
                 .replace("{total}", String.valueOf(total));
        player.sendMessage(colorize(msg));
    }

    public static String colorize(String text) {
        return text.replace("&", "\u00A7");
    }
}
