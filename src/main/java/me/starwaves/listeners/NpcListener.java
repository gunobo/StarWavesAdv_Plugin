package me.starwaves.listeners;

import me.starwaves.StarWavesPlugin;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.List;
import java.util.Map;

public class NpcListener implements Listener {

    private final StarWavesPlugin plugin;

    public NpcListener(StarWavesPlugin plugin) {
        this.plugin = plugin;
    }

    // ─────────────────────────────────────────────
    // Citizens NPC 우클릭 → 발전 과제 부여
    // ─────────────────────────────────────────────
    @EventHandler
    public void onNpcRightClick(NPCRightClickEvent event) {
        Player player = event.getClicker();
        int npcId = event.getNPC().getId();

        List<Map<?, ?>> npcs = plugin.getConfig().getMapList("registered_npcs");
        for (Map<?, ?> npc : npcs) {
            Object idObj = npc.get("npc_id");
            if (idObj == null) continue;
            if (((Number) idObj).intValue() != npcId) continue;

            String advId    = (String) npc.get("advancement");
            String criteria = (String) npc.get("criteria");
            grantCriteria(player, advId, criteria);
            return;
        }
    }

    private void grantCriteria(Player player, String advancementId, String criteria) {
        NamespacedKey key = NamespacedKey.fromString(advancementId);
        if (key == null) {
            plugin.getLogger().warning("잘못된 발전 과제 ID: " + advancementId);
            return;
        }

        Advancement adv = plugin.getServer().getAdvancement(key);
        if (adv == null) {
            plugin.getLogger().warning("발전 과제를 찾을 수 없음: " + advancementId);
            return;
        }

        AdvancementProgress progress = player.getAdvancementProgress(adv);

        // 이 criteria를 이미 찾은 경우
        if (progress.getAwardedCriteria().contains(criteria)) {
            String msg = plugin.getConfig().getString("messages.npc_already_found",
                    "&a이미 찾은 NPC입니다!");
            player.sendMessage(HeadListener.colorize(msg));
            return;
        }

        progress.awardCriteria(criteria);

        // 현재 진행 상황 계산
        int current = progress.getAwardedCriteria().size();
        int total = adv.getCriteria().size();

        String msg = plugin.getConfig().getString("messages.npc_found",
                "&6[StarWaves] &eNPC를 발견했습니다! &7({current}/{total})");
        msg = msg.replace("{current}", String.valueOf(current))
                 .replace("{total}", String.valueOf(total));
        player.sendMessage(HeadListener.colorize(msg));
    }
}
