package me.starwaves.commands;

import me.starwaves.StarWavesPlugin;
import me.starwaves.listeners.HeadListener;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StarWavesCommand implements CommandExecutor, TabCompleter {

    private static final Map<String, List<String>> ADV_CRITERIA = new LinkedHashMap<>();
    static {
        ADV_CRITERIA.put("starwaves:funya_head",   List.of("find_head_1","find_head_2","find_head_3","find_head_4","find_head_5"));
        ADV_CRITERIA.put("starwaves:maraeng_head",  List.of("find_head_1","find_head_2","find_head_3","find_head_4","find_head_5"));
        ADV_CRITERIA.put("starwaves:slippeo_head",  List.of("find_skin"));
        ADV_CRITERIA.put("starwaves:telescope_look",List.of("look_together"));
        ADV_CRITERIA.put("starwaves:jail_crime",    List.of("sign_the_book"));
    }

    private final StarWavesPlugin plugin;

    public StarWavesCommand(StarWavesPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("플레이어만 사용 가능합니다.");
            return true;
        }

        if (!player.hasPermission("starwaves.admin")) {
            player.sendMessage(HeadListener.colorize("&c권한이 없습니다."));
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        return switch (args[0].toLowerCase()) {
            case "register" -> handleRegister(player, args);
            case "list"     -> handleList(player);
            case "remove"   -> handleRemove(player, args);
            case "rewardedit"     -> handleEdit(player);
            case "reload"   -> {
                plugin.reloadConfig();
                player.sendMessage(HeadListener.colorize("&a설정을 다시 로드했습니다."));
                yield true;
            }
            default -> {
                sendHelp(player);
                yield true;
            }
        };
    }

    private boolean handleEdit(Player player) {
        Inventory gui = Bukkit.createInventory(null, 9, "§8보상 설정: 발전 과제 선택");
        int slot = 0;
        for (String advId : ADV_CRITERIA.keySet()) {
            ItemStack icon = new ItemStack(Material.BOOK);
            ItemMeta meta = icon.getItemMeta();
            if (meta != null) {
                meta.setDisplayName("§e" + advId);
                List<String> lore = new ArrayList<>();
                lore.add("§7클릭하여 보상 아이템을 설정합니다.");
                meta.setLore(lore);
                icon.setItemMeta(meta);
            }
            gui.setItem(slot++, icon);
        }
        player.openInventory(gui);
        return true;
    }

    private boolean handleRegister(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(HeadListener.colorize("&c사용법: /starwavesadv register <id> <criteria>"));
            return true;
        }
        Block target = player.getTargetBlockExact(5);
        if (target == null || (target.getType() != Material.PLAYER_HEAD && target.getType() != Material.PLAYER_WALL_HEAD)) {
            player.sendMessage(HeadListener.colorize("&c머리 블록을 바라보고 사용하세요."));
            return true;
        }
        String advId = args[1];
        String criteria = args[2];
        Location loc = target.getLocation();
        List<Map<?, ?>> heads = new ArrayList<>(plugin.getConfig().getMapList("registered_heads"));
        Map<String, Object> data = new HashMap<>();
        data.put("world", loc.getWorld().getName());
        data.put("x", loc.getBlockX()); data.put("y", loc.getBlockY()); data.put("z", loc.getBlockZ());
        data.put("advancement", advId); data.put("criteria", criteria);
        heads.add(data);
        plugin.getConfig().set("registered_heads", heads);
        plugin.saveConfig();
        player.sendMessage(HeadListener.colorize("&a머리가 등록됐습니다!"));
        return true;
    }

    private boolean handleList(Player player) {
        List<Map<?, ?>> heads = plugin.getConfig().getMapList("registered_heads");
        player.sendMessage(HeadListener.colorize("&6=== 등록된 머리 목록 ==="));
        for (int i = 0; i < heads.size(); i++) {
            Map<?, ?> h = heads.get(i);
            player.sendMessage(HeadListener.colorize("&e[" + (i + 1) + "] &f" + h.get("advancement")));
        }
        return true;
    }

    private boolean handleRemove(Player player, String[] args) {
        if (args.length < 2) {
            Block target = player.getTargetBlockExact(5);
            if (target != null) removeByLocation(player, target.getLocation());
        } else {
            try { removeByIndex(player, Integer.parseInt(args[1]) - 1); }
            catch (NumberFormatException e) { player.sendMessage("§c번호를 입력하세요."); }
        }
        return true;
    }

    private void removeByLocation(Player player, Location loc) {
        List<Map<?, ?>> heads = new ArrayList<>(plugin.getConfig().getMapList("registered_heads"));
        boolean removed = heads.removeIf(h -> h.get("world").equals(loc.getWorld().getName()) && (int) h.get("x") == loc.getBlockX() && (int) h.get("y") == loc.getBlockY() && (int) h.get("z") == loc.getBlockZ());
        if (removed) { plugin.getConfig().set("registered_heads", heads); plugin.saveConfig(); player.sendMessage("§a제거됨"); }
    }

    private void removeByIndex(Player player, int index) {
        List<Map<?, ?>> heads = new ArrayList<>(plugin.getConfig().getMapList("registered_heads"));
        if (index >= 0 && index < heads.size()) { heads.remove(index); plugin.getConfig().set("registered_heads", heads); plugin.saveConfig(); player.sendMessage("§a제거됨"); }
    }

    private void sendHelp(Player player) {
        player.sendMessage("§e/starwavesadv rewardedit - 보상 설정");
        player.sendMessage("§e/starwavesadv register <id> <criteria>");
        player.sendMessage("§e/starwavesadv list / remove / reload");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) return List.of("register", "list", "remove", "reload", "rewardedit");
        if (args[0].equalsIgnoreCase("register")) {
            if (args.length == 2) return new ArrayList<>(ADV_CRITERIA.keySet());
            if (args.length == 3) return ADV_CRITERIA.getOrDefault(args[1], List.of());
        }
        return List.of();
    }
}