package me.starwaves.listeners;

import me.starwaves.RewardManager;
import me.starwaves.StarWavesPlugin;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent; // Player가 붙은 이름으로 확인!

public class AchievementListener implements Listener {

    private final StarWavesPlugin plugin;
    private final RewardManager rewardManager;

    public AchievementListener(StarWavesPlugin plugin, RewardManager rewardManager) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
    }

    @EventHandler
    public void onAdvancementDone(PlayerAdvancementDoneEvent event) { // 이벤트명 수정
        Player player = event.getPlayer();
        Advancement advancement = event.getAdvancement();

        // 발전 과제 ID 추출 (예: starwaves:funya_head)
        String advId = advancement.getKey().toString();

        // Config에 보상 설정이 있는지 확인 후 지급
        if (plugin.getConfig().contains("rewards." + advId)) {
            rewardManager.giveRewards(player, advId);
        }
    }
}