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

import java.util.*;

public class StarWavesCommand implements CommandExecutor, TabCompleter {

    private static final Map<String, List<String>> ADV_CRITERIA = new LinkedHashMap<>();
    static {
        ADV_CRITERIA.put("starwaves:funya_head",     List.of("find_head_1","find_head_2","find_head_3","find_head_4","find_head_5"));
        ADV_CRITERIA.put("starwaves:maraeng_head",   List.of("find_head_1","find_head_2","find_head_3","find_head_4","find_head_5"));
        ADV_CRITERIA.put("starwaves:slippeo_head",   List.of("find_skin_1","find_skin_2","find_skin_3"));
        ADV_CRITERIA.put("starwaves:telescope_look", List.of("look_together"));
        ADV_CRITERIA.put("starwaves:jail_crime",     List.of("sign_the_book"));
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
            // ── 머리 블록 ──
            case "register"      -> handleRegister(player, args);
            case "list"          -> handleList(player);
            case "remove"        -> handleRemove(player, args);
            // ── 죄명 블록 ──
            case "registercrime" -> handleRegisterCrime(player, args);
            case "listcrime"     -> handleListCrime(player);
            case "removecrime"   -> handleRemoveCrime(player, args);
            // ── Citizens NPC ──
            case "registernpc"   -> handleRegisterNpc(player, args);
            case "listnpc"       -> handleListNpc(player);
            case "removenpc"     -> handleRemoveNpc(player, args);
            // ── 기타 ──
            case "rewardedit"    -> handleEdit(player);
            case "reload"        -> {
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

    // ═══════════════════════════════════════════
    // 보상 GUI
    // ═══════════════════════════════════════════

    private boolean handleEdit(Player player) {
        Inventory gui = Bukkit.createInventory(null, 9, "§8보상 설정: 발전 과제 선택");
        int slot = 0;
        for (String advId : ADV_CRITERIA.keySet()) {
            ItemStack icon = new ItemStack(Material.BOOK);
            ItemMeta meta = icon.getItemMeta();
            if (meta != null) {
                meta.setDisplayName("§e" + advId);
                meta.setLore(List.of("§7클릭하여 보상 아이템을 설정합니다."));
                icon.setItemMeta(meta);
            }
            gui.setItem(slot++, icon);
        }
        player.openInventory(gui);
        return true;
    }

    // ═══════════════════════════════════════════
    // 머리 블록
    // ═══════════════════════════════════════════

    private boolean handleRegister(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(HeadListener.colorize("&c사용법: /starwavesadv register <발전과제_id> <기준_id>"));
            return true;
        }
        Block target = player.getTargetBlockExact(5);
        if (target == null || (target.getType() != Material.PLAYER_HEAD && target.getType() != Material.PLAYER_WALL_HEAD)) {
            player.sendMessage(HeadListener.colorize("&c플레이어 머리 블록을 바라보고 사용하세요! (5블록 이내)"));
            return true;
        }

        String advId = args[1], criteria = args[2];
        Location loc = target.getLocation();
        List<Map<?, ?>> heads = new ArrayList<>(plugin.getConfig().getMapList("registered_heads"));

        for (Map<?, ?> h : heads) {
            if (matchesLocation(h, loc)) {
                player.sendMessage(HeadListener.colorize("&c이 위치는 이미 등록돼 있습니다!"));
                return true;
            }
        }

        heads.add(buildLocationData(loc, advId, criteria));
        plugin.getConfig().set("registered_heads", heads);
        plugin.saveConfig();

        player.sendMessage(HeadListener.colorize("&a머리가 등록됐습니다!"));
        player.sendMessage(HeadListener.colorize("&7발전과제: &e" + advId + " &7/ 기준: &e" + criteria));
        player.sendMessage(HeadListener.colorize("&7위치: &e" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ()));
        return true;
    }

    private boolean handleList(Player player) {
        List<Map<?, ?>> heads = plugin.getConfig().getMapList("registered_heads");
        if (heads.isEmpty()) { player.sendMessage(HeadListener.colorize("&7등록된 머리가 없습니다.")); return true; }
        player.sendMessage(HeadListener.colorize("&6=== 등록된 머리 (" + heads.size() + "개) ==="));
        for (int i = 0; i < heads.size(); i++) {
            Map<?, ?> h = heads.get(i);
            player.sendMessage(HeadListener.colorize("&e[" + (i+1) + "] &f" + h.get("advancement") + " / " + h.get("criteria")));
            player.sendMessage(HeadListener.colorize("    &7" + h.get("world") + " " + h.get("x") + ", " + h.get("y") + ", " + h.get("z")));
        }
        return true;
    }

    private boolean handleRemove(Player player, String[] args) {
        if (args.length < 2) {
            Block t = player.getTargetBlockExact(5);
            if (t == null) { player.sendMessage(HeadListener.colorize("&c번호를 입력하거나 블록을 바라보세요.")); return true; }
            removeFromList(player, "registered_heads", t.getLocation(), "머리");
        } else {
            removeFromListByIndex(player, "registered_heads", args[1], "머리");
        }
        return true;
    }

    // ═══════════════════════════════════════════
    // 죄명 블록
    // ═══════════════════════════════════════════

    private boolean handleRegisterCrime(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(HeadListener.colorize("&c사용법: /starwavesadv registercrime <발전과제_id> <기준_id>"));
            return true;
        }
        Block target = player.getTargetBlockExact(5);
        if (target == null || target.getType() == Material.AIR) {
            player.sendMessage(HeadListener.colorize("&c블록을 바라보고 사용하세요! (5블록 이내)"));
            return true;
        }

        String advId = args[1], criteria = args[2];
        Location loc = target.getLocation();
        List<Map<?, ?>> list = new ArrayList<>(plugin.getConfig().getMapList("registered_crime_blocks"));

        for (Map<?, ?> cb : list) {
            if (matchesLocation(cb, loc)) {
                player.sendMessage(HeadListener.colorize("&c이 위치는 이미 등록돼 있습니다!"));
                return true;
            }
        }

        list.add(buildLocationData(loc, advId, criteria));
        plugin.getConfig().set("registered_crime_blocks", list);
        plugin.saveConfig();

        player.sendMessage(HeadListener.colorize("&a죄명 블록이 등록됐습니다! &7(" + target.getType().name() + ")"));
        player.sendMessage(HeadListener.colorize("&7발전과제: &e" + advId + " &7/ 기준: &e" + criteria));
        player.sendMessage(HeadListener.colorize("&7위치: &e" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ()));
        return true;
    }

