package me.starwaves;

import me.starwaves.commands.StarWavesCommand;
import me.starwaves.listeners.AchievementListener;
import me.starwaves.listeners.BookListener;
import me.starwaves.listeners.HeadListener;
import me.starwaves.listeners.RewardGuiListener;
import me.starwaves.tasks.TelescopeTask;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class StarWavesPlugin extends JavaPlugin {

    private static StarWavesPlugin instance;
    private BukkitTask telescopeTask;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        RewardManager rewardManager = new RewardManager(this);

        // 이벤트 리스너 등록
        getServer().getPluginManager().registerEvents(new HeadListener(this), this);
        getServer().getPluginManager().registerEvents(new BookListener(this), this);
        getServer().getPluginManager().registerEvents(new RewardGuiListener(this), this);
        getServer().getPluginManager().registerEvents(new AchievementListener(this, rewardManager), this);
        // 망원경 감지 태스크 (20틱 = 1초마다 실행)
        telescopeTask = new TelescopeTask(this).runTaskTimer(this, 20L, 20L);

        // 명령어 + 탭 자동완성 등록
        StarWavesCommand cmd = new StarWavesCommand(this);
        getCommand("starwavesadv").setExecutor(cmd);
        getCommand("starwavesadv").setTabCompleter(cmd);

        getLogger().info("StarWaves Adventures 플러그인이 활성화됐습니다!");
    }

    @Override
    public void onDisable() {
        if (telescopeTask != null) {
            telescopeTask.cancel();
        }
        getLogger().info("StarWaves Adventures 플러그인이 비활성화됐습니다.");
    }

    public static StarWavesPlugin getInstance() {
        return instance;
    }
}
