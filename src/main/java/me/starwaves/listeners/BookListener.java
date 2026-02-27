package me.starwaves.listeners;

import me.starwaves.StarWavesPlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerEditBookEvent;

public class BookListener implements Listener {

    private final StarWavesPlugin plugin;
    private static final String ADVANCEMENT_ID = "starwaves:jail_crime";
    private static final String CRITERIA = "sign_the_book";

    public BookListener(StarWavesPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBookSign(PlayerEditBookEvent event) {
        // 서명(완성)할 때만 처리
        if (!event.isSigning()) return;

        Player player = event.getPlayer();

        NamespacedKey key = NamespacedKey.fromString(ADVANCEMENT_ID);
        if (key == null) return;

        Advancement adv = plugin.getServer().getAdvancement(key);
        if (adv == null) return;

        AdvancementProgress progress = player.getAdvancementProgress(adv);
        if (progress.isDone()) return;

        progress.awardCriteria(CRITERIA);

        String msg = plugin.getConfig().getString("messages.book_complete",
                "&6[StarWaves] &e죄명을 기록하고 서명했습니다!");
        player.sendMessage(HeadListener.colorize(msg));
    }
}