    private boolean handleListCrime(Player player) {
        List<Map<?, ?>> list = plugin.getConfig().getMapList("registered_crime_blocks");
        if (list.isEmpty()) { player.sendMessage(HeadListener.colorize("&7등록된 죄명 블록이 없습니다.")); return true; }
        player.sendMessage(HeadListener.colorize("&6=== 등록된 죄명 블록 (" + list.size() + "개) ==="));
        for (int i = 0; i < list.size(); i++) {
            Map<?, ?> cb = list.get(i);
            player.sendMessage(HeadListener.colorize("&e[" + (i+1) + "] &f" + cb.get("advancement") + " / " + cb.get("criteria")));
            player.sendMessage(HeadListener.colorize("    &7" + cb.get("world") + " " + cb.get("x") + ", " + cb.get("y") + ", " + cb.get("z")));
        }
        return true;
    }

    private boolean handleRemoveCrime(Player player, String[] args) {
        if (args.length < 2) {
            Block t = player.getTargetBlockExact(5);
            if (t == null) { player.sendMessage(HeadListener.colorize("&c번호를 입력하거나 블록을 바라보세요.")); return true; }
            removeFromList(player, "registered_crime_blocks", t.getLocation(), "죄명 블록");
        } else {
            removeFromListByIndex(player, "registered_crime_blocks", args[1], "죄명 블록");
        }
        return true;
    }

    // ═══════════════════════════════════════════
    // Citizens NPC
    // ═══════════════════════════════════════════

