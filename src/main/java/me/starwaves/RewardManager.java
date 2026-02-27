package me.starwaves;

import me.starwaves.listeners.HeadListener;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;

public class RewardManager {

    private final StarWavesPlugin plugin;

    public RewardManager(StarWavesPlugin plugin) {
        this.plugin = plugin;
    }

    public void giveRewards(Player player, String advancementId) {
        // 1. GUI 아이템 리스트 가져오기
        List<?> guiItems = plugin.getConfig().getList("rewards." + advancementId);

        if (guiItems != null && !guiItems.isEmpty()) {
            for (Object obj : guiItems) {
                if (obj instanceof ItemStack item) {
                    // 인벤토리에 지급 시도
                    Map<Integer, ItemStack> leftover = player.getInventory().addItem(item);

                    // 인벤토리가 꽉 차서 남은 아이템이 있다면 우편 발송
                    if (!leftover.isEmpty()) {
                        leftover.values().forEach(remainingItem -> {
                            String targetItemName;

                            // [코인 판별 로직 추가]
                            // 아이템의 CustomModelData를 확인하여 특정 코인인지 체크합니다.
                            ItemMeta meta = remainingItem.getItemMeta();
                            if (meta != null && meta.hasCustomModelData()) {
                                int cmd = meta.getCustomModelData();
                                targetItemName = switch (cmd) {
                                    case 101 -> "토끼코인";
                                    case 102 -> "늑대코인";
                                    case 103 -> "별코인";
                                    default -> remainingItem.getType().name();
                                };
                            } else {
                                // 추천코인은 보통 마그마 크림이므로 재질로 판별하거나 이름을 체크할 수 있습니다.
                                if (remainingItem.getType() == Material.MAGMA_CREAM) {
                                    targetItemName = "추천코인";
                                } else {
                                    targetItemName = remainingItem.getType().name();
                                }
                            }

                            int amount = remainingItem.getAmount();

                            // 명령어 실행: /우편발송 player [닉네임] [코인이름 또는 아이템코드] [수량]
                            String mailCmd = String.format("우편발송 player %s %s %d",
                                    player.getName(), targetItemName, amount);

                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), mailCmd);
                        });
                        player.sendMessage(HeadListener.colorize("&c인벤토리가 부족하여 일부 보상이 우편함으로 발송되었습니다."));
                    }
                }
            }
        } else {
            // 2. GUI 설정이 없을 때 기존 방식 처리
            ConfigurationSection section = plugin.getConfig().getConfigurationSection("rewards." + advancementId);
            if (section == null) return;

            int exp = section.getInt("experience", 0);
            if (exp > 0) player.giveExp(exp);

            for (String cmd : section.getStringList("commands")) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("{player}", player.getName()));
            }
        }

        // 공통 메시지 출력
        String msg = plugin.getConfig().getString("messages.reward_given", "&6[StarWaves] &a보상을 받았습니다!");
        if (msg != null && !msg.isEmpty()) {
            player.sendMessage(HeadListener.colorize(msg));
        }
    }
}