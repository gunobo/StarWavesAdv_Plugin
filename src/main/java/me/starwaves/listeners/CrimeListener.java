package me.starwaves.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import me.starwaves.StarWavesPlugin;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CrimeListener implements Listener {

    private final StarWavesPlugin plugin;
    private static final String ADVANCEMENT_ID = "starwaves:jail_crime";
    private static final String CRITERIA = "sign_the_book";

    // 채팅 입력을 기다리는 플레이어 목록
    private final Map<UUID, Boolean> waitingPlayers = new HashMap<>();

    public CrimeListener(StarWavesPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Block block = event.getClickedBlock();
        if (block == null) return;

        Player player = event.getPlayer();
        int bx = block.getX(), by = block.getY(), bz = block.getZ();
        String bw = block.getWorld().getName();

        List<Map<?, ?>> crimeBlocks = plugin.getConfig().getMapList("registered_crime_blocks");
        boolean matched = false;
        for (Map<?, ?> cb : crimeBlocks) {
            if (!bw.equals(cb.get("world"))) continue;
            if (((Number) cb.get("x")).intValue() != bx) continue;
            if (((Number) cb.get("y")).intValue() != by) continue;
            if (((Number) cb.get("z")).intValue() != bz) continue;
            matched = true;
            break;
        }
        if (!matched) return;

        // 이미 완료한 경우
        NamespacedKey key = NamespacedKey.fromString(ADVANCEMENT_ID);
        if (key == null) return;

        Advancement adv = plugin.getServer().getAdvancement(key);
        if (adv == null) return;

        AdvancementProgress progress = player.getAdvancementProgress(adv);
        if (progress.isDone()) {
            String msg = plugin.getConfig().getString("messages.crime_already_done", "&a이미 죄명을 고백했습니다!");
            player.sendMessage(HeadListener.colorize(msg));
            return;
        }

        // 이미 채팅 대기 중인 경우 무시
        if (waitingPlayers.containsKey(player.getUniqueId())) return;

        waitingPlayers.put(player.getUniqueId(), true);
        String prompt = plugin.getConfig().getString("messages.crime_prompt",
                "&6[StarWaves] &e너의 죄목은 무엇인가? &7(채팅으로 입력)");
        player.sendMessage(HeadListener.colorize(prompt));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (!waitingPlayers.containsKey(player.getUniqueId())) return;

        waitingPlayers.remove(player.getUniqueId());
        event.setCancelled(true); // 채팅 메시지를 일반 채팅에 표시하지 않음

        String crime = PlainTextComponentSerializer.plainText().serialize(event.message());

        // advancement 처리는 메인 스레드에서 실행
        Bukkit.getScheduler().runTask(plugin, () -> {
            NamespacedKey key = NamespacedKey.fromString(ADVANCEMENT_ID);
            if (key == null) return;

            Advancement adv = plugin.getServer().getAdvancement(key);
            if (adv == null) return;

            AdvancementProgress progress = player.getAdvancementProgress(adv);
            if (progress.isDone()) return;

            progress.awardCriteria(CRITERIA);

            // 서버 전체에 죄명 공표
            String announce = plugin.getConfig().getString("messages.crime_announce",
                    "&6[StarWaves] &f{player}&e의 죄목: &f{crime}");
            announce = announce.replace("{player}", player.getName()).replace("{crime}", crime);
            Bukkit.broadcastMessage(HeadListener.colorize(announce));

            String complete = plugin.getConfig().getString("messages.crime_complete",
                    "&6[StarWaves] &e죄명을 고백했습니다!");
            player.sendMessage(HeadListener.colorize(complete));
        });
    }
}
