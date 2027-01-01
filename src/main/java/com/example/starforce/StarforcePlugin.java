package com.example.starforce;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class StarforcePlugin extends JavaPlugin implements CommandExecutor, TabCompleter, Listener {

    // ==================== CONSTANTS ====================
    private static final double AXE_ARRIVE_RADIUS_SQ = 2.8 * 2.8;
    private static final long AXE_BOOMERANG_COOLDOWN_MS = 1300L;
    private static final double AXE_BOOMERANG_HIT_DAMAGE = 24.0;
    private static final double AXE_BOOMERANG_RANGE = 75.0;
    private static final int AXE_EMBEDDED_RECALL_TICKS = 48;
    private static final double AXE_FLAME_RADIUS = 9.5;
    private static final double AXE_IMPACT_DAMAGE = 36.0;
    private static final double AXE_IMPACT_RADIUS = 10.5;
    private static final long AXE_MEGA_JUMP_COOLDOWN_MS = 850L;
    private static final double AXE_SLAM_DAMAGE = 48.0;
    private static final double AXE_SLAM_RADIUS = 12.5;
    private static final long AXE_SNEAK_WINDOW_MS = 450L;
    private static final float AXE_SPIN_STEP = 0.45f;
    private static final long BOOTS_SLAM_COOLDOWN_MS = 600L;
    private static final double BOOTS_SLAM_DAMAGE = 26.0;
    private static final double BOOTS_SLAM_MIN_FALL = 5.0;
    private static final double BOOTS_SLAM_RADIUS = 5.0;
    private static final int BOW_BURN_TICKS = 120;
    private static final double BOW_DAMAGE_PER_STAR = 1.4;
    private static final long BOW_DRAW_COOLDOWN_MS = 1000L;
    private static final double BOW_EXPLOSION_EXTRA_DAMAGE = 11.0;
    private static final float BOW_EXPLOSION_POWER = 2.6f;
    private static final double BOW_EXPLOSION_RADIUS = 11.5;
    private static final double BOW_MIN_BASE_DAMAGE = 6.0;
    private static final double CHESTPLATE_TRANSCEND_MAX_HP = 100.0;
    private static final long CHORUS_SNEAK_CANCEL_MS = 10_000L;
    private static final int CRESCENT_WAVE_BURSTS = 2;
    private static final long CRESCENT_WAVE_BURST_DELAY_TICKS = 2L;
    private static final double CRESCENT_WAVE_DAMAGE = 28.0;
    private static final int CRESCENT_WAVE_FAN_COUNT = 5;
    private static final double CRESCENT_WAVE_LIFESTEAL_RATIO = 0.20;
    private static final double CRESCENT_WAVE_SPREAD_DEG = 24.0;
    private static final String ENCHANT_GUI_TITLE = ChatColor.DARK_PURPLE + "마법부여대 - 옵션 재설정";
    private static final double ENDER_PEARL_SHIELD_RADIUS = 2.6;
    private static final double ENDER_PEARL_SONIC_REFLECT_DAMAGE = 12.0;
    private static final String ENHANCE_GUI_TITLE = ChatColor.DARK_GRAY + "모루 - 스타포스 강화";
    private static final int EXTRA_REVIVE_LEVEL_COST = 10;
    private static final long EXTRA_REVIVE_PROMPT_TIMEOUT_TICKS = 600L;
    private static final String FURNACE_GUI_TITLE = ChatColor.DARK_RED + "용광로 - 분해 & 합치기";
    private static final String GUI_GACHA = ChatColor.DARK_PURPLE + "스타포스 가챠";
    private static final String GUI_SCROLL_SHOP = ChatColor.DARK_AQUA + "강화 · 주문서 상점";
    private static final List<String> GIVE_ITEMS = List.of(
            "enchant", "enhance", "echo", "book", "magicbook",
            "spectral_arrow", "ender_pearl", "nether_star", "chorus", "nimbus",
            "webshooter", "timestop", "smoke", "grenade", "stardust", "safeguard",
            "ruined", "mythic_shield"
    );
    private static final double GRENADE_DAMAGE = 42.0;
    private static final float GRENADE_EXPLOSION_POWER = 3.5f;
    private static final double GRENADE_RADIUS = 6.5;
    private static final double GUILLOTINE_HP_THRESHOLD = 10.0;
    private static final List<PotionEffectType> HELMET_BAD_EFFECTS = List.of(
            PotionEffectType.POISON, PotionEffectType.WITHER, PotionEffectType.BLINDNESS,
            PotionEffectType.DARKNESS, PotionEffectType.NAUSEA, PotionEffectType.SLOWNESS,
            PotionEffectType.MINING_FATIGUE, PotionEffectType.WEAKNESS, PotionEffectType.HUNGER
    );
    private static final long INFINITE_JUMP_COOLDOWN_MS = 160L;
    private static final double LINE_EXPAND_CHANCE = 0.25;
    private static final int MAX_ENCHANT_LINES = 5;
    private static final int MAX_STARSSS = 10;
    private static final long NETHER_STAR_COOLDOWN_MS = 60_000L;
    private static final double NETHER_STAR_DAMAGE = 60.0;
    private static final double NETHER_STAR_TRANSCEND_DAMAGE = 120.0;
    private static final double[][] RATES = {
            {0.95, 0.00}, {0.90, 0.00}, {0.85, 0.00}, {0.80, 0.01}, {0.75, 0.01},
            {0.70, 0.02}, {0.60, 0.03}, {0.50, 0.05}, {0.40, 0.08}, {0.30, 0.12}
    };
    private static final int SHIELD_REPAIR_LEVEL_COST = 1;
    private static final long SHIELD_REPAIR_PROMPT_TIMEOUT_TICKS = 600L;
    private static final long SPEAR_GROUND_SLAM_COOLDOWN_MS = 2200L;
    private static final double SPEAR_GROUND_SLAM_DAMAGE = 32.0;
    private static final double SPEAR_GROUND_SLAM_RADIUS = 8.0;
    private static final long SPEAR_LANCE_COOLDOWN_MS = 1800L;
    private static final double SPEAR_LANCE_DAMAGE = 34.0;
    private static final double SPEAR_LANCE_RANGE = 26.0;
    private static final long SPEAR_RIGHT_CLICK_COOLDOWN_MS = 750L;
    private static final double SPEAR_SONIC_DAMAGE = 40.0;
    private static final double SPEAR_SONIC_RADIUS = 7.0;
    private static final double SWORD_LIFESTEAL_RATIO = 0.20;
    private static final double SWORD_TRANSCEND_LIFESTEAL_RATIO = 0.20;
    private static final long SWORD_WAVE_COOLDOWN_MS = 360L;
    private static final double TEN_STAR_SHIELD_REFLECT_RATIO = 0.80;
    private static final long TIMESTOP_DURATION_TICKS = 200;
    private static final double TIMESTOP_RADIUS = 30.0;
    private static final String TRANSCEND_GUI_TITLE = ChatColor.DARK_AQUA + "대장장이 작업대 - 초월석 강화";
    private static final double TRANSCEND_SUCCESS_RATE = 0.05;
    private static final double TRIDENT_LIGHTNING_DAMAGE = 18.0;
    private static final double TRIDENT_LIGHTNING_RADIUS = 7.5;
    private static final long TRIDENT_RIGHT_CLICK_COOLDOWN_MS = 750L;
    private static final double WEB_BASE_RANGE = 180.0;
    private static final int YONDU_MAX_TICKS = 1200;

    // ==================== STATE & KEYS ====================
    private final Map<UUID, ActiveAxeThrow> activeAxeThrows = new ConcurrentHashMap<>();
    private final Map<UUID, RaidSession> activeRaids = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> activeTimeStopTasks = new ConcurrentHashMap<>();
    private final Map<UUID, ActiveVerticalAxe> activeVerticalAxes = new ConcurrentHashMap<>();
    private final Set<UUID> activeWaveMobs = new HashSet<>();
    private final Map<UUID, ActiveWebSwing> activeWebSwings = new ConcurrentHashMap<>();
    private final Map<UUID, ActiveYonduArrow> activeYonduArrows = new ConcurrentHashMap<>();
    private final Set<Location> altarLocations = new HashSet<>();
    private final Map<UUID, ItemStack> altarOfferings = new HashMap<>();
    private final Map<UUID, Long> armorDefDebuffUntilMs = new ConcurrentHashMap<>();
    private final Set<UUID> axeDashPendingRecall = ConcurrentHashMap.newKeySet();
    private final Set<UUID> axeMegaJumpAirborne = ConcurrentHashMap.newKeySet();
    private final Set<UUID> axeMegaJumpShiftLock = ConcurrentHashMap.newKeySet();
    private final Map<UUID, BukkitTask> axeMegaJumpStormTasks = new ConcurrentHashMap<>();
    private final Set<UUID> axeWarpFallImmune = ConcurrentHashMap.newKeySet();
    private final Map<UUID, BukkitTask> chorusSneakCancelTasks = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> chorusStormTasks = new ConcurrentHashMap<>();
    private final Set<UUID> enderPearlShieldActive = ConcurrentHashMap.newKeySet();
    private final Set<UUID> extraReviveArmed = ConcurrentHashMap.newKeySet();
    private final Map<UUID, BukkitTask> extraReviveExpiryTasks = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> extraRevivePromptTokens = new ConcurrentHashMap<>();
    private final Set<UUID> furnaceBowEffectsApplied = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> guillotinePenaltyUntilMs = new ConcurrentHashMap<>();
    private final Set<UUID> helmetEffectsApplied = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> lastAxeMegaJumpTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastAxeSneakTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastAxeThrowTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastBootsSlamTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastNetherStarUseTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastShieldRepairPromptTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSpearGroundSlamMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSpearLanceMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSpearSonicTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSwordWaveTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastTridentLightningTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> lastYonduToggleTick = new ConcurrentHashMap<>();
    private final Set<UUID> lifestealGuard = ConcurrentHashMap.newKeySet();
    private final Set<UUID> mining3x3 = ConcurrentHashMap.newKeySet();
    private final Set<UUID> netherStarBlastImmune = ConcurrentHashMap.newKeySet();
    private final Set<UUID> nimbusActivePlayers = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Float> nimbusPreviousFlySpeed = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> nimbusTasks = new ConcurrentHashMap<>();
    private final Set<UUID> pendingAxeGroundSlam = ConcurrentHashMap.newKeySet();
    private final Set<UUID> pendingBootsGroundSlam = ConcurrentHashMap.newKeySet();
    private final Set<UUID> reflectingShieldDamage = ConcurrentHashMap.newKeySet();
    private final Map<UUID, BukkitTask> shieldRepairExpiryTasks = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> shieldRepairPromptTokens = new ConcurrentHashMap<>();
    private final Map<UUID, Location> timeStopCenters = new ConcurrentHashMap<>();
    private final Map<UUID, Location> verticalAxeLocations = new ConcurrentHashMap<>();

    private NamespacedKey awakenKey;
    private NamespacedKey chorusItemKey;
    private NamespacedKey enchantLinesKey;
    private NamespacedKey gachaItemKey;
    private NamespacedKey guideBookKey;
    private NamespacedKey KEY_NPC_ROLE;
    private NamespacedKey KEY_WAVE_MOB;
    private NamespacedKey magicBookKey;
    private NamespacedKey mythicShieldKey;
    private NamespacedKey nimbusItemKey;
    private NamespacedKey scrollTypeKey;
    private NamespacedKey specialItemKey;
    private NamespacedKey starKey;
    private NamespacedKey throwableTypeKey;
    private NamespacedKey traderNpcKey;
    private NamespacedKey transcendKey;
    private NamespacedKey transcendSigKey;
    private NamespacedKey webShooterKey;

    private StarforceShopSafeZoneListener shopSafeZoneListener;
    private BukkitRunnable waveTask;
    private boolean waveActive = false;
    private int currentWaveStage = 0;
    private Location templeCenter;

    // ==================== LIFECYCLE ====================
    @Override
    public void onEnable() {
        awakenKey = new NamespacedKey(this, "sf_awakened");
        chorusItemKey = new NamespacedKey(this, "sf_chorus_item");
        enchantLinesKey = new NamespacedKey(this, "enchant_lines");
        gachaItemKey = new NamespacedKey(this, "sf_gacha_item");
        guideBookKey = new NamespacedKey(this, "sf_guide_book_received");
        KEY_NPC_ROLE = new NamespacedKey(this, "sf_npc_role");
        KEY_WAVE_MOB = new NamespacedKey(this, "sf_wave_mob");
        magicBookKey = new NamespacedKey(this, "sf_magic_book");
        mythicShieldKey = new NamespacedKey(this, "sf_mythic_shield");
        nimbusItemKey = new NamespacedKey(this, "nimbus_cloud_item");
        scrollTypeKey = new NamespacedKey(this, "scroll_type");
        specialItemKey = new NamespacedKey(this, "sf_item");
        starKey = new NamespacedKey(this, "starforce_level");
        throwableTypeKey = new NamespacedKey(this, "sf_throwable_type");
        traderNpcKey = new NamespacedKey(this, "starforce_trader_npc");
        transcendKey = new NamespacedKey(this, "sf_transcend");
        transcendSigKey = new NamespacedKey(this, "sf_transcend_sig");
        webShooterKey = new NamespacedKey(this, "sf_web_shooter");

        saveDefaultConfig();

        shopSafeZoneListener = new StarforceShopSafeZoneListener(this, traderNpcKey, KEY_NPC_ROLE);
        Bukkit.getPluginManager().registerEvents(shopSafeZoneListener, this);
        Bukkit.getPluginManager().registerEvents(this, this);

        PluginCommand sfCmd = getCommand("sf");
        if (sfCmd != null) {
            sfCmd.setExecutor(this);
            sfCmd.setTabCompleter(this);
        }

        Bukkit.getOnlinePlayers().forEach(this::syncAllPlayerStates);

        Bukkit.getScheduler().runTaskTimer(this, this::tickWebSwings, 1L, 1L);
        Bukkit.getScheduler().runTaskTimer(this, this::tickEnderShield, 1L, 1L);
        Bukkit.getScheduler().runTaskTimer(this, this::tickPlayerEquipmentEffects, 20L, 20L);
    }

    @Override
    public void onDisable() {
        for (UUID id : new ArrayList<>(activeAxeThrows.keySet())) recallAxeThrow(id);
        for (UUID id : new ArrayList<>(activeVerticalAxes.keySet())) recallVerticalAxeAnimated(id, false);
        for (UUID id : new ArrayList<>(activeYonduArrows.keySet())) recallYonduArrow(id);
        axeMegaJumpStormTasks.values().forEach(BukkitTask::cancel);
        axeMegaJumpStormTasks.clear();
        for (UUID id : new ArrayList<>(activeTimeStopTasks.keySet())) stopTimeStop(id, false);
        chorusStormTasks.values().forEach(BukkitTask::cancel);
        chorusSneakCancelTasks.values().forEach(BukkitTask::cancel);
        extraReviveExpiryTasks.values().forEach(BukkitTask::cancel);
        shieldRepairExpiryTasks.values().forEach(BukkitTask::cancel);
        nimbusTasks.values().forEach(BukkitTask::cancel);
        nimbusActivePlayers.clear();
        for (Map.Entry<UUID, Float> entry : nimbusPreviousFlySpeed.entrySet()) {
            Player p = Bukkit.getPlayer(entry.getKey());
            if (p != null && p.isOnline()) p.setFlySpeed(Math.max(-1.0f, Math.min(1.0f, entry.getValue())));
        }
        nimbusPreviousFlySpeed.clear();
        activeRaids.values().forEach(RaidSession::cleanup);
        activeRaids.clear();
        stopWave(true);
    }

    // ==================== COMMANDS ====================
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("플레이어만 사용할 수 있습니다.");
            return true;
        }
        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <" + String.join("|", GIVE_ITEMS) + "> [개수] | /sf awaken | /sf max | /sf setstar <0-10> | /sf transcend [설명] | /sf maxtranscend [설명] | /sf shop | /sf gacha | /sf npc | /sf wave | /sf temple | /sf info");
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "info" -> {
                ItemStack item = player.getInventory().getItemInMainHand();
                int stars = getStars(item);
                int lines = getEnchantLines(item);
                player.sendMessage(ChatColor.AQUA + "현재 스타포스: " + "★".repeat(stars) + "☆".repeat(MAX_STARSSS - stars) + " (" + stars + "/" + MAX_STARSSS + ")");
                player.sendMessage(ChatColor.LIGHT_PURPLE + "현재 인챈트 줄 수: " + lines + "줄 / 최대 " + MAX_ENCHANT_LINES + "줄");
                player.sendMessage(ChatColor.DARK_AQUA + "초월 여부: " + (isTranscended(item) ? "초월 완료" : "미초월"));
                player.sendMessage(ChatColor.LIGHT_PURPLE + "각성 여부: " + (isAwakened(item) ? "완료" : "미각성"));
            }
            case "awaken" -> attemptAwaken(player, player.getInventory().getItemInMainHand());
            case "max" -> {
                ItemStack item = player.getInventory().getItemInMainHand();
                if (!isTargetEquipment(item.getType())) { player.sendMessage(ChatColor.RED + "손에 강화 가능한 장비를 들어주세요."); return true; }
                setStarsAndStats(item, MAX_STARSSS);
                syncAllPlayerStates(player);
                player.sendMessage(ChatColor.GOLD + "손에 든 장비가 " + MAX_STARSSS + "★로 설정되었습니다!");
            }
            case "setstar" -> {
                if (args.length < 2) return true;
                ItemStack item = player.getInventory().getItemInMainHand();
                if (!isTargetEquipment(item.getType())) { player.sendMessage(ChatColor.RED + "손에 강화 가능한 장비를 들어주세요."); return true; }
                int targetStars = Math.max(0, Math.min(MAX_STARSSS, parseInt(args[1], 0)));
                setStarsAndStats(item, targetStars);
                syncAllPlayerStates(player);
                player.sendMessage(ChatColor.GOLD + "스타포스가 " + targetStars + "★로 설정되었습니다!");
            }
            case "transcend" -> attemptTranscend(player, player.getInventory().getHeldItemSlot(), player.getInventory().getItemInMainHand(), joinSignatureArgs(args, 1, ""));
            case "maxtranscend" -> {
                ItemStack item = player.getInventory().getItemInMainHand();
                if (item.getType().isAir() || !isTargetEquipment(item.getType())) { player.sendMessage(ChatColor.RED + "손에 강화/초월할 장비를 들어주세요."); return true; }
                String sig = joinSignatureArgs(args, 1, "");
                setStarsAndStats(item, MAX_STARSSS);
                setTranscended(item, true);
                if (!sig.isBlank()) setTranscendSignature(item, sig);
                refreshLore(item);
                syncAllPlayerStates(player);
                player.getWorld().strikeLightningEffect(player.getLocation());
                player.sendMessage(ChatColor.AQUA + "10★ 초월 완료!");
            }
            case "guide" -> giveGuideBook(player, true);
            case "nimbus", "cloud", "gundoon" -> {
                player.getInventory().addItem(createNimbusCloudItem(1));
                player.sendMessage(ChatColor.AQUA + "[근두운] 다회성 근두운이 지급되었습니다.");
            }
            case "gacha" -> openGachaGUI(player);
            case "shop" -> {
                if (args.length >= 2 && args[1].equalsIgnoreCase("scroll")) openScrollShopGUI(player);
                else if (args.length >= 2 && args[1].equalsIgnoreCase("gacha")) openGachaGUI(player);
                else {
                    Location npcLoc = buildWoodenShop(player);
                    spawnStarforceTrader(npcLoc);
                    spawnShopRoleNpcs(player.getLocation());
                    player.sendMessage(ChatColor.GREEN + "나무 스타포스 대장간 상점과 NPC를 배치했습니다! (반경 25블록 안전구역)");
                }
            }
            case "npc" -> {
                if (args.length >= 2 && args[1].equalsIgnoreCase("remove")) {
                    boolean all = args.length >= 3 && args[2].equalsIgnoreCase("all");
                    double radius = (args.length >= 3 && !all) ? Math.max(1.0, Double.parseDouble(args[2])) : 12.0;
                    int removed = removeStarforceTraders(player, radius, all) + removeNearbyShopNpcs(player.getLocation(), radius);
                    player.sendMessage(ChatColor.YELLOW + "NPC " + removed + "명을 제거했습니다.");
                } else {
                    spawnStarforceTrader(player.getLocation());
                    spawnShopRoleNpcs(player.getLocation());
                    player.sendMessage(ChatColor.GREEN + "NPC를 소환했습니다.");
                }
            }
            case "wave" -> handleWaveCommand(player, args);
            case "temple" -> handleTempleCommand(player, args);
            case "raid" -> handleRaidCommand(player, args);
            case "revive" -> { if (args.length >= 2) confirmExtraRevive(player, args[1].equalsIgnoreCase("yes")); }
            case "repairshield" -> { if (args.length >= 2) confirmShieldRepair(player, args[1].equalsIgnoreCase("yes")); }
            case "give" -> {
                if (args.length < 2) return true;
                int amount = args.length >= 3 ? Math.max(1, Math.min(64, parseInt(args[2], 1))) : 1;
                ItemStack item = createGiveItem(args[1].toLowerCase(Locale.ROOT), amount);
                if (item == null) { player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <" + String.join("|", GIVE_ITEMS) + "> [개수]"); return true; }
                player.getInventory().addItem(item);
                player.sendMessage(ChatColor.GREEN + args[1] + " " + amount + "개를 지급했습니다.");
            }
            default -> player.sendMessage(ChatColor.RED + "알 수 없는 하위 명령어입니다.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!command.getName().equalsIgnoreCase("sf")) return Collections.emptyList();
        if (args.length == 1) {
            return filterPrefix(List.of("give", "awaken", "max", "setstar", "transcend", "maxtranscend", "npc", "shop", "gacha", "info", "revive", "repairshield", "nimbus", "guide", "wave", "temple", "raid"), args[0]);
        }
        if (args.length == 2) {
            return switch (args[0].toLowerCase(Locale.ROOT)) {
                case "give" -> filterPrefix(GIVE_ITEMS, args[1]);
                case "setstar" -> filterPrefix(List.of("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10"), args[1]);
                case "npc" -> filterPrefix(List.of("spawn", "remove"), args[1]);
                case "revive", "repairshield" -> filterPrefix(List.of("yes", "no"), args[1]);
                case "wave" -> filterPrefix(List.of("start", "stop", "status"), args[1]);
                case "temple" -> filterPrefix(List.of("build", "tp"), args[1]);
                case "raid" -> filterPrefix(List.of("start", "stop"), args[1]);
                default -> Collections.emptyList();
            };
        }
        return Collections.emptyList();
    }

    // ==================== DIAMOND GACHA & WILD RESTRICTIONS ====================
    private boolean isGachaItem(ItemStack item) {
        return item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(gachaItemKey, PersistentDataType.BYTE);
    }

    private boolean hasMythicShield(ItemStack item) {
        return item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(mythicShieldKey, PersistentDataType.BYTE);
    }

    private boolean consumeDiamond(Player player, int amount) {
        if (player.getGameMode() == GameMode.CREATIVE) return true;
        int total = 0;
        for (ItemStack it : player.getInventory().getContents()) {
            if (it != null && it.getType() == Material.DIAMOND) total += it.getAmount();
        }
        if (total < amount) return false;
        int rem = amount;
        for (ItemStack it : player.getInventory().getContents()) {
            if (it != null && it.getType() == Material.DIAMOND && rem > 0) {
                int take = Math.min(it.getAmount(), rem);
                it.setAmount(it.getAmount() - take);
                rem -= take;
            }
        }
        player.updateInventory();
        return true;
    }

    private ItemStack rollDiamondGachaItem() {
        int roll = ThreadLocalRandom.current().nextInt(100);
        List<ItemStack> pool = new ArrayList<>();
        if (roll < 45) {
            addTierGear(pool, "IRON", ChatColor.GRAY);
        } else if (roll < 70) {
            addTierGear(pool, "GOLD", ChatColor.AQUA);
            pool.add(tagGachaItem(new ItemStack(Material.BOW), ChatColor.AQUA, "활"));
        } else if (roll < 85) {
            pool.add(createNimbusCloudItem(1));
            pool.add(createWebShooterItem(1));
            pool.add(createChorusFruitItem(1));
            pool.add(createNamedMagicItem(Material.ENDER_PEARL, ChatColor.DARK_PURPLE + "엔더 진주", "방어막/음파 반사", 1, "ender_pearl"));
            pool.add(createNamedMagicItem(Material.NETHER_STAR, ChatColor.GOLD + "네더의 별", "메테오 낙하", 1, "nether_star"));
            pool.add(createThrowableItem("grenade", ChatColor.RED + "수류탄", "범위 폭발", 1));
            pool.add(createThrowableItem("smoke", ChatColor.GRAY + "연막탄", "연막 및 실명", 1));
            pool.add(createTimeStopItem(1));
        } else if (roll < 95) {
            addTierGear(pool, "DIAMOND", ChatColor.RED);
            pool.add(tagGachaItem(new ItemStack(Material.TRIDENT), ChatColor.RED, "삼지창"));
            pool.add(createMythicShield());
            pool.add(tagGachaItem(new ItemStack(Material.SPECTRAL_ARROW, 16), ChatColor.RED, "발광 화살"));
        } else {
            addTierGear(pool, "NETHERITE", ChatColor.GOLD);
            pool.add(tagGachaItem(new ItemStack(Material.TOTEM_OF_UNDYING), ChatColor.GOLD, "불사의 토템"));
        }
        return pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
    }

    private void addTierGear(List<ItemStack> pool, String tier, ChatColor color) {
        String[] suffixes = {"_HELMET", "_CHESTPLATE", "_LEGGINGS", "_BOOTS", "_SWORD", "_PICKAXE", "_AXE"};
        for (String suf : suffixes) {
            Material m = Material.matchMaterial(tier + suf);
            if (m != null) pool.add(tagGachaItem(new ItemStack(m), color, m.name()));
        }
    }

    private ItemStack tagGachaItem(ItemStack item, ChatColor color, String label) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color + label);
            meta.getPersistentDataContainer().set(gachaItemKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createMythicShield() {
        ItemStack shield = new ItemStack(Material.SHIELD);
        ItemMeta meta = shield.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.RED + "반사·수리 방패");
            meta.setLore(List.of(
                    ChatColor.GRAY + "방어/피격 시 상대 공격 반사 + 내구도 수리",
                    ChatColor.GOLD + "10★ 시 쿨타임 제거 · 80% 반사"
            ));
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(gachaItemKey, PersistentDataType.BYTE, (byte) 1);
            pdc.set(mythicShieldKey, PersistentDataType.BYTE, (byte) 1);
            pdc.set(starKey, PersistentDataType.INTEGER, 0);
            shield.setItemMeta(meta);
        }
        return shield;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEnchant(EnchantItemEvent event) {
        if (getConfig().getBoolean("restrict-wild-enchants", false) && !isGachaItem(event.getItem())) {
            event.setCancelled(true);
            event.getEnchanter().sendMessage(ChatColor.RED + "야생에서 얻은 장비는 마법부여가 불가능합니다.");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        if (!getConfig().getBoolean("restrict-wild-enchants", false)) return;
        ItemStack first = event.getInventory().getItem(0);
        ItemStack second = event.getInventory().getItem(1);
        if ((first != null && !first.getType().isAir() && !isGachaItem(first))
                || (second != null && !second.getType().isAir() && !isGachaItem(second) && second.getType() != Material.ENCHANTED_BOOK)) {
            event.setResult(null);
        }
    }

    // ==================== GUI & NPC ====================
    private void spawnShopRoleNpcs(Location base) {
        World w = base.getWorld();
        if (w == null) return;
        Villager gachaNpc = (Villager) w.spawnEntity(base.clone().add(1.5, 0, 0), EntityType.VILLAGER);
        setupRoleVillager(gachaNpc, ChatColor.LIGHT_PURPLE + "가챠 상인", "gacha");
        Villager scrollNpc = (Villager) w.spawnEntity(base.clone().add(-1.5, 0, 0), EntityType.VILLAGER);
        setupRoleVillager(scrollNpc, ChatColor.AQUA + "강화·주문서 상인", "scroll");
    }

    private void setupRoleVillager(Villager v, String name, String role) {
        v.setCustomName(name);
        v.setCustomNameVisible(true);
        v.setAI(false);
        v.setInvulnerable(true);
        v.setSilent(true);
        v.getPersistentDataContainer().set(KEY_NPC_ROLE, PersistentDataType.STRING, role);
    }

    private int removeNearbyShopNpcs(Location center, double radius) {
        int count = 0;
        for (Entity e : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (e instanceof Villager v && v.getPersistentDataContainer().has(KEY_NPC_ROLE, PersistentDataType.STRING)) {
                e.remove();
                count++;
            }
        }
        return count;
    }

    @EventHandler
    public void onRoleNpcInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!(event.getRightClicked() instanceof Villager v)) return;
        String role = v.getPersistentDataContainer().get(KEY_NPC_ROLE, PersistentDataType.STRING);
        if (role == null) return;
        event.setCancelled(true);
        if ("gacha".equals(role)) openGachaGUI(event.getPlayer());
        else if ("scroll".equals(role)) openScrollShopGUI(event.getPlayer());
    }

    private void openGachaGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, GUI_GACHA);
        inv.setItem(13, namedItem(Material.DIAMOND, ChatColor.AQUA + "가챠 1회 뽑기",
                List.of(ChatColor.YELLOW + "비용: 다이아몬드 1개", ChatColor.GRAY + "클릭하여 뽑기")));
        player.openInventory(inv);
    }

    private void openScrollShopGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, GUI_SCROLL_SHOP);
        inv.setItem(10, createScroll("enhance", ChatColor.GOLD + "강화 주문서", "모루에서 스타포스 강화", 1));
        inv.setItem(12, createScroll("enchant", ChatColor.LIGHT_PURPLE + "마법부여 주문서", "마법부여대에서 옵션 재설정", 1));
        inv.setItem(14, createEchoShard(1));
        inv.setItem(16, createSafeguard(1));
        player.openInventory(inv);
    }

    private void openAltarGUI(Player p) {
        Inventory gui = Bukkit.createInventory(null, 27, ChatColor.DARK_PURPLE + "고대 신전 제단 - 단계 선택");
        ItemStack offered = altarOfferings.get(p.getUniqueId());
        ItemStack info = new ItemStack(offered != null ? offered.getType() : Material.BARRIER);
        ItemMeta im = info.getItemMeta();
        if (im != null) {
            im.setDisplayName(offered != null ? ChatColor.GOLD + "등록 장비: " + getItemDisplayName(offered) : ChatColor.RED + "등록 장비 없음");
            info.setItemMeta(im);
        }
        gui.setItem(4, info);
        for (int stage = 1; stage <= 10; stage++) {
            Material icon = (stage <= 5) ? Material.IRON_SWORD : (stage <= 8 ? Material.DIAMOND_SWORD : Material.NETHERITE_SWORD);
            gui.setItem(8 + stage, namedItem(icon, ChatColor.YELLOW + "제 " + stage + " 단계 웨이브", List.of("클릭하여 웨이브 시작")));
        }
        p.openInventory(gui);
    }

    private void openEnchantGui(Player player, ItemStack handItem) {
        Inventory gui = Bukkit.createInventory(null, 27, ENCHANT_GUI_TITLE);
        fillBorder(gui, Material.PURPLE_STAINED_GLASS_PANE);
        int lines = getEnchantLines(handItem);
        gui.setItem(13, handItem.clone());
        gui.setItem(22, namedItem(Material.ENCHANTING_TABLE, ChatColor.LIGHT_PURPLE + "마법부여 실행",
                List.of("현재 줄: " + lines + "/" + MAX_ENCHANT_LINES, "확장 확률: " + (int) (LINE_EXPAND_CHANCE * 100) + "%")));
        player.openInventory(gui);
    }

    private void openEnhanceGui(Player player, ItemStack handItem) {
        Inventory gui = Bukkit.createInventory(null, 27, ENHANCE_GUI_TITLE);
        fillBorder(gui, Material.GRAY_STAINED_GLASS_PANE);
        int stars = getStars(handItem);
        gui.setItem(13, handItem.clone());
        gui.setItem(22, namedItem(Material.ANVIL, ChatColor.GOLD + "스타포스 강화 실행",
                List.of("현재 성급: " + stars + "/" + MAX_STARSSS)));
        player.openInventory(gui);
    }

    private void openFurnaceRecycleGui(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, FURNACE_GUI_TITLE);
        fillBorder(gui, Material.BLACK_STAINED_GLASS_PANE);
        gui.setItem(11, namedItem(Material.IRON_PICKAXE, ChatColor.GOLD + "손에 든 장비 분해", List.of("별가루 지급 (초월 불가)")));
        gui.setItem(15, namedItem(Material.QUARTZ, ChatColor.AQUA + "합치기", List.of("별가루/잔재 9개 → 안정제 1개")));
        gui.setItem(22, namedItem(Material.AMETHYST_CLUSTER, ChatColor.LIGHT_PURPLE + "장비 각성", List.of("10★ + 초월석 1 + 별가루 10")));
        player.openInventory(gui);
    }

    private void openTranscendGui(Player player, ItemStack handItem) {
        Inventory gui = Bukkit.createInventory(null, 27, TRANSCEND_GUI_TITLE);
        fillBorder(gui, Material.CYAN_STAINED_GLASS_PANE);
        gui.setItem(13, handItem.clone());
        gui.setItem(22, namedItem(Material.AMETHYST_SHARD, ChatColor.AQUA + "초월석 강화 실행",
                List.of("성공 확률: " + (TRANSCEND_SUCCESS_RATE * 100.0) + "%")));
        player.openInventory(gui);
    }

    // ==================== INVENTORY CLICK ====================
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();
        int slot = event.getRawSlot();

        if (title.equals(GUI_GACHA)) {
            event.setCancelled(true);
            if (slot == 13) {
                if (!consumeDiamond(player, 1)) {
                    player.sendMessage(ChatColor.RED + "[가챠] 다이아몬드 1개가 필요합니다.");
                    return;
                }
                ItemStack prize = rollDiamondGachaItem();
                player.getInventory().addItem(prize);
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.3f);
                player.sendMessage(ChatColor.GOLD + "[가챠] " + getItemDisplayName(prize) + ChatColor.GOLD + " 획득!");
            }
            return;
        }

        if (title.equals(GUI_SCROLL_SHOP)) {
            event.setCancelled(true);
            ItemStack clicked = event.getCurrentItem();
            if (clicked != null && !clicked.getType().isAir()) {
                player.getInventory().addItem(clicked.clone());
                player.sendMessage(ChatColor.GREEN + "[상점] " + getItemDisplayName(clicked) + " 지급됨.");
            }
            return;
        }

        if (ChatColor.stripColor(title).contains("고대 신전 제단")) {
            event.setCancelled(true);
            if (slot >= 9 && slot <= 18) {
                player.closeInventory();
                startWave(player, player.getLocation(), slot - 8);
            }
            return;
        }

        if (title.equals(FURNACE_GUI_TITLE)) {
            event.setCancelled(true);
            if (slot == 11) {
                ItemStack hand = player.getInventory().getItemInMainHand();
                int yield = getDecompositionStardustYield(hand);
                if (yield < 0 || hand.getType().isAir()) {
                    player.sendMessage(ChatColor.RED + "[용광로] 분해할 수 없는 아이템입니다.");
                    return;
                }
                consumeOne(player, hand);
                player.getInventory().addItem(createStardust(yield));
                player.sendMessage(ChatColor.AQUA + "[용광로] 별가루 " + yield + "개 획득!");
            } else if (slot == 15) {
                if (consumeTaggedAmount(player, "stardust", 9) || consumeTaggedAmount(player, "ruined", 9)) {
                    player.getInventory().addItem(createSafeguard(1));
                    player.sendMessage(ChatColor.GOLD + "[용광로] 강화 안정제 1개 획득!");
                } else {
                    player.sendMessage(ChatColor.RED + "[용광로] 별가루 또는 잔재 9개가 필요합니다.");
                }
            } else if (slot == 22) {
                attemptAwaken(player, player.getInventory().getItemInMainHand());
            }
            return;
        }

        if (title.equals(ENCHANT_GUI_TITLE) || title.equals(ENHANCE_GUI_TITLE) || title.equals(TRANSCEND_GUI_TITLE)) {
            event.setCancelled(true);
            if (slot != 22) return;
            ItemStack handItem = player.getInventory().getItemInMainHand();
            if (!isTargetEquipment(handItem.getType())) { player.closeInventory(); return; }
            if (title.equals(ENCHANT_GUI_TITLE)) {
                if (!consumeScroll(player, "enchant")) { player.sendMessage(ChatColor.RED + "마법부여 주문서가 필요합니다."); return; }
                handleReroll(player, handItem);
                openEnchantGui(player, handItem);
            } else if (title.equals(ENHANCE_GUI_TITLE)) {
                if (!consumeScroll(player, "enhance")) { player.sendMessage(ChatColor.RED + "강화 주문서가 필요합니다."); return; }
                if (handleEnhance(player, handItem)) player.closeInventory();
                else openEnhanceGui(player, player.getInventory().getItemInMainHand());
            } else {
                attemptTranscend(player, player.getInventory().getHeldItemSlot(), handItem, "");
                openTranscendGui(player, player.getInventory().getItemInMainHand());
            }
            syncAllPlayerStates(player);
            return;
        }

        Bukkit.getScheduler().runTask(this, () -> syncAllPlayerStates(player));
    }

    // ==================== INTERACTION, MOVEMENT & COMBAT ====================
    @EventHandler
    public void onPlayerToggleSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) return;
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        BukkitTask chorusCancel = chorusSneakCancelTasks.remove(id);
        if (chorusCancel != null) {
            chorusCancel.cancel();
            BukkitTask storm = chorusStormTasks.remove(id);
            if (storm != null) {
                storm.cancel();
                player.sendMessage(ChatColor.LIGHT_PURPLE + "[천둥의 후렴과] 웅크리기로 폭풍이 취소되었습니다.");
            }
        }
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getType().name().endsWith("_AXE") && getStars(hand) >= MAX_STARSSS) {
            long now = System.currentTimeMillis();
            long last = lastAxeSneakTimeMs.getOrDefault(id, 0L);
            lastAxeSneakTimeMs.put(id, now);
            if (now - last <= AXE_SNEAK_WINDOW_MS && now - lastAxeMegaJumpTimeMs.getOrDefault(id, 0L) >= AXE_MEGA_JUMP_COOLDOWN_MS) {
                triggerAxeMegaJump(player, isTranscended(hand));
            }
        }
    }

    @EventHandler
    public void onAltarInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getClickedBlock() == null) return;
        if (e.getClickedBlock().getType() != Material.RESPAWN_ANCHOR) return;
        if (!altarLocations.contains(e.getClickedBlock().getLocation())) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        ItemStack held = p.getInventory().getItemInMainHand();
        if (!held.getType().isAir() && isTargetEquipment(held.getType())) {
            altarOfferings.put(p.getUniqueId(), held.clone());
        }
        openAltarGUI(p);
    }

    @EventHandler
    public void onBlockInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK && action != Action.RIGHT_CLICK_AIR) return;
        if (event.getHand() != null && event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();
        int currentTick = Bukkit.getCurrentTick();

        ActiveVerticalAxe activeVertAxeTop = activeVerticalAxes.get(playerId);
        if (activeVertAxeTop != null && !axeDashPendingRecall.contains(playerId)) {
            Location axeLocTop = verticalAxeLocations.get(playerId);
            if (axeLocTop == null && activeVertAxeTop.display().isValid()) axeLocTop = activeVertAxeTop.display().getLocation();
            if (axeLocTop != null && player.getWorld().equals(axeLocTop.getWorld())) {
                event.setCancelled(true);
                dashTowardThrownAxe(player, axeLocTop);
                return;
            }
        }

        ItemStack handItem = player.getInventory().getItemInMainHand();
        if (handItem.getType().isAir()) return;
        Block block = event.getClickedBlock();

        if (isNimbusCloudItem(handItem)) { event.setCancelled(true); toggleNimbusCloud(player); return; }
        if (isChorusFruitItem(handItem)) { event.setCancelled(true); activateChorusStorm(player, handItem); return; }
        if (isTimeStopItem(handItem)) { event.setCancelled(true); activateTimeStop(player, handItem); return; }
        String throwType = getThrowableType(handItem);
        if (throwType != null) { event.setCancelled(true); throwBomb(player, handItem, throwType); return; }
        if (block != null && isFurnaceType(block.getType()) && !activeVerticalAxes.containsKey(playerId)) { event.setCancelled(true); openFurnaceRecycleGui(player); return; }
        if (block != null && isTargetEquipment(handItem.getType()) && !activeVerticalAxes.containsKey(playerId)) {
            Material bt = block.getType();
            if (bt == Material.ENCHANTING_TABLE) { event.setCancelled(true); openEnchantGui(player, handItem); return; }
            if (bt == Material.ANVIL || bt == Material.CHIPPED_ANVIL || bt == Material.DAMAGED_ANVIL) {
                event.setCancelled(true);
                if (handItem.getEnchantments().isEmpty()) { player.sendMessage(ChatColor.RED + "먼저 인챈트 후 강화하세요."); return; }
                openEnhanceGui(player, handItem);
                return;
            }
            if (bt == Material.SMITHING_TABLE) { event.setCancelled(true); openTranscendGui(player, handItem); return; }
        }
        if (isWebShooterItem(handItem) || activeWebSwings.containsKey(playerId)) { event.setCancelled(true); toggleOrShootWeb(player, handItem); return; }
        if (handItem.getType() == Material.TOTEM_OF_UNDYING && getStars(handItem) >= MAX_STARSSS) { event.setCancelled(true); armExtraRevivePrompt(player); return; }
        if (handItem.getType() == Material.SHIELD && getStars(handItem) >= MAX_STARSSS) { event.setCancelled(true); armShieldRepairPrompt(player); return; }
        if (handItem.getType() == Material.ENDER_PEARL && getStars(handItem) >= MAX_STARSSS) {
            event.setCancelled(true);
            consumeOne(player, handItem);
            enderPearlShieldActive.add(playerId);
            player.sendMessage(ChatColor.DARK_PURPLE + "[엔더 진주] 방어막 활성화");
            return;
        }
        if (handItem.getType() == Material.NETHER_STAR) {
            event.setCancelled(true);
            long now = System.currentTimeMillis();
            long rem = NETHER_STAR_COOLDOWN_MS - (now - lastNetherStarUseTimeMs.getOrDefault(playerId, 0L));
            if (rem > 0L) { player.sendMessage(ChatColor.RED + "[네더의 별] " + ((rem + 999L) / 1000L) + "초 남음"); return; }
            lastNetherStarUseTimeMs.put(playerId, now);
            RayTraceResult hit = player.getWorld().rayTraceBlocks(player.getEyeLocation(), player.getEyeLocation().getDirection().normalize(), 180.0);
            Location target = hit != null ? hit.getHitPosition().toLocation(player.getWorld()) : player.getLocation().add(player.getLocation().getDirection().multiply(45.0));
            launchScaledMeteor(player, target, getStars(handItem), isTranscended(handItem));
            return;
        }
        Integer lastYonduTick = lastYonduToggleTick.get(playerId);
        if (activeYonduArrows.containsKey(playerId)) {
            event.setCancelled(true);
            if (lastYonduTick == null || lastYonduTick != currentTick) { lastYonduToggleTick.put(playerId, currentTick); recallYonduArrow(playerId); }
            return;
        }
        if (isYonduArrowItem(handItem) || (handItem.getType() == Material.BOW && player.isSneaking())) {
            if (lastYonduTick == null || lastYonduTick != currentTick) {
                event.setCancelled(true);
                lastYonduToggleTick.put(playerId, currentTick);
                launchYonduArrow(player, handItem, player.getInventory().getHeldItemSlot());
                return;
            }
        }
        if (handItem.getType().name().endsWith("_SWORD") && getStars(handItem) >= MAX_STARSSS && isTranscended(handItem)) {
            long now = System.currentTimeMillis();
            if (now - lastSwordWaveTimeMs.getOrDefault(playerId, 0L) >= SWORD_WAVE_COOLDOWN_MS) {
                lastSwordWaveTimeMs.put(playerId, now);
                launchTranscendCrescentBarrage(player);
            }
            return;
        }
        if (handItem.getType().name().endsWith("_AXE") && getStars(handItem) >= MAX_STARSSS) {
            if (!player.isSneaking()) { event.setCancelled(true); launchVerticalAxe(player, handItem, player.getInventory().getHeldItemSlot()); return; }
            if (!activeAxeThrows.containsKey(playerId) && !activeVerticalAxes.containsKey(playerId)) {
                long now = System.currentTimeMillis();
                if (now - lastAxeThrowTimeMs.getOrDefault(playerId, 0L) >= AXE_BOOMERANG_COOLDOWN_MS) {
                    event.setCancelled(true);
                    lastAxeThrowTimeMs.put(playerId, now);
                    launchAxeBoomerang(player, handItem, player.getInventory().getHeldItemSlot());
                }
            }
            return;
        }
        if (handItem.getType() == Material.TRIDENT && getStars(handItem) >= MAX_STARSSS) {
            if (player.isSneaking() || handItem.containsEnchantment(Enchantment.RIPTIDE)) { event.setCancelled(true); launchThorRiptideDash(player); return; }
            long now = System.currentTimeMillis();
            if (now - lastTridentLightningTimeMs.getOrDefault(playerId, 0L) >= TRIDENT_RIGHT_CLICK_COOLDOWN_MS) {
                lastTridentLightningTimeMs.put(playerId, now);
                RayTraceResult hit = player.getWorld().rayTraceBlocks(player.getEyeLocation(), player.getEyeLocation().getDirection(), 64.0);
                triggerTridentLightningArea(player, hit != null ? hit.getHitPosition().toLocation(player.getWorld()) : player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(24.0)));
            }
            return;
        }
        if (isPlainSpear(handItem.getType()) && getStars(handItem) >= MAX_STARSSS) {
            long now = System.currentTimeMillis();
            if (!player.isOnGround() && player.getLocation().getPitch() >= 45.0f && now - lastSpearGroundSlamMs.getOrDefault(playerId, 0L) >= SPEAR_GROUND_SLAM_COOLDOWN_MS) {
                lastSpearGroundSlamMs.put(playerId, now); event.setCancelled(true); triggerSpearGroundSlam(player, isTranscended(handItem)); return;
            }
            if ((player.isSprinting() || player.isSneaking()) && now - lastSpearLanceMs.getOrDefault(playerId, 0L) >= SPEAR_LANCE_COOLDOWN_MS) {
                lastSpearLanceMs.put(playerId, now); event.setCancelled(true); triggerSpearLanceCharge(player, isTranscended(handItem)); return;
            }
            if (now - lastSpearSonicTimeMs.getOrDefault(playerId, 0L) >= SPEAR_RIGHT_CLICK_COOLDOWN_MS) {
                lastSpearSonicTimeMs.put(playerId, now);
                RayTraceResult hit = player.getWorld().rayTraceBlocks(player.getEyeLocation(), player.getEyeLocation().getDirection(), 64.0);
                triggerWardenSonicBoom(player, hit != null ? hit.getHitPosition().toLocation(player.getWorld()) : player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(24.0)));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onWeaponSpecialHit(EntityDamageByEntityEvent event) {
        if (event.isCancelled()) return;
        long now = System.currentTimeMillis();

        if (event.getEntity() instanceof Player defender) {
            UUID defId = defender.getUniqueId();
            if (armorDefDebuffUntilMs.getOrDefault(defId, 0L) > now) event.setDamage(event.getDamage() * 1.35);
            ItemStack off = defender.getInventory().getItemInOffHand();
            if (hasMythicShield(off) && defender.isBlocking() && event.getDamager() instanceof LivingEntity atk) {
                atk.damage(event.getDamage() * 0.5, defender);
            }
            if (defender.isBlocking() && !reflectingShieldDamage.contains(defId) && getEquippedTenStarShield(defender) != null) {
                Entity src = (event.getDamager() instanceof Projectile pr && pr.getShooter() instanceof Entity se) ? se : event.getDamager();
                if (src instanceof LivingEntity living && !living.equals(defender)) {
                    reflectingShieldDamage.add(defId);
                    try { living.damage(event.getDamage() * TEN_STAR_SHIELD_REFLECT_RATIO, defender); }
                    finally { reflectingShieldDamage.remove(defId); }
                }
            }
        }

        Player player = (event.getDamager() instanceof Player p) ? p
                : (event.getDamager() instanceof Projectile pr && pr.getShooter() instanceof Player p) ? p : null;
        if (player == null) return;

        UUID atkId = player.getUniqueId();
        if (guillotinePenaltyUntilMs.getOrDefault(atkId, 0L) > now) event.setDamage(event.getDamage() * 0.5);

        ItemStack weapon = player.getInventory().getItemInMainHand();
        int stars = getStars(weapon);
        boolean awakened = isAwakened(weapon);
        if (awakened && event.getEntity() instanceof LivingEntity) event.setDamage(event.getDamage() * 1.25);
        if (event.getEntity() instanceof LivingEntity target && stars >= MAX_STARSSS && isTranscended(weapon)
                && weapon.getType().name().endsWith("_AXE") && target.getHealth() <= GUILLOTINE_HP_THRESHOLD) {
            target.setHealth(0.0);
            guillotinePenaltyUntilMs.put(atkId, now + 3000L);
        }

        if (weapon.getType().name().endsWith("_SWORD") && stars >= MAX_STARSSS && event.getFinalDamage() > 0.0) {
            double maxHp = getMaxHealthSafe(player);
            if (!lifestealGuard.contains(atkId) && player.getHealth() < maxHp) {
                lifestealGuard.add(atkId);
                try {
                    double ratio = (isTranscended(weapon) ? SWORD_TRANSCEND_LIFESTEAL_RATIO : SWORD_LIFESTEAL_RATIO) + (awakened ? 0.10 : 0.0);
                    player.setHealth(Math.min(maxHp, player.getHealth() + event.getFinalDamage() * ratio));
                } finally { lifestealGuard.remove(atkId); }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onTotemResurrect(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        PlayerInventory inv = player.getInventory();
        boolean maxTotem = (inv.getItemInMainHand().getType() == Material.TOTEM_OF_UNDYING && getStars(inv.getItemInMainHand()) >= MAX_STARSSS)
                || (inv.getItemInOffHand().getType() == Material.TOTEM_OF_UNDYING && getStars(inv.getItemInOffHand()) >= MAX_STARSSS);
        if (!maxTotem) return;
        UUID uuid = player.getUniqueId();
        if (extraReviveArmed.remove(uuid)) {
            extraRevivePromptTokens.remove(uuid);
            event.setCancelled(false);
            player.sendMessage(Component.text("[불토 10★] 추가 부활이 발동되었습니다!", NamedTextColor.AQUA));
            return;
        }
        event.setCancelled(true);
        if (!extraRevivePromptTokens.containsKey(uuid)) armExtraRevivePrompt(player);
    }

    @EventHandler
    public void onFallDamage(EntityDamageEvent event) {
        if (event.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION || event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
            if (event.getEntity() instanceof Player p && netherStarBlastImmune.contains(p.getUniqueId())) {
                event.setCancelled(true);
                return;
            }
        }
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        if (!(event.getEntity() instanceof Player player)) return;
        UUID id = player.getUniqueId();
        if (axeWarpFallImmune.remove(id)) { event.setCancelled(true); return; }
        if (pendingAxeGroundSlam.remove(id)) {
            event.setCancelled(true);
            axeMegaJumpAirborne.remove(id);
            axeMegaJumpShiftLock.remove(id);
            BukkitTask storm = axeMegaJumpStormTasks.remove(id);
            if (storm != null) storm.cancel();
            triggerAxeGroundSlam(player, player.getLocation());
            return;
        }
        if (pendingBootsGroundSlam.remove(id)) {
            event.setCancelled(true);
            triggerBootsSlam(player, player.getLocation());
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        syncAllPlayerStates(p);
        giveGuideBook(p, false);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        stopTimeStop(id, false);
        stopNimbusCloud(id);
        recallAxeThrow(id);
        recallVerticalAxeAnimated(id, false);
        recallYonduArrow(id);
        activeWebSwings.remove(id);
        netherStarBlastImmune.remove(id);
        BukkitTask chorusCancel = chorusSneakCancelTasks.remove(id);
        if (chorusCancel != null) chorusCancel.cancel();
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        if (activeTimeStopTasks.keySet().stream().anyMatch(k -> !k.equals(id) && isInsideTimeStop(k, player.getLocation()))) {
            if (event.getTo() != null && event.getFrom().distanceSquared(event.getTo()) > 1e-6) event.setTo(event.getFrom());
            return;
        }
        if (player.isOnGround()) {
            if (pendingAxeGroundSlam.remove(id)) {
                axeMegaJumpAirborne.remove(id);
                axeMegaJumpShiftLock.remove(id);
                BukkitTask storm = axeMegaJumpStormTasks.remove(id);
                if (storm != null) storm.cancel();
                triggerAxeGroundSlam(player, player.getLocation());
            }
            if (pendingBootsGroundSlam.remove(id)) {
                triggerBootsSlam(player, player.getLocation());
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        tryDropMagicBookFromStone(event.getBlock());
        Player player = event.getPlayer();
        if (player.isSneaking() || player.getGameMode() == GameMode.CREATIVE || mining3x3.contains(player.getUniqueId())) return;
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (!tool.getType().name().endsWith("_PICKAXE") || getStars(tool) < MAX_STARSSS) return;
        BlockFace face = player.getTargetBlockFace(6);
        if (face == null) face = BlockFace.UP;
        Block center = event.getBlock();
        mining3x3.add(player.getUniqueId());
        try {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) continue;
                    Block target = (face == BlockFace.UP || face == BlockFace.DOWN) ? center.getRelative(dx, 0, dy) : center.getRelative(dx, dy, 0);
                    if (!target.getType().isAir() && target.getType().getHardness() >= 0) {
                        tryDropMagicBookFromStone(target);
                        target.breakNaturally(tool);
                    }
                }
            }
        } finally { mining3x3.remove(player.getUniqueId()); }
    }

    // ==================== FULL SKILL IMPLEMENTATIONS ====================
    private void triggerAxeMegaJump(Player player, boolean transcended) {
        UUID id = player.getUniqueId();
        lastAxeMegaJumpTimeMs.put(id, System.currentTimeMillis());
        pendingAxeGroundSlam.add(id);
        axeMegaJumpAirborne.add(id);
        axeMegaJumpShiftLock.add(id);
        player.setVelocity(new Vector(0, transcended ? 2.4 : 1.95, 0));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SHOOT, 1f, 0.7f);
        BukkitTask storm = new BukkitRunnable() {
            int ticks = 0;
            @Override public void run() {
                if (!player.isOnline() || player.isDead() || ticks++ > 120 || !pendingAxeGroundSlam.contains(id)) {
                    cancel();
                    return;
                }
                player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 8, 0.8, 0.2, 0.8, 0.04);
                for (Entity e : player.getWorld().getNearbyEntities(player.getLocation(), AXE_FLAME_RADIUS, 4, AXE_FLAME_RADIUS)) {
                    if (e instanceof LivingEntity le && !e.getUniqueId().equals(id)) le.damage(6.0, player);
                }
            }
        }.runTaskTimer(this, 1L, 3L);
        axeMegaJumpStormTasks.put(id, storm);
    }

    private void triggerAxeGroundSlam(Player player, Location center) {
        World w = center.getWorld();
        if (w == null) return;
        w.spawnParticle(Particle.EXPLOSION, center, 4, 1.5, 0.4, 1.5, 0.1);
        w.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 0.75f);
        for (Entity e : w.getNearbyEntities(center, AXE_SLAM_RADIUS, 5, AXE_SLAM_RADIUS)) {
            if (e instanceof LivingEntity le && !e.getUniqueId().equals(player.getUniqueId())) {
                le.damage(AXE_SLAM_DAMAGE, player);
                le.setVelocity(le.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.4).setY(0.7));
            }
        }
    }

    private void launchAxeBoomerang(Player player, ItemStack axe, int slot) {
        UUID id = player.getUniqueId();
        ItemDisplay display = player.getWorld().spawn(player.getEyeLocation(), ItemDisplay.class, d -> d.setItemStack(axe.clone()));
        Vector dir = player.getLocation().getDirection().normalize();
        Location start = player.getEyeLocation().clone();
        BukkitTask task = new BukkitRunnable() {
            double dist = 0;
            boolean returning = false;
            float yaw = 0f;
            final Set<UUID> hit = new HashSet<>();
            @Override public void run() {
                if (!player.isOnline() || !display.isValid()) { recallAxeThrow(id); cancel(); return; }
                Location cur = display.getLocation();
                if (!returning) {
                    cur.add(dir.clone().multiply(2.2));
                    dist += 2.2;
                    if (dist >= AXE_BOOMERANG_RANGE) { returning = true; hit.clear(); }
                } else {
                    Vector toP = player.getEyeLocation().toVector().subtract(cur.toVector());
                    if (toP.lengthSquared() <= AXE_ARRIVE_RADIUS_SQ) { recallAxeThrow(id); cancel(); return; }
                    cur.add(toP.normalize().multiply(2.6));
                }
                yaw += AXE_SPIN_STEP;
                cur.setYaw(yaw * 57.29578f);
                display.teleport(cur);
                for (Entity e : cur.getWorld().getNearbyEntities(cur, 2.2, 2.2, 2.2)) {
                    if (e instanceof LivingEntity le && !e.getUniqueId().equals(id) && hit.add(le.getUniqueId())) {
                        le.damage(AXE_BOOMERANG_HIT_DAMAGE, player);
                    }
                }
            }
        }.runTaskTimer(this, 1L, 1L);
        activeAxeThrows.put(id, new ActiveAxeThrow(display, task, axe.clone(), slot));
    }

    private void launchVerticalAxe(Player player, ItemStack axe, int slot) {
        UUID id = player.getUniqueId();
        ItemDisplay display = player.getWorld().spawn(player.getEyeLocation(), ItemDisplay.class, d -> d.setItemStack(axe.clone()));
        verticalAxeLocations.put(id, display.getLocation());
        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;
            @Override public void run() {
                if (!player.isOnline() || !display.isValid()) { recallVerticalAxeAnimated(id, false); cancel(); return; }
                Location cur = display.getLocation();
                if (ticks < 16) cur.add(0, 1.35, 0);
                else if (ticks == 16) {
                    RayTraceResult r = player.getWorld().rayTraceBlocks(player.getEyeLocation(), player.getEyeLocation().getDirection(), 60.0);
                    if (r != null) cur = r.getHitPosition().toLocation(player.getWorld()).add(0, 1.0, 0);
                }
                verticalAxeLocations.put(id, cur.clone());
                display.teleport(cur);
                if (++ticks >= AXE_EMBEDDED_RECALL_TICKS) { recallVerticalAxeAnimated(id, true); cancel(); }
            }
        }.runTaskTimer(this, 1L, 1L);
        activeVerticalAxes.put(id, new ActiveVerticalAxe(axe.clone(), slot, display, task));
    }

    private void dashTowardThrownAxe(Player player, Location loc) {
        UUID id = player.getUniqueId();
        axeWarpFallImmune.add(id);
        Location dest = loc.clone();
        dest.setYaw(player.getLocation().getYaw());
        dest.setPitch(player.getLocation().getPitch());
        player.teleport(dest);
        for (Entity e : dest.getWorld().getNearbyEntities(dest, AXE_IMPACT_RADIUS, 4, AXE_IMPACT_RADIUS)) {
            if (e instanceof LivingEntity le && !e.getUniqueId().equals(id)) le.damage(AXE_IMPACT_DAMAGE, player);
        }
        recallVerticalAxeAnimated(id, true);
    }

    private void recallAxeThrow(UUID id) {
        ActiveAxeThrow a = activeAxeThrows.remove(id);
        if (a != null) { a.task().cancel(); a.display().remove(); }
    }

    private void recallVerticalAxeAnimated(UUID id, boolean returnItem) {
        verticalAxeLocations.remove(id);
        ActiveVerticalAxe a = activeVerticalAxes.remove(id);
        if (a != null) {
            a.task().cancel();
            a.display().remove();
            if (returnItem && Bukkit.getPlayer(id) != null) Bukkit.getPlayer(id).getInventory().addItem(a.item());
        }
    }

    private void launchYonduArrow(Player player, ItemStack bow, int slot) {
        UUID id = player.getUniqueId();
        ItemDisplay display = player.getWorld().spawn(player.getEyeLocation(), ItemDisplay.class, d -> d.setItemStack(new ItemStack(Material.SPECTRAL_ARROW)));
        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;
            @Override public void run() {
                if (!player.isOnline() || !display.isValid() || ticks++ >= YONDU_MAX_TICKS) { recallYonduArrow(id); cancel(); return; }
                Location cur = display.getLocation();
                LivingEntity target = cur.getWorld().getNearbyEntities(cur, 18, 12, 18).stream()
                        .filter(e -> e instanceof LivingEntity && !e.getUniqueId().equals(id))
                        .map(e -> (LivingEntity) e).min(Comparator.comparingDouble(e -> e.getLocation().distanceSquared(cur))).orElse(null);
                Vector dir = (target != null) ? target.getEyeLocation().toVector().subtract(cur.toVector()).normalize() : player.getLocation().getDirection().normalize();
                cur.add(dir.multiply(1.8));
                display.teleport(cur);
                cur.getWorld().spawnParticle(Particle.END_ROD, cur, 2, 0.05, 0.05, 0.05, 0.01);
                if (target != null && target.getLocation().distanceSquared(cur) <= 3.0) {
                    target.damage(18.0, player);
                    cur.getWorld().spawnParticle(Particle.FLASH, target.getLocation(), 1);
                }
            }
        }.runTaskTimer(this, 1L, 1L);
        activeYonduArrows.put(id, new ActiveYonduArrow(bow.clone(), slot, display, task));
    }

    private void recallYonduArrow(UUID id) {
        ActiveYonduArrow a = activeYonduArrows.remove(id);
        if (a != null) { a.task().cancel(); a.display().remove(); }
    }

    private void launchTranscendCrescentBarrage(Player player) {
        for (int b = 0; b < CRESCENT_WAVE_BURSTS; b++) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (!player.isOnline()) return;
                Vector baseDir = player.getLocation().getDirection().setY(0).normalize();
                for (int i = 0; i < CRESCENT_WAVE_FAN_COUNT; i++) {
                    double offset = -CRESCENT_WAVE_SPREAD_DEG + (2 * CRESCENT_WAVE_SPREAD_DEG / Math.max(1, CRESCENT_WAVE_FAN_COUNT - 1)) * i;
                    Vector dir = rotateY(baseDir, Math.toRadians(offset));
                    Location loc = player.getEyeLocation().add(dir.clone().multiply(3.0));
                    loc.getWorld().spawnParticle(Particle.SWEEP_ATTACK, loc, 3, 0.4, 0.2, 0.4, 0.05);
                    for (Entity e : loc.getWorld().getNearbyEntities(loc, 3.2, 2.5, 3.2)) {
                        if (e instanceof LivingEntity le && !e.getUniqueId().equals(player.getUniqueId())) {
                            le.damage(CRESCENT_WAVE_DAMAGE, player);
                            double maxHp = getMaxHealthSafe(player);
                            player.setHealth(Math.min(maxHp, player.getHealth() + CRESCENT_WAVE_DAMAGE * CRESCENT_WAVE_LIFESTEAL_RATIO));
                        }
                    }
                }
            }, b * CRESCENT_WAVE_BURST_DELAY_TICKS);
        }
    }

    private Vector rotateY(Vector v, double rad) {
        double cos = Math.cos(rad), sin = Math.sin(rad);
        return new Vector(v.getX() * cos - v.getZ() * sin, v.getY(), v.getX() * sin + v.getZ() * cos);
    }

    private void activateChorusStorm(Player p, ItemStack item) {
        consumeOne(p, item);
        UUID id = p.getUniqueId();
        BukkitTask prevCancel = chorusSneakCancelTasks.remove(id);
        if (prevCancel != null) prevCancel.cancel();
        BukkitTask task = new BukkitRunnable() {
            int count = 0;
            @Override public void run() {
                if (!p.isOnline() || count++ >= 8) {
                    chorusSneakCancelTasks.remove(id);
                    cancel();
                    return;
                }
                Location target = p.getLocation().add(ThreadLocalRandom.current().nextDouble(-10, 10), 0, ThreadLocalRandom.current().nextDouble(-10, 10));
                target.getWorld().strikeLightningEffect(target);
                for (Entity e : target.getWorld().getNearbyEntities(target, 4, 4, 4)) {
                    if (e instanceof LivingEntity le && !e.getUniqueId().equals(id)) le.damage(14.0, p);
                }
            }
        }.runTaskTimer(this, 0L, 10L);
        chorusStormTasks.put(id, task);
        long cancelTicks = Math.max(20L, CHORUS_SNEAK_CANCEL_MS / 50L);
        chorusSneakCancelTasks.put(id, Bukkit.getScheduler().runTaskLater(this, () -> chorusSneakCancelTasks.remove(id), cancelTicks));
    }

    private void activateTimeStop(Player p, ItemStack item) {
        if (activeTimeStopTasks.containsKey(p.getUniqueId())) return;
        consumeOne(p, item);
        UUID id = p.getUniqueId();
        timeStopCenters.put(id, p.getLocation().clone());
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, () -> {
            Location c = timeStopCenters.get(id);
            if (c == null || c.getWorld() == null) return;
            c.getWorld().spawnParticle(Particle.REVERSE_PORTAL, c, 25, TIMESTOP_RADIUS * 0.4, 2, TIMESTOP_RADIUS * 0.4, 0.01);
            for (Entity e : c.getWorld().getNearbyEntities(c, TIMESTOP_RADIUS, TIMESTOP_RADIUS, TIMESTOP_RADIUS)) {
                if (e instanceof Mob mob) { mob.setAI(false); mob.setVelocity(new Vector(0, 0, 0)); }
            }
        }, 0L, 10L);
        activeTimeStopTasks.put(id, task);
        Bukkit.getScheduler().runTaskLater(this, () -> stopTimeStop(id, true), TIMESTOP_DURATION_TICKS);
    }

    private void stopTimeStop(UUID id, boolean msg) {
        BukkitTask t = activeTimeStopTasks.remove(id);
        if (t != null) t.cancel();
        Location c = timeStopCenters.remove(id);
        if (c != null && c.getWorld() != null) {
            for (Entity e : c.getWorld().getNearbyEntities(c, TIMESTOP_RADIUS, TIMESTOP_RADIUS, TIMESTOP_RADIUS)) {
                if (e instanceof Mob mob) mob.setAI(true);
            }
        }
        if (msg && Bukkit.getPlayer(id) != null) Bukkit.getPlayer(id).sendMessage(ChatColor.GRAY + "[타임스톱] 해제");
    }

    private void throwBomb(Player p, ItemStack item, String type) {
        consumeOne(p, item);
        Snowball sb = p.launchProjectile(Snowball.class, p.getEyeLocation().getDirection().multiply(1.85));
        sb.getPersistentDataContainer().set(throwableTypeKey, PersistentDataType.STRING, type);
        new BukkitRunnable() {
            int ticks = 0;
            @Override public void run() {
                if (!sb.isValid() || sb.isDead() || ticks++ > 80) {
                    Location loc = sb.getLocation();
                    if ("grenade".equals(type)) {
                        loc.getWorld().createExplosion(loc, GRENADE_EXPLOSION_POWER, false, true, p);
                        for (Entity e : loc.getWorld().getNearbyEntities(loc, GRENADE_RADIUS, GRENADE_RADIUS, GRENADE_RADIUS)) {
                            if (e instanceof LivingEntity le && !e.getUniqueId().equals(p.getUniqueId())) le.damage(GRENADE_DAMAGE, p);
                        }
                    } else {
                        loc.getWorld().spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, loc, 80, 3.5, 1.5, 3.5, 0.02);
                        for (Entity e : loc.getWorld().getNearbyEntities(loc, 5, 3, 5)) {
                            if (e instanceof LivingEntity le && !e.getUniqueId().equals(p.getUniqueId())) {
                                le.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 0));
                            }
                        }
                    }
                    sb.remove();
                    cancel();
                }
            }
        }.runTaskTimer(this, 1L, 1L);
    }

    private void toggleNimbusCloud(Player p) {
        UUID id = p.getUniqueId();
        if (nimbusActivePlayers.remove(id)) stopNimbusCloud(id);
        else {
            nimbusPreviousFlySpeed.putIfAbsent(id, p.getFlySpeed());
            nimbusActivePlayers.add(id);
            p.setAllowFlight(true);
            p.setFlying(true);
            p.setFlySpeed(0.22f);
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, () -> {
                if (!p.isOnline() || !nimbusActivePlayers.contains(id)) return;
                p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation().clone().add(0, -0.2, 0), 5, 0.4, 0.05, 0.4, 0.01);
            }, 0L, 4L);
            nimbusTasks.put(id, task);
        }
    }

    private void stopNimbusCloud(UUID id) {
        nimbusActivePlayers.remove(id);
        BukkitTask t = nimbusTasks.remove(id);
        if (t != null) t.cancel();
        Player p = Bukkit.getPlayer(id);
        if (p != null) {
            p.setFlying(false);
            p.setFlySpeed(nimbusPreviousFlySpeed.getOrDefault(id, 0.1f));
        }
    }

    private void toggleOrShootWeb(Player p, ItemStack item) {
        UUID id = p.getUniqueId();
        if (activeWebSwings.remove(id) != null) {
            p.setVelocity(p.getLocation().getDirection().multiply(1.35).setY(0.65));
            axeWarpFallImmune.add(id);
            return;
        }
        RayTraceResult hit = p.getWorld().rayTraceBlocks(p.getEyeLocation(), p.getEyeLocation().getDirection(), WEB_BASE_RANGE);
        if (hit != null) {
            activeWebSwings.put(id, new ActiveWebSwing(hit.getHitPosition().toLocation(p.getWorld()), 120));
            p.sendMessage(ChatColor.WHITE + "[웹슈터] 앵커 고정 (재우클릭으로 발사)");
        }
    }

    private void tickWebSwings() {
        activeWebSwings.entrySet().removeIf(e -> {
            Player p = Bukkit.getPlayer(e.getKey());
            if (p == null || !p.isOnline() || e.getValue().ticksLeft() <= 0) return true;
            Vector pull = e.getValue().anchor().toVector().subtract(p.getLocation().toVector());
            if (pull.lengthSquared() > 9.0) p.setVelocity(p.getVelocity().add(pull.normalize().multiply(0.18)));
            e.setValue(new ActiveWebSwing(e.getValue().anchor(), e.getValue().ticksLeft() - 1));
            return false;
        });
    }

    private void tickEnderShield() {
        enderPearlShieldActive.forEach(id -> {
            Player p = Bukkit.getPlayer(id);
            if (p == null) return;
            p.getWorld().spawnParticle(Particle.PORTAL, p.getLocation().add(0, 1, 0), 6, ENDER_PEARL_SHIELD_RADIUS * 0.4, 0.5, ENDER_PEARL_SHIELD_RADIUS * 0.4, 0.02);
            for (Entity e : p.getWorld().getNearbyEntities(p.getLocation(), ENDER_PEARL_SHIELD_RADIUS, 2.2, ENDER_PEARL_SHIELD_RADIUS)) {
                if (e instanceof Projectile pr && !id.equals(pr.getShooter() instanceof Entity se ? se.getUniqueId() : null)) {
                    if (pr.getShooter() instanceof LivingEntity src) src.damage(ENDER_PEARL_SONIC_REFLECT_DAMAGE, p);
                    pr.remove();
                }
            }
        });
    }

    private void tickPlayerEquipmentEffects() { Bukkit.getOnlinePlayers().forEach(this::syncAllPlayerStates); }

    private void triggerSpearLanceCharge(Player player, boolean transcended) {
        UUID playerId = player.getUniqueId();
        World world = player.getWorld();
        Location start = player.getLocation().clone();
        Vector dir = player.getLocation().getDirection().setY(0);
        if (dir.lengthSquared() < 1e-4) dir = new Vector(0, 0, 1);
        dir.normalize();
        double range = transcended ? SPEAR_LANCE_RANGE + 6.0 : SPEAR_LANCE_RANGE;
        double damage = transcended ? SPEAR_LANCE_DAMAGE * 1.3 : SPEAR_LANCE_DAMAGE;
        axeWarpFallImmune.add(playerId);
        Set<UUID> hit = new HashSet<>();
        Location lastSafe = start.clone();
        for (int i = 1; i <= (int) Math.ceil(range * 2); i++) {
            Location probe = start.clone().add(dir.clone().multiply(i * 0.5));
            if (!probe.getBlock().isPassable() || !probe.clone().add(0, 1, 0).getBlock().isPassable()) break;
            lastSafe = probe;
            for (Entity e : world.getNearbyEntities(probe.clone().add(0, 1, 0), 1.9, 1.8, 1.9)) {
                if (e instanceof LivingEntity target && !e.getUniqueId().equals(playerId) && hit.add(target.getUniqueId())) {
                    target.damage(damage, player);
                    target.setVelocity(dir.clone().multiply(1.35).setY(0.35));
                }
            }
        }
        lastSafe.setYaw(player.getLocation().getYaw());
        lastSafe.setPitch(player.getLocation().getPitch());
        player.teleport(lastSafe);
    }

    private void triggerSpearGroundSlam(Player player, boolean transcended) {
        double dmg = transcended ? SPEAR_GROUND_SLAM_DAMAGE * 1.3 : SPEAR_GROUND_SLAM_DAMAGE;
        player.getWorld().spawnParticle(Particle.SONIC_BOOM, player.getLocation(), 5);
        for (Entity e : player.getWorld().getNearbyEntities(player.getLocation(), SPEAR_GROUND_SLAM_RADIUS, 4, SPEAR_GROUND_SLAM_RADIUS)) {
            if (e instanceof LivingEntity le && !e.getUniqueId().equals(player.getUniqueId())) le.damage(dmg, player);
        }
    }

    private void triggerWardenSonicBoom(Player player, Location c) {
        c.getWorld().spawnParticle(Particle.SONIC_BOOM, c, 4);
        for (Entity e : c.getWorld().getNearbyEntities(c, SPEAR_SONIC_RADIUS, 4, SPEAR_SONIC_RADIUS)) {
            if (e instanceof LivingEntity le && !e.getUniqueId().equals(player.getUniqueId())) le.damage(SPEAR_SONIC_DAMAGE, player);
        }
    }

    private void launchThorRiptideDash(Player p) {
        axeWarpFallImmune.add(p.getUniqueId());
        p.setVelocity(p.getLocation().getDirection().multiply(2.4).setY(0.55));
    }

    private void triggerTridentLightningArea(Player p, Location c) {
        c.getWorld().strikeLightningEffect(c);
        for (Entity e : c.getWorld().getNearbyEntities(c, TRIDENT_LIGHTNING_RADIUS, 4, TRIDENT_LIGHTNING_RADIUS)) {
            if (e instanceof LivingEntity le && !e.getUniqueId().equals(p.getUniqueId())) le.damage(TRIDENT_LIGHTNING_DAMAGE, p);
        }
    }

    private void triggerBootsSlam(Player p, Location c) {
        if (System.currentTimeMillis() - lastBootsSlamTimeMs.getOrDefault(p.getUniqueId(), 0L) < BOOTS_SLAM_COOLDOWN_MS) return;
        lastBootsSlamTimeMs.put(p.getUniqueId(), System.currentTimeMillis());
        c.getWorld().strikeLightningEffect(c);
        for (Entity e : c.getWorld().getNearbyEntities(c, BOOTS_SLAM_RADIUS, 3, BOOTS_SLAM_RADIUS)) {
            if (e instanceof LivingEntity le && !e.getUniqueId().equals(p.getUniqueId())) le.damage(BOOTS_SLAM_DAMAGE, p);
        }
    }

    private void launchScaledMeteor(Player caster, Location target, int stars, boolean trans) {
        UUID casterId = caster.getUniqueId();
        netherStarBlastImmune.add(casterId);
        try {
            caster.getWorld().createExplosion(target, trans ? 12f : 5f, true, true, caster);
            double dmg = (trans ? NETHER_STAR_TRANSCEND_DAMAGE : NETHER_STAR_DAMAGE) + stars * 2.0;
            for (Entity e : caster.getWorld().getNearbyEntities(target, 12, 12, 12)) {
                if (e instanceof LivingEntity le && !le.getUniqueId().equals(casterId)) le.damage(dmg, caster);
            }
        } finally {
            Bukkit.getScheduler().runTaskLater(this, () -> netherStarBlastImmune.remove(casterId), 2L);
        }
    }

    // ==================== AWAKENING, WAVE, TEMPLE, RAID & HELPERS ====================
    private boolean isAwakened(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta() || awakenKey == null) return false;
        Byte val = item.getItemMeta().getPersistentDataContainer().get(awakenKey, PersistentDataType.BYTE);
        return val != null && val == (byte) 1;
    }

    private void setAwakened(ItemStack item, boolean awakened) {
        if (item == null || item.getType().isAir() || awakenKey == null) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        if (awakened) meta.getPersistentDataContainer().set(awakenKey, PersistentDataType.BYTE, (byte) 1);
        else meta.getPersistentDataContainer().remove(awakenKey);
        item.setItemMeta(meta);
    }

    private boolean attemptAwaken(Player player, ItemStack target) {
        if (target == null || target.getType().isAir() || !isTargetEquipment(target.getType())) { player.sendMessage(ChatColor.RED + "손에 각성할 장비를 들어주세요."); return false; }
        if (getStars(target) < MAX_STARSSS) { player.sendMessage(ChatColor.RED + "10★ 장비만 각성 가능합니다."); return false; }
        if (isAwakened(target)) { player.sendMessage(ChatColor.YELLOW + "이미 각성된 장비입니다."); return false; }
        if (!consumeScroll(player, "echo") || !consumeStardust(player, 10)) { player.sendMessage(ChatColor.RED + "초월석 1개와 별가루 10개가 필요합니다."); return false; }
        setAwakened(target, true);
        player.updateInventory();
        player.sendMessage(ChatColor.LIGHT_PURPLE + "장비가 각성했습니다!");
        return true;
    }

    private void consumeOne(Player player, ItemStack item) {
        if (player.getGameMode() == GameMode.CREATIVE) return;
        if (item.getAmount() <= 1) player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        else item.setAmount(item.getAmount() - 1);
        player.updateInventory();
    }

    private void consumeOne(Player player, ItemStack item, EquipmentSlot slot) {
        if (player.getGameMode() == GameMode.CREATIVE || item == null) return;
        if (slot == EquipmentSlot.OFF_HAND) {
            if (item.getAmount() <= 1) player.getInventory().setItemInOffHand(new ItemStack(Material.AIR));
            else item.setAmount(item.getAmount() - 1);
            player.updateInventory();
            return;
        }
        consumeOne(player, item);
    }

    private void syncAllPlayerStates(Player p) {
        syncChestplateMaxHealth(p);
        syncJumpFlightPermission(p);
        syncHelmetNightVision(p);
        syncFurnaceAndBowInfiniteEffects(p);
        clearShieldCooldownIfMax(p);
    }

    private boolean isInsideTimeStop(UUID casterId, Location loc) {
        Location c = timeStopCenters.get(casterId);
        return c != null && c.getWorld() != null && c.getWorld().equals(loc.getWorld()) && loc.distanceSquared(c) <= TIMESTOP_RADIUS * TIMESTOP_RADIUS;
    }

    private Attribute attr(String key) { return Registry.ATTRIBUTE.get(NamespacedKey.minecraft(key)); }

    private void handleTempleCommand(Player player, String[] args) {
        if (args.length >= 2 && args[1].equalsIgnoreCase("tp") && templeCenter != null) {
            player.teleport(templeCenter.clone().add(0, 1, 0));
            return;
        }
        templeCenter = player.getLocation().getBlock().getLocation();
        altarLocations.add(templeCenter.clone());
        templeCenter.getBlock().setType(Material.RESPAWN_ANCHOR);
        player.sendMessage(ChatColor.GOLD + "고대 신전 제단이 생성되었습니다.");
    }

    private void handleRaidCommand(Player player, String[] args) {
        if (args.length >= 2 && args[1].equalsIgnoreCase("stop")) {
            RaidSession s = activeRaids.remove(player.getUniqueId());
            if (s != null) s.cleanup();
            return;
        }
        RaidSession s = new RaidSession(player.getUniqueId(), player.getLocation().clone());
        activeRaids.put(player.getUniqueId(), s);
        s.runWave(1);
    }

    private void handleWaveCommand(Player p, String[] args) {
        if (args.length < 2) { p.sendMessage(ChatColor.YELLOW + "/sf wave <start [1~10]|stop|status>"); return; }
        switch (args[1].toLowerCase(Locale.ROOT)) {
            case "start" -> startWave(p, p.getLocation(), args.length >= 3 ? Math.max(1, Math.min(10, parseInt(args[2], 1))) : 1);
            case "stop" -> stopWave(true);
            case "status" -> p.sendMessage(ChatColor.GOLD + "웨이브: " + waveActive + " | 단계: " + currentWaveStage);
        }
    }

    private void startWave(Player owner, Location center, int stage) {
        if (waveActive) return;
        waveActive = true;
        currentWaveStage = stage;
        activeWaveMobs.clear();
        World w = center.getWorld();
        if (w == null) return;
        for (int i = 0; i < 3 + stage * 2; i++) {
            double ang = (2 * Math.PI / (3 + stage * 2)) * i;
            LivingEntity mob = (LivingEntity) w.spawnEntity(center.clone().add(Math.cos(ang) * 5, 0.5, Math.sin(ang) * 5), EntityType.ZOMBIE);
            mob.getPersistentDataContainer().set(KEY_WAVE_MOB, PersistentDataType.BYTE, (byte) 1);
            activeWaveMobs.add(mob.getUniqueId());
        }
        waveTask = new BukkitRunnable() {
            @Override public void run() {
                activeWaveMobs.removeIf(id -> Bukkit.getEntity(id) == null || Bukkit.getEntity(id).isDead());
                if (activeWaveMobs.isEmpty()) {
                    waveActive = false;
                    owner.getInventory().addItem(createStardust(stage * 3));
                    owner.sendMessage(ChatColor.GOLD + "[웨이브 클리어] " + stage + "단계 보상 지급!");
                    cancel();
                }
            }
        };
        waveTask.runTaskTimer(this, 40L, 40L);
    }

    private void stopWave(boolean clear) {
        waveActive = false;
        if (waveTask != null) waveTask.cancel();
        if (clear) activeWaveMobs.forEach(id -> { Entity e = Bukkit.getEntity(id); if (e != null) e.remove(); });
        activeWaveMobs.clear();
    }

    private ItemStack createGiveItem(String key, int amount) {
        return switch (key) {
            case "enchant" -> createScroll("enchant", ChatColor.LIGHT_PURPLE + "마법부여 주문서", "옵션 재설정", amount);
            case "enhance" -> createScroll("enhance", ChatColor.GOLD + "강화 주문서", "스타포스 강화", amount);
            case "echo" -> createEchoShard(amount);
            case "book", "magicbook" -> createMagicBookItem(amount);
            case "spectral_arrow" -> new ItemStack(Material.SPECTRAL_ARROW, amount);
            case "ender_pearl" -> createNamedMagicItem(Material.ENDER_PEARL, ChatColor.DARK_PURPLE + "엔더 진주", "방어막/음파 반사", amount, "ender_pearl");
            case "nether_star" -> createNamedMagicItem(Material.NETHER_STAR, ChatColor.GOLD + "네더의 별", "메테오 낙하", amount, "nether_star");
            case "chorus" -> createChorusFruitItem(amount);
            case "nimbus" -> createNimbusCloudItem(amount);
            case "webshooter" -> createWebShooterItem(amount);
            case "timestop" -> createTimeStopItem(amount);
            case "smoke" -> createThrowableItem("smoke", ChatColor.GRAY + "연막탄", "연막 및 실명", amount);
            case "grenade" -> createThrowableItem("grenade", ChatColor.RED + "수류탄", "범위 폭발", amount);
            case "stardust" -> createStardust(amount);
            case "safeguard" -> createSafeguard(amount);
            case "ruined" -> createRuinedItem(amount);
            case "mythic_shield" -> createMythicShield();
            default -> null;
        };
    }

    private ItemStack namedItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) { meta.setDisplayName(name); meta.setLore(lore); item.setItemMeta(meta); }
        return item;
    }

    private ItemStack createScroll(String type, String name, String loreText, int amount) {
        ItemStack item = new ItemStack(Material.PAPER, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(List.of(ChatColor.GRAY + loreText));
            meta.getPersistentDataContainer().set(scrollTypeKey, PersistentDataType.STRING, type);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createEchoShard(int amount) { return createScroll("echo", ChatColor.AQUA + "초월석", "초월 재료", amount); }
    private ItemStack createStardust(int amount) { return createScroll("stardust", ChatColor.AQUA + "별가루", "분해 부산물", amount); }
    private ItemStack createSafeguard(int amount) { return createScroll("safeguard", ChatColor.GOLD + "강화 안정제", "합성 재료", amount); }
    private ItemStack createRuinedItem(int amount) { return createScroll("ruined", ChatColor.DARK_RED + "파괴된 잔재", "잔재", amount); }

    private ItemStack createMagicBookItem(int amount) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK, amount);
        ItemMeta meta = book.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.LIGHT_PURPLE + "각성 마법서");
            meta.getPersistentDataContainer().set(magicBookKey, PersistentDataType.BYTE, (byte) 1);
            book.setItemMeta(meta);
        }
        return book;
    }

    private ItemStack createNamedMagicItem(Material mat, String name, String loreLine, int amount, String pdcKey) {
        ItemStack item = new ItemStack(mat, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(List.of(ChatColor.GRAY + loreLine));
            meta.getPersistentDataContainer().set(specialItemKey, PersistentDataType.STRING, pdcKey);
            if (mat == Material.NETHER_STAR) meta.setMaxStackSize(64);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createChorusFruitItem(int amount) {
        ItemStack item = createNamedMagicItem(Material.CHORUS_FRUIT, ChatColor.LIGHT_PURPLE + "천둥의 후렴과", "번개 폭풍", amount, "chorus");
        ItemMeta meta = item.getItemMeta();
        if (meta != null) { meta.getPersistentDataContainer().set(chorusItemKey, PersistentDataType.BYTE, (byte) 1); item.setItemMeta(meta); }
        return item;
    }

    private ItemStack createNimbusCloudItem(int amount) {
        ItemStack item = createNamedMagicItem(Material.WHITE_WOOL, ChatColor.AQUA + "근두운 (다회성)", "우클릭 탑승/회수", amount, "nimbus");
        ItemMeta meta = item.getItemMeta();
        if (meta != null) { meta.getPersistentDataContainer().set(nimbusItemKey, PersistentDataType.BYTE, (byte) 1); item.setItemMeta(meta); }
        return item;
    }

    private ItemStack createWebShooterItem(int amount) {
        ItemStack item = createNamedMagicItem(Material.COBWEB, ChatColor.WHITE + "스파이더 웹슈터", "스윙/당기기", amount, "webshooter");
        ItemMeta meta = item.getItemMeta();
        if (meta != null) { meta.getPersistentDataContainer().set(webShooterKey, PersistentDataType.BYTE, (byte) 1); item.setItemMeta(meta); }
        return item;
    }

    private ItemStack createTimeStopItem(int amount) { return createNamedMagicItem(Material.CLOCK, ChatColor.AQUA + "타임스톱 마법서", "10초 정지", amount, "timestop"); }

    private ItemStack createThrowableItem(String type, String name, String desc, int amount) {
        ItemStack item = createNamedMagicItem(Material.SNOWBALL, name, desc, amount, type);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) { meta.getPersistentDataContainer().set(throwableTypeKey, PersistentDataType.STRING, type); item.setItemMeta(meta); }
        return item;
    }

    private void giveGuideBook(Player player, boolean force) {
        if (!force && player.getPersistentDataContainer().has(guideBookKey)) return;
        player.getPersistentDataContainer().set(guideBookKey, PersistentDataType.BYTE, (byte) 1);
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) book.getItemMeta();
        if (meta != null) {
            meta.setTitle("스타포스 가이드북");
            meta.setAuthor("Starforce");
            meta.addPage("§6§l[스타포스 가이드]\n§0/sf shop, /sf gacha, /sf max, /sf transcend");
            book.setItemMeta(meta);
        }
        player.getInventory().addItem(book);
    }

    private int getStars(ItemStack item) { return (item == null || !item.hasItemMeta()) ? 0 : item.getItemMeta().getPersistentDataContainer().getOrDefault(starKey, PersistentDataType.INTEGER, 0); }
    private int getEnchantLines(ItemStack item) { return (item == null || !item.hasItemMeta()) ? 1 : item.getItemMeta().getPersistentDataContainer().getOrDefault(enchantLinesKey, PersistentDataType.INTEGER, 1); }
    private boolean isTranscended(ItemStack item) { return item != null && item.hasItemMeta() && Byte.valueOf((byte) 1).equals(item.getItemMeta().getPersistentDataContainer().get(transcendKey, PersistentDataType.BYTE)); }
    private void setTranscended(ItemStack item, boolean v) { if (item != null && item.getItemMeta() != null) { ItemMeta m = item.getItemMeta(); m.getPersistentDataContainer().set(transcendKey, PersistentDataType.BYTE, (byte) (v ? 1 : 0)); item.setItemMeta(m); } }
    private void setTranscendSignature(ItemStack item, String s) { if (item != null && item.getItemMeta() != null) { ItemMeta m = item.getItemMeta(); m.getPersistentDataContainer().set(transcendSigKey, PersistentDataType.STRING, s); item.setItemMeta(m); } }
    private void refreshLore(ItemStack item) { setStarsAndStats(item, getStars(item)); }
    private void setStarsAndStats(ItemStack item, int stars) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(starKey, PersistentDataType.INTEGER, stars);
        meta.setLore(List.of(ChatColor.GOLD + "스타포스: " + stars + "★" + (isTranscended(item) ? ChatColor.LIGHT_PURPLE + " [초월]" : "")));
        item.setItemMeta(meta);
    }
    private boolean isTargetEquipment(Material type) {
        String n = type.name();
        return n.endsWith("_SWORD") || n.endsWith("_AXE") || n.endsWith("_PICKAXE") || n.endsWith("_HELMET")
                || n.endsWith("_CHESTPLATE") || n.endsWith("_LEGGINGS") || n.endsWith("_BOOTS")
                || type == Material.BOW || type == Material.TRIDENT || type == Material.SHIELD
                || type == Material.TOTEM_OF_UNDYING || type == Material.COBWEB || isFurnaceType(type) || isPlainSpear(type);
    }
    private boolean isFurnaceType(Material t) { return t == Material.FURNACE || t == Material.BLAST_FURNACE || t == Material.SMOKER; }
    private boolean isPlainSpear(Material t) { return t.name().endsWith("_SPEAR") || t.name().equals("SPEAR"); }
    private boolean isNimbusCloudItem(ItemStack item) { return item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(nimbusItemKey, PersistentDataType.BYTE); }
    private boolean isChorusFruitItem(ItemStack item) { return item != null && item.getType() == Material.CHORUS_FRUIT && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(chorusItemKey, PersistentDataType.BYTE); }
    private boolean isTimeStopItem(ItemStack item) { return item != null && item.hasItemMeta() && "timestop".equals(item.getItemMeta().getPersistentDataContainer().get(specialItemKey, PersistentDataType.STRING)); }
    private boolean isWebShooterItem(ItemStack item) { return item != null && item.getType() == Material.COBWEB && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(webShooterKey, PersistentDataType.BYTE); }
    private boolean isYonduArrowItem(ItemStack item) { return item != null && (item.getType() == Material.SPECTRAL_ARROW || (item.hasItemMeta() && "spectral_arrow".equals(item.getItemMeta().getPersistentDataContainer().get(specialItemKey, PersistentDataType.STRING)))); }
    private String getThrowableType(ItemStack item) { return (item == null || !item.hasItemMeta()) ? null : item.getItemMeta().getPersistentDataContainer().get(throwableTypeKey, PersistentDataType.STRING); }
    private String getItemDisplayName(ItemStack item) { return (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) ? item.getItemMeta().getDisplayName() : item.getType().name(); }
    private double getMaxHealthSafe(Player p) { Attribute a = attr("max_health"); return (a != null && p.getAttribute(a) != null) ? p.getAttribute(a).getValue() : 20.0; }
    private ItemStack getEquippedTenStarShield(Player p) {
        if (p.getInventory().getItemInMainHand().getType() == Material.SHIELD && getStars(p.getInventory().getItemInMainHand()) >= MAX_STARSSS) return p.getInventory().getItemInMainHand();
        if (p.getInventory().getItemInOffHand().getType() == Material.SHIELD && getStars(p.getInventory().getItemInOffHand()) >= MAX_STARSSS) return p.getInventory().getItemInOffHand();
        return null;
    }
    private int getDecompositionStardustYield(ItemStack item) { return isTranscended(item) ? -1 : Math.max(1, getStars(item)); }
    private boolean consumeScroll(Player p, String type) { return consumeTaggedAmount(p, type, 1); }
    private boolean consumeStardust(Player p, int amt) { return consumeTaggedAmount(p, "stardust", amt); }
    private boolean consumeTaggedAmount(Player p, String tag, int need) {
        int total = 0;
        for (ItemStack it : p.getInventory().getContents()) {
            if (it != null && it.hasItemMeta() && tag.equals(it.getItemMeta().getPersistentDataContainer().get(scrollTypeKey, PersistentDataType.STRING))) total += it.getAmount();
        }
        if (total < need) return false;
        int rem = need;
        for (ItemStack it : p.getInventory().getContents()) {
            if (it != null && it.hasItemMeta() && tag.equals(it.getItemMeta().getPersistentDataContainer().get(scrollTypeKey, PersistentDataType.STRING)) && rem > 0) {
                int take = Math.min(it.getAmount(), rem);
                it.setAmount(it.getAmount() - take);
                rem -= take;
            }
        }
        return true;
    }
    private void handleReroll(Player p, ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        int lines = getEnchantLines(item);
        if (lines < MAX_ENCHANT_LINES && ThreadLocalRandom.current().nextDouble() < LINE_EXPAND_CHANCE) lines++;
        meta.getPersistentDataContainer().set(enchantLinesKey, PersistentDataType.INTEGER, lines);
        item.setItemMeta(meta);
        p.sendMessage(ChatColor.LIGHT_PURPLE + "[마법부여] 옵션 재설정 (" + lines + "줄)");
    }
    private boolean handleEnhance(Player p, ItemStack item) {
        int cur = getStars(item);
        if (cur >= MAX_STARSSS) return false;
        double[] rate = RATES[Math.min(RATES.length - 1, cur)];
        double r = ThreadLocalRandom.current().nextDouble();
        if (r < rate[0]) { setStarsAndStats(item, cur + 1); p.sendMessage(ChatColor.GREEN + "강화 성공: " + (cur + 1) + "★"); return false; }
        if (r < rate[0] + rate[1]) { p.getInventory().setItemInMainHand(new ItemStack(Material.AIR)); p.sendMessage(ChatColor.RED + "장비 파괴!"); return true; }
        setStarsAndStats(item, Math.max(0, cur - 1)); p.sendMessage(ChatColor.YELLOW + "강화 실패"); return false;
    }
    private void attemptTranscend(Player p, int slot, ItemStack target, String sig) {
        if (!consumeScroll(p, "echo")) { p.sendMessage(ChatColor.RED + "초월석이 필요합니다."); return; }
        if (ThreadLocalRandom.current().nextDouble() <= TRANSCEND_SUCCESS_RATE) {
            setTranscended(target, true);
            if (!sig.isBlank()) setTranscendSignature(target, sig);
            refreshLore(target);
            p.getInventory().setItem(slot, target);
            p.sendMessage(ChatColor.AQUA + "초월 성공!");
        } else p.sendMessage(ChatColor.GOLD + "초월 실패");
    }
    private void fillBorder(Inventory gui, Material pane) {
        ItemStack glass = namedItem(pane, " ", List.of());
        for (int i = 0; i < gui.getSize(); i++) gui.setItem(i, glass);
    }
    private List<String> filterPrefix(List<String> list, String prefix) {
        String low = prefix.toLowerCase(Locale.ROOT);
        return list.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(low)).toList();
    }
    private String joinSignatureArgs(String[] args, int idx, String fallback) { return args.length <= idx ? fallback : String.join(" ", Arrays.copyOfRange(args, idx, args.length)).trim(); }
    private int parseInt(String s, int def) { try { return Integer.parseInt(s); } catch (Exception e) { return def; } }

    private void syncChestplateMaxHealth(Player p) {
        Attribute a = attr("max_health");
        if (a == null || p.getAttribute(a) == null) return;
        ItemStack c = p.getInventory().getChestplate();
        p.getAttribute(a).setBaseValue((c != null && c.getType().name().endsWith("_CHESTPLATE") && isTranscended(c)) ? CHESTPLATE_TRANSCEND_MAX_HP : 20.0);
    }
    private void syncJumpFlightPermission(Player p) {
        if (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR) return;
        ItemStack legs = p.getInventory().getLeggings();
        boolean allow = nimbusActivePlayers.contains(p.getUniqueId()) || (legs != null && legs.getType().name().endsWith("_LEGGINGS") && getStars(legs) >= MAX_STARSSS);
        p.setAllowFlight(allow);
    }
    private void syncHelmetNightVision(Player p) {
        ItemStack h = p.getInventory().getHelmet();
        if (h != null && h.getType().name().endsWith("_HELMET") && getStars(h) >= MAX_STARSSS) {
            p.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
            for (PotionEffectType bad : HELMET_BAD_EFFECTS) p.removePotionEffect(bad);
            helmetEffectsApplied.add(p.getUniqueId());
        } else if (helmetEffectsApplied.remove(p.getUniqueId())) p.removePotionEffect(PotionEffectType.NIGHT_VISION);
    }
    private void syncFurnaceAndBowInfiniteEffects(Player p) {
        boolean f = Arrays.stream(p.getInventory().getContents()).anyMatch(it -> it != null && isFurnaceType(it.getType()) && getStars(it) >= MAX_STARSSS);
        if (f) { p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, PotionEffect.INFINITE_DURATION, 0, false, false, false)); furnaceBowEffectsApplied.add(p.getUniqueId()); }
        else if (furnaceBowEffectsApplied.remove(p.getUniqueId())) p.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);
    }
    private void clearShieldCooldownIfMax(Player p) { if (getEquippedTenStarShield(p) != null) p.setCooldown(Material.SHIELD, 0); }

    private void armExtraRevivePrompt(Player p) {
        UUID id = p.getUniqueId();
        UUID token = UUID.randomUUID();
        extraRevivePromptTokens.put(id, token);
        p.sendMessage(Component.text("[불토 10★] ", NamedTextColor.GOLD)
                .append(Component.text("[수락]", NamedTextColor.GREEN, TextDecoration.BOLD).clickEvent(ClickEvent.runCommand("/sf revive yes")))
                .append(Component.text(" "))
                .append(Component.text("[거절]", NamedTextColor.RED, TextDecoration.BOLD).clickEvent(ClickEvent.runCommand("/sf revive no"))));
        BukkitTask t = Bukkit.getScheduler().runTaskLater(this, () -> extraRevivePromptTokens.remove(id, token), EXTRA_REVIVE_PROMPT_TIMEOUT_TICKS);
        extraReviveExpiryTasks.put(id, t);
    }
    private void confirmExtraRevive(Player p, boolean accept) {
        if (extraRevivePromptTokens.remove(p.getUniqueId()) == null) return;
        if (accept && p.getLevel() >= EXTRA_REVIVE_LEVEL_COST) { p.setLevel(p.getLevel() - EXTRA_REVIVE_LEVEL_COST); extraReviveArmed.add(p.getUniqueId()); }
    }
    private void armShieldRepairPrompt(Player p) {
        UUID id = p.getUniqueId();
        UUID token = UUID.randomUUID();
        shieldRepairPromptTokens.put(id, token);
        lastShieldRepairPromptTimeMs.put(id, System.currentTimeMillis());
        p.sendMessage(Component.text("[방패 10★] 전체 수리: ", NamedTextColor.GOLD)
                .append(Component.text("[수락]", NamedTextColor.GREEN).clickEvent(ClickEvent.runCommand("/sf repairshield yes"))));
        BukkitTask t = Bukkit.getScheduler().runTaskLater(this, () -> shieldRepairPromptTokens.remove(id, token), SHIELD_REPAIR_PROMPT_TIMEOUT_TICKS);
        shieldRepairExpiryTasks.put(id, t);
    }
    private void confirmShieldRepair(Player p, boolean accept) {
        if (shieldRepairPromptTokens.remove(p.getUniqueId()) == null || !accept || p.getLevel() < SHIELD_REPAIR_LEVEL_COST) return;
        p.setLevel(p.getLevel() - SHIELD_REPAIR_LEVEL_COST);
        for (ItemStack it : p.getInventory().getContents()) {
            if (it != null && it.getItemMeta() instanceof Damageable d) { d.setDamage(0); it.setItemMeta(d); }
        }
    }

    private void tryDropMagicBookFromStone(Block b) { if (b != null && b.getType().name().contains("STONE") && ThreadLocalRandom.current().nextDouble() < 0.00001) b.getWorld().dropItemNaturally(b.getLocation().add(0.5, 0.5, 0.5), createMagicBookItem(1)); }
    private Location buildWoodenShop(Player p) { return p.getLocation().clone().add(2, 0, 2); }
    private void spawnStarforceTrader(Location loc) {
        Villager v = (Villager) loc.getWorld().spawnEntity(loc, EntityType.VILLAGER);
        v.setCustomName(ChatColor.GOLD + "스타포스 대장장이");
        v.setCustomNameVisible(true);
        v.setAI(false);
        v.setInvulnerable(true);
        v.getPersistentDataContainer().set(traderNpcKey, PersistentDataType.BYTE, (byte) 1);
    }
    private int removeStarforceTraders(Player p, double r, boolean all) {
        int c = 0;
        for (World w : all ? Bukkit.getWorlds() : List.of(p.getWorld())) {
            for (Villager v : w.getEntitiesByClass(Villager.class)) {
                if (v.getPersistentDataContainer().has(traderNpcKey, PersistentDataType.BYTE) && (all || v.getLocation().distanceSquared(p.getLocation()) <= r * r)) { v.remove(); c++; }
            }
        }
        return c;
    }

    private int removeStarforceTradersTyped(Player p, double r, boolean all) {
        int c = 0;
        for (World w : all ? Bukkit.getWorlds() : List.of(p.getWorld())) {
            for (Villager v : w.getEntitiesByClass(Villager.class)) {
                if (v.getPersistentDataContainer().has(traderNpcKey, PersistentDataType.BYTE) && (all || v.getLocation().distanceSquared(p.getLocation()) <= r * r)) { v.remove(); c++; }
            }
        }
        return c;
    }

    private record ActiveAxeThrow(ItemDisplay display, BukkitTask task, ItemStack snapshot, int slot) {}
    private record ActiveVerticalAxe(ItemStack item, int slot, ItemDisplay display, BukkitTask task) {}
    private record ActiveWebSwing(Location anchor, int ticksLeft) {}
    private record ActiveYonduArrow(ItemStack bow, int slot, ItemDisplay display, BukkitTask task) {}

    private class RaidSession {
        private final UUID owner;
        private final Location center;
        private final List<LivingEntity> spawned = new ArrayList<>();
        private int wave = 0;
        RaidSession(UUID owner, Location center) { this.owner = owner; this.center = center; }
        void runWave(int w) {
            this.wave = w;
            if (w > 3) { activeRaids.remove(owner); return; }
            for (int i = 0; i < 3 + w * 2; i++) {
                LivingEntity m = (LivingEntity) center.getWorld().spawnEntity(center.clone().add(randomOffset(), 0, randomOffset()), EntityType.VINDICATOR);
                spawned.add(m);
            }
        }
        private double randomOffset() { return ThreadLocalRandom.current().nextDouble(-4, 4); }
        void cleanup() { spawned.forEach(Entity::remove); spawned.clear(); }
    }

    public static class StarforceShopSafeZoneListener implements Listener {
        public static final double SAFE_ZONE_RADIUS = 25.0;
        private final JavaPlugin plugin;
        private final NamespacedKey traderKey;
        private final NamespacedKey roleKey;

        public StarforceShopSafeZoneListener(JavaPlugin plugin, NamespacedKey traderKey, NamespacedKey roleKey) {
            this.plugin = plugin;
            this.traderKey = traderKey;
            this.roleKey = roleKey;
        }

        public boolean isInShopSafeZone(Location loc) {
            if (loc == null || loc.getWorld() == null) return false;
            for (Villager v : loc.getWorld().getEntitiesByClass(Villager.class)) {
                if ((v.getPersistentDataContainer().has(traderKey, PersistentDataType.BYTE) || v.getPersistentDataContainer().has(roleKey, PersistentDataType.STRING))
                        && v.getLocation().distanceSquared(loc) <= SAFE_ZONE_RADIUS * SAFE_ZONE_RADIUS) return true;
            }
            return false;
        }

        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
        public void onCombatInSafeZone(EntityDamageByEntityEvent event) {
            Entity victim = event.getEntity();
            Entity attacker = event.getDamager();
            Location vLoc = victim != null ? victim.getLocation() : null;
            Location aLoc = attacker != null ? attacker.getLocation() : null;
            if (isInShopSafeZone(vLoc) || isInShopSafeZone(aLoc)) {
                event.setCancelled(true);
            }
        }

        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
        public void onCombatInSafeZoneNullSafe(EntityDamageByEntityEvent event) {
            Entity victim = event.getEntity();
            Entity attacker = event.getDamager();
            Location vLoc = victim != null ? victim.getLocation() : null;
            Location aLoc = attacker != null ? attacker.getLocation() : null;
            if (isInShopSafeZone(vLoc) || isInShopSafeZone(aLoc)) {
                event.setCancelled(true);
            }
        }

        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
        public void onCreatureSpawnInSafeZone(CreatureSpawnEvent event) {
            if (!(event.getEntity() instanceof Player) && event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.CUSTOM && isInShopSafeZone(event.getLocation())) {
                event.setCancelled(true);
            }
        }
    }
}