    private boolean handleRegisterNpc(Player player, String[] args) {
        if (args.length < 4) {
            player.sendMessage(HeadListener.colorize("&c사용법: /starwavesadv registernpc <npc_id> <발전과제_id> <기준_id>"));
            player.sendMessage(HeadListener.colorize("&7NPC ID 확인: Citizens에서 NPC 클릭 → &e/npc id"));
            return true;
        }

        int npcId;
        try { npcId = Integer.parseInt(args[1]); }
        catch (NumberFormatException e) { player.sendMessage(HeadListener.colorize("&cNPC ID는 숫자여야 합니다.")); return true; }

        String advId = args[2], criteria = args[3];
        List<Map<?, ?>> npcs = new ArrayList<>(plugin.getConfig().getMapList("registered_npcs"));

        for (Map<?, ?> npc : npcs) {
            if (((Number) npc.get("npc_id")).intValue() == npcId) {
                player.sendMessage(HeadListener.colorize("&cNPC ID &e" + npcId + " &c는 이미 등록돼 있습니다!"));
                return true;
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("npc_id",      npcId);
        data.put("advancement", advId);
        data.put("criteria",    criteria);
        npcs.add(data);
        plugin.getConfig().set("registered_npcs", npcs);
        plugin.saveConfig();

        player.sendMessage(HeadListener.colorize("&aNPC가 등록됐습니다!"));
        player.sendMessage(HeadListener.colorize("&7NPC ID: &e" + npcId + " &7/ 발전과제: &e" + advId + " &7/ 기준: &e" + criteria));
        return true;
    }

    private boolean handleListNpc(Player player) {
        List<Map<?, ?>> npcs = plugin.getConfig().getMapList("registered_npcs");
        if (npcs.isEmpty()) { player.sendMessage(HeadListener.colorize("&7등록된 NPC가 없습니다.")); return true; }
        player.sendMessage(HeadListener.colorize("&6=== 등록된 NPC (" + npcs.size() + "개) ==="));
        for (int i = 0; i < npcs.size(); i++) {
            Map<?, ?> npc = npcs.get(i);
            player.sendMessage(HeadListener.colorize("&e[" + (i+1) + "] &7NPC ID: &f" + npc.get("npc_id")
                    + " &7→ &f" + npc.get("advancement") + " / " + npc.get("criteria")));
        }
        return true;
    }

    private boolean handleRemoveNpc(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(HeadListener.colorize("&c사용법: /starwavesadv removenpc <번호>"));
            return true;
        }
        removeFromListByIndex(player, "registered_npcs", args[1], "NPC");
        return true;
    }

    // ═══════════════════════════════════════════
    // 공통 유틸
    // ═══════════════════════════════════════════

    private boolean matchesLocation(Map<?, ?> data, Location loc) {
        return data.get("world").equals(loc.getWorld().getName())
                && ((Number) data.get("x")).intValue() == loc.getBlockX()
                && ((Number) data.get("y")).intValue() == loc.getBlockY()
                && ((Number) data.get("z")).intValue() == loc.getBlockZ();
    }

    private Map<String, Object> buildLocationData(Location loc, String advId, String criteria) {
        Map<String, Object> data = new HashMap<>();
        data.put("world",       loc.getWorld().getName());
        data.put("x",           loc.getBlockX());
        data.put("y",           loc.getBlockY());
        data.put("z",           loc.getBlockZ());
        data.put("advancement", advId);
        data.put("criteria",    criteria);
        return data;
    }

    private void removeFromList(Player player, String configKey, Location loc, String label) {
        List<Map<?, ?>> list = new ArrayList<>(plugin.getConfig().getMapList(configKey));
        boolean removed = list.removeIf(e -> matchesLocation(e, loc));
        if (removed) { plugin.getConfig().set(configKey, list); plugin.saveConfig(); player.sendMessage(HeadListener.colorize("&a" + label + " 등록이 제거됐습니다.")); }
        else { player.sendMessage(HeadListener.colorize("&c이 위치에 등록된 " + label + "이 없습니다.")); }
    }

    private void removeFromListByIndex(Player player, String configKey, String indexStr, String label) {
        try {
            int index = Integer.parseInt(indexStr) - 1;
            List<Map<?, ?>> list = new ArrayList<>(plugin.getConfig().getMapList(configKey));
            if (index < 0 || index >= list.size()) { player.sendMessage(HeadListener.colorize("&c잘못된 번호입니다.")); return; }
            list.remove(index);
            plugin.getConfig().set(configKey, list);
            plugin.saveConfig();
            player.sendMessage(HeadListener.colorize("&a" + label + " 등록이 제거됐습니다."));
        } catch (NumberFormatException e) {
            player.sendMessage(HeadListener.colorize("&c올바른 번호를 입력하세요."));
        }
    }

    private void sendHelp(Player player) {
        player.sendMessage(HeadListener.colorize("&6=== StarWaves 관리자 명령어 ==="));
        player.sendMessage(HeadListener.colorize("&e/starwavesadv register <발전과제> <기준>  &7- 머리 블록 등록"));
        player.sendMessage(HeadListener.colorize("&e/starwavesadv list / remove [번호]       &7- 머리 목록·제거"));
        player.sendMessage(HeadListener.colorize("&e/starwavesadv registercrime <발전과제> <기준>  &7- 죄명 블록 등록"));
        player.sendMessage(HeadListener.colorize("&e/starwavesadv listcrime / removecrime [번호]  &7- 죄명 목록·제거"));
        player.sendMessage(HeadListener.colorize("&e/starwavesadv registernpc <id> <발전과제> <기준>  &7- NPC 등록"));
        player.sendMessage(HeadListener.colorize("&e/starwavesadv listnpc / removenpc <번호>  &7- NPC 목록·제거"));
        player.sendMessage(HeadListener.colorize("&e/starwavesadv rewardedit  &7- 보상 GUI"));
        player.sendMessage(HeadListener.colorize("&e/starwavesadv reload      &7- 설정 리로드"));
    }

    // ═══════════════════════════════════════════
    // 탭 자동완성
    // ═══════════════════════════════════════════

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return List.of();
        if (!player.hasPermission("starwaves.admin")) return List.of();

        if (args.length == 1) {
            return filter(List.of(
                    "register", "list", "remove",
                    "registercrime", "listcrime", "removecrime",
                    "registernpc", "listnpc", "removenpc",
                    "rewardedit", "reload"), args[0]);
        }

        String sub = args[0].toLowerCase();

        if (sub.equals("register") || sub.equals("registercrime")) {
            if (args.length == 2) return filter(new ArrayList<>(ADV_CRITERIA.keySet()), args[1]);
            if (args.length == 3) return filter(ADV_CRITERIA.getOrDefault(args[1], List.of()), args[2]);
        }

        if (sub.equals("registernpc")) {
            if (args.length == 3) return filter(new ArrayList<>(ADV_CRITERIA.keySet()), args[2]);
            if (args.length == 4) return filter(ADV_CRITERIA.getOrDefault(args[2], List.of()), args[3]);
        }

        if (sub.equals("remove") && args.length == 2)
            return filter(indexList(plugin.getConfig().getMapList("registered_heads").size()), args[1]);
        if (sub.equals("removecrime") && args.length == 2)
            return filter(indexList(plugin.getConfig().getMapList("registered_crime_blocks").size()), args[1]);
        if (sub.equals("removenpc") && args.length == 2)
            return filter(indexList(plugin.getConfig().getMapList("registered_npcs").size()), args[1]);

        return List.of();
    }

    private List<String> indexList(int size) {
        List<String> list = new ArrayList<>();
        for (int i = 1; i <= size; i++) list.add(String.valueOf(i));
        return list;
    }

    private List<String> filter(List<String> options, String input) {
        String lower = input.toLowerCase();
        List<String> result = new ArrayList<>();
        for (String s : options) if (s.toLowerCase().startsWith(lower)) result.add(s);
        return result;
    }
}
