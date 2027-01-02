package com.example.starforce;

import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.entity.Firework;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Husk;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.Trident;
import org.bukkit.entity.Villager;
import org.bukkit.entity.Witch;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.entity.Zombie;
import org.bukkit.event.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLevelChangeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRiptideEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class StarforcePlugin extends JavaPlugin implements CommandExecutor, TabCompleter, Listener {

    // ==================== FIELDS ====================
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
    private static final int BOW_EXTRA_ARROW_COUNT = 12;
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
    private static final List<String> GIVE_ITEMS = List.of(
            "enchant", "enhance", "echo", "book", "magicbook",
            "spectral_arrow", "ender_pearl", "nether_star", "chorus", "nimbus", "webshooter",
            "timestop", "smoke", "grenade", "stardust", "safeguard", "ruined", "mythic_shield", "sure_enhance", "sure_transcend", "gacha_box"
    );
    private static final double GRENADE_DAMAGE = 42.0;
    private static final float GRENADE_EXPLOSION_POWER = 3.5f;
    private static final double GRENADE_RADIUS = 6.5;
    private static final double GUILLOTINE_HP_THRESHOLD = 10.0;
    private static final List<PotionEffectType> HELMET_BAD_EFFECTS = List.of(
            PotionEffectType.POISON,
            PotionEffectType.WITHER,
            PotionEffectType.BLINDNESS,
            PotionEffectType.DARKNESS,
            PotionEffectType.NAUSEA,
            PotionEffectType.SLOWNESS,
            PotionEffectType.MINING_FATIGUE,
            PotionEffectType.WEAKNESS,
            PotionEffectType.HUNGER
    );
    private static final boolean INCLUDE_CURSED_ENCHANTS = false;
    private static final long INFINITE_JUMP_COOLDOWN_MS = 160L;
    private final NamespacedKey KEY_CUSTOM_ITEM = new NamespacedKey(this, "custom_item");
    private NamespacedKey KEY_MOB_ROLE;
    private NamespacedKey KEY_NPC_TYPE;
    private final NamespacedKey KEY_STAR = new NamespacedKey(this, "star_level");
    private final NamespacedKey KEY_STARDUST = new NamespacedKey(this, "stardust");
    // PDC Keys
    private NamespacedKey KEY_STARFORCE;
    private final NamespacedKey KEY_TOTEM_ID = new NamespacedKey(this, "totem_id");
    private final NamespacedKey KEY_TRANSCEND = new NamespacedKey(this, "transcend_level");
    private NamespacedKey KEY_TRANSCENDED;
    private NamespacedKey KEY_WAVE_MOB;
    private final NamespacedKey KEY_WEAPON_TYPE = new NamespacedKey(this, "weapon_type");
    private NamespacedKey awakenKey;
    private static final double LINE_EXPAND_CHANCE = 0.25;
    private static final int MAX_ENCHANT_LINES = 5;
    private static final int MAX_STAR = 25;
    private static final int MAX_STARSSS = 10;
    private static final int MAX_TRANSCEND = 10;
    private static final long NETHER_STAR_COOLDOWN_MS = 60_000L;
    private static final double NETHER_STAR_DAMAGE = 60.0;
    private static final double NETHER_STAR_TRANSCEND_DAMAGE = 120.0;
    private static final double[][] RATES = {
            {0.95, 0.00},
            {0.90, 0.00},
            {0.85, 0.00},
            {0.80, 0.01},
            {0.75, 0.01},
            {0.70, 0.02},
            {0.60, 0.03},
            {0.50, 0.05},
            {0.40, 0.08},
            {0.30, 0.12}
    };
    private static final int SAFE_ZONE_RADIUS = 25;
    private static final int SHIELD_REPAIR_LEVEL_COST = 1;
    private static final long SHIELD_REPAIR_PROMPT_COOLDOWN_MS = 120_000L;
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
    private static final double SPEAR_SUCCESS_MULTIPLIER = 0.65;
    private static final double SWORD_LIFESTEAL_RATIO = 0.20;
    private static final double SWORD_TRANSCEND_LIFESTEAL_RATIO = 0.20;
    private static final long SWORD_WAVE_COOLDOWN_MS = 360L;
    private static final double TEN_STAR_SHIELD_REFLECT_RATIO = 0.80;
    private static final long TIMESTOP_COOLDOWN_MS = 300_000L; // 5분
    private static final int TIMESTOP_DURATION_TICKS = 200; // 10초
    private static final double TIMESTOP_RADIUS = 30.0;
    private static final List<String> TOTEM_IDS = List.of(
            "wind", "leap", "haste", "aqua", "lantern", "abundance",
            "ward", "recovery", "weapon1", "armor1", "range1",
            "absorption", "execution", "purification", "attraction",
            "aegis", "mirror", "phoenix", "null", "bankruptcy", "blindness", "guillotine"
    );
    private static final String TRANSCEND_GUI_TITLE = ChatColor.DARK_AQUA + "대장장이 작업대 - 초월석 강화";
    private static final double TRANSCEND_SUCCESS_RATE = 0.05;
    private static final double TRIDENT_CHAIN_DAMAGE = 7.0;
    private static final double TRIDENT_CHAIN_DEFAULT_RANGE = 45.0;
    private static final double TRIDENT_CHAIN_FINALE_DAMAGE = 18.0;
    private static final double TRIDENT_CHAIN_HIT_RADIUS = 1.8;
    private static final double TRIDENT_CHAIN_STEP = 2.5;
    private static final double TRIDENT_FLIGHT_DAMAGE = 9.0;
    private static final double TRIDENT_FLIGHT_RADIUS = 1.6;
    private static final double TRIDENT_LIGHTNING_DAMAGE = 18.0;
    private static final double TRIDENT_LIGHTNING_RADIUS = 7.5;
    private static final long TRIDENT_RIGHT_CLICK_COOLDOWN_MS = 750L;
    private static final long TRIDENT_RIPTIDE_DASH_COOLDOWN_MS = 900L;
    private static final double WAVE_NULL_RADIUS = 20.0;
    private static final double WEB_BASE_RANGE = 180.0;
    private static final long WEB_COOLDOWN_MS = 350L;
    private static final int YONDU_MAX_TICKS = 1200;
    private static final String YONDU_SOUND_KEY = "starforce:yondu_whistle";
    private final Map<UUID, ActiveAxeThrow> activeAxeThrows = new ConcurrentHashMap<>();
    private final Map<UUID, RaidSession> activeRaids = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> activeTimeStopTasks = new ConcurrentHashMap<>();
    private final Map<UUID, ActiveVerticalAxe> activeVerticalAxes = new ConcurrentHashMap<>();
    private final Set<UUID> activeWaveMobs = new HashSet<>();
    private final Map<UUID, ActiveWebSwing> activeWebSwings = new ConcurrentHashMap<>();
    private final Map<UUID, ActiveYonduArrow> activeYonduArrows = new ConcurrentHashMap<>();
    // Wave & Temple State
    private final Set<Location> altarLocations = new HashSet<>();
    private final Map<UUID, ItemStack> altarOfferings = new HashMap<>();
    private final Map<UUID, Long> armorDefDebuffUntilMs = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> axeArriveWatchTasks = new ConcurrentHashMap<>();
    private final Set<UUID> axeDashPendingRecall = ConcurrentHashMap.newKeySet();
    private final Set<UUID> axeMegaJumpAirborne = ConcurrentHashMap.newKeySet();
    private final Set<UUID> axeMegaJumpShiftLock = ConcurrentHashMap.newKeySet();
    private final Map<UUID, BukkitTask> axeMegaJumpStormTasks = new ConcurrentHashMap<>();
    private final Set<UUID> axeWarpFallImmune = ConcurrentHashMap.newKeySet();
    private final Set<UUID> bootAlwaysSlamFallImmune = ConcurrentHashMap.newKeySet();
    private NamespacedKey chorusItemKey;
    private final Map<UUID, BukkitTask> chorusSneakCancelTasks = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> chorusStormTasks = new ConcurrentHashMap<>();
    private NamespacedKey consumableEmpoweredKey;
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();
    private int currentWaveStage = 0;
    private final Set<UUID> empoweredEnderShieldPlayers = ConcurrentHashMap.newKeySet();
    private final Set<UUID> empoweredNimbusPlayers = ConcurrentHashMap.newKeySet();
    private NamespacedKey enchantLinesKey;
    private final Set<UUID> enderPearlShieldActive = ConcurrentHashMap.newKeySet();
    private NamespacedKey explosiveArrowKey;
    private final Set<UUID> extraReviveArmed = ConcurrentHashMap.newKeySet();
    private final Set<UUID> extraReviveConfirming = ConcurrentHashMap.newKeySet();
    private final Map<UUID, BukkitTask> extraReviveExpiryTasks = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> extraRevivePromptTokens = new ConcurrentHashMap<>();
    private final Set<UUID> furnaceBowEffectsApplied = ConcurrentHashMap.newKeySet();
    private NamespacedKey guideBookKey;
    private final Set<UUID> guillotineGuard = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> guillotinePenaltyUntilMs = new ConcurrentHashMap<>();
    private final Set<UUID> helmetEffectsApplied = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> lastAxeMegaJumpTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastAxeSneakTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastAxeThrowTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastBootsSlamTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastBowInstantFireMs = new ConcurrentHashMap<>();
    private final Map<UUID, Double> lastFallDistance = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastInfiniteJumpTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastNetherStarUseTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastShieldRepairPromptTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSpearGroundSlamMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSpearLanceMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSpearSonicTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSwordWaveMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSwordWaveTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastTimeStopUseMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastTridentEquipBoltMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastTridentLightningTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastTridentRiptideDashMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastWebShotMs = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> lastYonduToggleTick = new ConcurrentHashMap<>();
    private final Set<UUID> lifestealGuard = ConcurrentHashMap.newKeySet();
    private NamespacedKey magicBookKey;
    private final Set<UUID> mining3x3 = ConcurrentHashMap.newKeySet();
    private final Set<UUID> mirrorGuard = ConcurrentHashMap.newKeySet();
    private final Set<UUID> netherStarBlastImmune = ConcurrentHashMap.newKeySet();
    private final Set<UUID> nimbusActivePlayers = ConcurrentHashMap.newKeySet();
    private final Set<UUID> nimbusFallImmune = ConcurrentHashMap.newKeySet();
    private NamespacedKey nimbusItemKey;
    private final Map<UUID, Float> nimbusPreviousFlySpeed = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> nimbusTasks = new ConcurrentHashMap<>();
    private final Set<UUID> pendingAxeGroundSlam = ConcurrentHashMap.newKeySet();
    private final Set<UUID> pendingBootsGroundSlam = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> phoenixCooldownUntilMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> phoenixReviveUntilMs = new ConcurrentHashMap<>();
    private final Random random = new Random();
    private final Set<UUID> reflectingShieldDamage = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Location> safeZones = new ConcurrentHashMap<>();
    private NamespacedKey scrollTypeKey;
    private final Set<UUID> shieldRepairConfirming = ConcurrentHashMap.newKeySet();
    private final Map<UUID, BukkitTask> shieldRepairExpiryTasks = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> shieldRepairPromptTokens = new ConcurrentHashMap<>();
    private StarforceShopSafeZoneListener shopSafeZoneListener;
    private final Set<UUID> spearEffectGuard = ConcurrentHashMap.newKeySet();
    private NamespacedKey specialItemKey;
    private NamespacedKey starKey;
    private NamespacedKey throwableTypeKey;
    private final Map<UUID, Location> timeStopCenters = new ConcurrentHashMap<>();
    private final Map<UUID, Long> timeStopUntil = new ConcurrentHashMap<>();
    private NamespacedKey totemChargesKey;
    private NamespacedKey totemIdKey;
    private BukkitTask totemPassiveTask;
    private NamespacedKey traderNpcKey;
    private NamespacedKey transcendKey;
    private NamespacedKey transcendSigKey;
    private final Map<UUID, Set<UUID>> tridentFlightHitEntities = new ConcurrentHashMap<>();
    private NamespacedKey tridentHitKey;
    private final Map<UUID, Long> verticalAxeEmbedTimeMs = new ConcurrentHashMap<>();
    private final Set<UUID> verticalAxeEmbedded = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Location> verticalAxeLocations = new ConcurrentHashMap<>();
    private final Set<UUID> verticalAxeRecalling = ConcurrentHashMap.newKeySet();
    private boolean waveActive = false;
    private BukkitTask waveAiTask;
    private Location waveCenter;
    private NamespacedKey waveMobKey;
    // 토템 & 웨이브 상태
    private final Set<UUID> waveMobs = ConcurrentHashMap.newKeySet();
    private int waveNumber = 0;
    private NamespacedKey waveRoleKey;
    private boolean waveRunning = false;
    private final Map<UUID, Long> waveSkillCooldownMs = new ConcurrentHashMap<>();
    private BukkitRunnable waveTask = null;
    private BukkitTask waveWatchTask;
    private final Set<UUID> webFallImmune = ConcurrentHashMap.newKeySet();
    private final Set<UUID> webShockwaveGuard = ConcurrentHashMap.newKeySet();
    private NamespacedKey webShooterKey;

    // ==================== 다이아 가챠 / 주문서 상점 ====================
    private static final String GUI_GACHA = ChatColor.DARK_PURPLE + "스타포스 가챠";
    private static final String GUI_SCROLL_SHOP = ChatColor.DARK_AQUA + "강화 · 주문서 상점";
    private NamespacedKey gachaItemKey;
    private NamespacedKey mythicShieldKey;
    private NamespacedKey KEY_NPC_ROLE;
    private Location templeCenter;
    private UUID waveOwnerId;
    private int waveSpawnsLeft = 0;
    private int waveSerial = 0;
    private static final double WAVE_BARRIER_RADIUS = 18.0;
    private static final double WAVE_DIFFICULTY = 3.0; // 웨이브 몹 체력 배수 (클수록 어려움)
    private final Set<UUID> chainDamageGuard = new HashSet<>();
    private final Map<UUID, Set<UUID>> timeStopFrozenMobs = new HashMap<>();

    // ==================== METHODS ====================
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("플레이어만 사용할 수 있습니다.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <" + String.join("|", GIVE_ITEMS) + "> [개수] | /sf empower | /sf max | /sf setstar <0-10> | /sf transcend [설명] | /sf maxtranscend [설명] | /sf npc | /sf remove npc [반경|all] | /sf shop [scroll|gacha] | /sf gacha | /sf wave | /sf temple | /sf raid | /sf info");
            return true;
        }

        if (args[0].equalsIgnoreCase("info")) {
            ItemStack item = player.getInventory().getItemInMainHand();
            int stars = getStars(item);
            int lines = getEnchantLines(item);
            player.sendMessage(ChatColor.AQUA + "현재 스타포스: " + "★".repeat(stars) + "☆".repeat(MAX_STARSSS - stars) + " (" + stars + "/" + MAX_STARSSS + ")");
            player.sendMessage(ChatColor.LIGHT_PURPLE + "현재 인챈트 줄 수: " + lines + "줄 / 최대 " + MAX_ENCHANT_LINES + "줄");
            if (isTranscended(item)) {
                player.sendMessage(ChatColor.DARK_AQUA + "초월 여부: 초월 완료");
                player.sendMessage(ChatColor.AQUA + "초월 설명: " + getTranscendDescription(item.getType()));
            } else {
                player.sendMessage(ChatColor.DARK_AQUA + "초월 여부: 미초월");
            }
            if (item.getType() == Material.TOTEM_OF_UNDYING) {
                player.sendMessage(ChatColor.GOLD + "부활 스택: " + getTotemCharges(item) + "회");
            }
            player.sendMessage(ChatColor.LIGHT_PURPLE + "각성 여부: " + (isAwakened(item) ? "완료" : "미각성"));
            return true;
        }

        if (args[0].equalsIgnoreCase("awaken")) {
            ItemStack hand = player.getInventory().getItemInMainHand();
            attemptAwaken(player, hand);
            return true;
        }

        if (args[0].equalsIgnoreCase("empower")) {
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (!isConsumableBookTarget(hand)) {
                player.sendMessage(ChatColor.RED + "손에 각성 가능한 소모품(하얀 양털, 발광 아이템, 엔더 진주, 분광 화살, 네더의 별, 근두운)을 들어주세요.");
                return true;
            }
            if (isConsumableEmpowered(hand)) {
                player.sendMessage(ChatColor.YELLOW + "이미 각성 효과가 적용된 아이템입니다.");
                return true;
            }
            setConsumableEmpowered(hand, true);
            player.getInventory().setItemInMainHand(hand);
            player.updateInventory();
            player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.35f);
            player.sendMessage(ChatColor.LIGHT_PURPLE + "[각성] 손에 든 아이템에 마법 각성 효과가 부여되었습니다!");
            return true;
        }

        if (args[0].equalsIgnoreCase("max")) {
            ItemStack item = player.getInventory().getItemInMainHand();
            if (!isTargetEquipment(item.getType())) {
                player.sendMessage(ChatColor.RED + "손에 강화 가능한 장비를 들어주세요.");
                return true;
            }
            setStarsAndStats(item, MAX_STARSSS);
            syncChestplateMaxHealth(player);
            syncJumpFlightPermission(player);
            syncHelmetNightVision(player);
            syncFurnaceAndBowInfiniteEffects(player);
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.2f);
            player.sendMessage(ChatColor.GOLD + "손에 든 장비가 " + MAX_STARSSS + "★로 설정되었습니다!");
            return true;
        }

        if (args[0].equalsIgnoreCase("setstar") && args.length >= 2) {
            ItemStack item = player.getInventory().getItemInMainHand();
            if (!isTargetEquipment(item.getType())) {
                player.sendMessage(ChatColor.RED + "손에 강화 가능한 장비를 들어주세요.");
                return true;
            }
            int targetStars;
            try {
                targetStars = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage(ChatColor.RED + "0부터 10 사이의 숫자를 입력하세요.");
                return true;
            }
            targetStars = Math.max(0, Math.min(MAX_STARSSS, targetStars));
            setStarsAndStats(item, targetStars);
            syncChestplateMaxHealth(player);
            syncJumpFlightPermission(player);
            syncHelmetNightVision(player);
            syncFurnaceAndBowInfiniteEffects(player);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);
            player.sendMessage(ChatColor.GOLD + "스타포스가 " + targetStars + "★로 설정되었습니다!");
            return true;
        }

        if (args[0].equalsIgnoreCase("transcend")) {
            ItemStack item = player.getInventory().getItemInMainHand();
            String sig = joinSignatureArgs(args, 1, "");
            attemptTranscend(player, player.getInventory().getHeldItemSlot(), item, sig);
            return true;
        }

        if (args[0].equalsIgnoreCase("maxtranscend")) {
            ItemStack item = player.getInventory().getItemInMainHand();
            if (item == null || item.getType().isAir()) {
                player.sendMessage(ChatColor.RED + "손에 강화/초월할 장비를 들어주세요.");
                return true;
            }
            if (item.getType() == Material.SPECTRAL_ARROW) {
                String sig = joinSignatureArgs(args, 1, "");
                setStarsAndStats(item, MAX_STARSSS);
                setTranscended(item, true);
                setConsumableEmpowered(item, true);
                if (!sig.isBlank()) setTranscendSignature(item, sig);
                refreshLore(item);
                player.getInventory().setItemInMainHand(item);
                player.updateInventory();
                player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.25f);
                player.sendMessage(ChatColor.AQUA + "발광 화살 10★ 초월 완료! (활 발사는 차단, 유도/각성 전용)");
                return true;
            }
            if (!isTargetEquipment(item.getType())) {
                player.sendMessage(ChatColor.RED + "손에 강화/초월할 장비를 들어주세요.");
                return true;
            }
            String sig = joinSignatureArgs(args, 1, "");
            setStarsAndStats(item, MAX_STARSSS);
            setTranscended(item, true);
            if (!sig.isBlank()) setTranscendSignature(item, sig);
            refreshLore(item);
            player.getInventory().setItemInMainHand(item);
            syncChestplateMaxHealth(player);
            syncJumpFlightPermission(player);
            syncHelmetNightVision(player);
            syncFurnaceAndBowInfiniteEffects(player);
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.25f);
            player.getWorld().strikeLightningEffect(player.getLocation());
            player.sendMessage(ChatColor.AQUA + "10★ 초월 완료! (" + getTranscendDescription(item.getType()) + ")");
            return true;
        }

        if (args[0].equalsIgnoreCase("guide")) {
            giveGuideBook(player, true);
            player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.1f);
            return true;
        }

        if (args[0].equalsIgnoreCase("nimbus") || args[0].equalsIgnoreCase("cloud") || args[0].equalsIgnoreCase("gundoon")) {
            ItemStack cloud = createNimbusCloudItem(1);
            player.getInventory().addItem(cloud);
            player.playSound(player.getLocation(), Sound.ENTITY_PHANTOM_FLAP, 1.0f, 1.2f);
            player.sendMessage(ChatColor.AQUA + "[근두운] 다회성 근두운 아이템이 지급되었습니다! 우클릭으로 탑승/회수하세요.");
            return true;
        }

        if (args[0].equalsIgnoreCase("npc")) {
            if (args.length >= 2 && args[1].equalsIgnoreCase("remove")) {
                boolean all = args.length >= 3 && args[2].equalsIgnoreCase("all");
                double radius = 12.0;
                if (!all && args.length >= 3) {
                    try {
                        radius = Math.max(1.0, Double.parseDouble(args[2]));
                    } catch (NumberFormatException e) {
                        player.sendMessage(ChatColor.RED + "반경은 숫자 또는 all을 입력하세요.");
                        return true;
                    }
                }
                int removed = removeStarforceTraders(player, radius, all) + removeShopRoleNpcs(player, radius, all);
                player.sendMessage(ChatColor.YELLOW + "NPC " + removed + "명을 제거했습니다.");
                return true;
            }
            spawnShopRoleNpcs(player.getLocation());
            player.sendMessage(ChatColor.GREEN + "가챠·주문서 상인을 소환했습니다.");
            return true;
        }
        if (args[0].equalsIgnoreCase("shop")) {
            if (args.length >= 2 && args[1].equalsIgnoreCase("scroll")) {
                openScrollShopGUI(player);
                return true;
            }
            if (args.length >= 2 && args[1].equalsIgnoreCase("gacha")) {
                openDiamondGachaGUI(player);
                return true;
            }
            Location npcLoc = buildWoodenShop(player);
            spawnShopRoleNpcs(npcLoc);
            player.sendMessage(ChatColor.GREEN + "나무 스타포스 대장간 상점을 짓고 NPC와 작업 블록(모루·마법부여대·대장장이 작업대·용광로)을 배치했습니다! (반경 25블록 안전구역)");
            return true;
        }
        if (args[0].equalsIgnoreCase("gacha")) {
            openDiamondGachaGUI(player);
            return true;
        }
        if (args[0].equalsIgnoreCase("wave")) {
            handleWaveCommand(player, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("temple")) {
            handleTempleCommand(player, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("raid")) {
            handleRaidCmd(player, Arrays.copyOfRange(args, 1, args.length));
            return true;
        }

        if (args[0].equalsIgnoreCase("remove") && args.length >= 2 && args[1].equalsIgnoreCase("npc")) {
            boolean all = args.length >= 3 && args[2].equalsIgnoreCase("all");
            double radius = 10.0;
            if (!all && args.length >= 3) {
                try {
                    radius = Math.max(1.0, Double.parseDouble(args[2]));
                } catch (NumberFormatException e) {
                    player.sendMessage(ChatColor.RED + "반경은 숫자 또는 all을 입력하세요.");
                    return true;
                }
            }
            int removed = removeStarforceTraders(player, radius, all) + removeShopRoleNpcs(player, radius, all);
            player.sendMessage(ChatColor.YELLOW + "스타포스 거래 주민 " + removed + "명을 삭제했습니다.");
            return true;
        }

        if (args[0].equalsIgnoreCase("revive") && args.length >= 2) {
            confirmExtraRevive(player, args[1].equalsIgnoreCase("yes"));
            return true;
        }

        if (args[0].equalsIgnoreCase("meteor")) {
            RayTraceResult hit = player.getWorld().rayTraceBlocks(
                    player.getEyeLocation(),
                    player.getEyeLocation().getDirection(),
                    80.0
            );
            Location target = (hit != null)
                    ? hit.getHitPosition().toLocation(player.getWorld())
                    : player.getLocation().add(player.getLocation().getDirection().normalize().multiply(20.0));
            launchMeteor(player, target);
            player.sendMessage(ChatColor.GOLD + "[메테오] 지정 위치로 메테오가 낙하합니다!");
            return true;
        }

        if (args[0].equalsIgnoreCase("repairshield") && args.length >= 2) {
            confirmShieldRepair(player, args[1].equalsIgnoreCase("yes"));
            return true;
        }

        if (args[0].equalsIgnoreCase("give") && args.length >= 2) {
            int amount = 1;
            if (args.length >= 3) {
                try {
                    amount = Math.max(1, Math.min(64, Integer.parseInt(args[2])));
                } catch (NumberFormatException ignored) {}
            }

            String key = args[1].toLowerCase(Locale.ROOT);
            ItemStack item = switch (key) {
                case "enchant" -> createScroll("enchant", ChatColor.LIGHT_PURPLE + "마법부여 주문서", "마법부여대를 우클릭해 옵션 재설정", amount);
                case "enhance" -> createScroll("enhance", ChatColor.GOLD + "강화 주문서", "인챈트된 장비로 모루를 우클릭해 스타포스 강화", amount);
                case "echo" -> createEchoShard(amount);
                case "book", "magicbook" -> createMagicBookItem(amount);
                case "spectral_arrow" -> createNamedMagicItem(Material.SPECTRAL_ARROW, ChatColor.AQUA + "유도 화살", "전용 유도 화살 (활 발사 불가)", amount, "spectral_arrow");
                case "ender_pearl" -> createNamedMagicItem(Material.ENDER_PEARL, ChatColor.DARK_PURPLE + "엔더 진주", "마법서로 각성 가능한 마법 아이템", amount, "ender_pearl");
                case "nether_star" -> createNamedMagicItem(Material.NETHER_STAR, ChatColor.GOLD + "네더의 별", "마법서로 각성 가능한 마법 아이템", amount, "nether_star");
                case "chorus" -> createChorusFruitItem(amount);
                case "nimbus" -> createNimbusCloudItem(amount);
                case "webshooter" -> createWebShooterItem(amount);
                case "timestop" -> createTimeStopItem(amount);
                case "smoke" -> createThrowableItem("smoke", ChatColor.GRAY + "연막탄", "투척 시 주변에 짙은 연막과 실명 효과를 부여합니다.", amount);
                case "grenade" -> createThrowableItem("grenade", ChatColor.RED + "수류탄", "투척 시 강한 폭발과 범위 피해를 입힙니다.", amount);
                case "stardust" -> createStardust(amount);
                case "safeguard" -> createSafeguard(amount);
                case "ruined" -> createRuinedItem(amount);
                case "mythic_shield" -> createMythicShield();
                case "gacha_box" -> createGachaBox(amount);
                case "sure_enhance" -> createSureEnhanceTicket(amount);
                case "sure_transcend" -> createSureTranscendTicket(amount);
                default -> null;
            };
            if (item == null) {
                player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <" + String.join("|", GIVE_ITEMS) + "> [개수]");
                return true;
            }
            player.getInventory().addItem(item);
            player.sendMessage(ChatColor.GREEN + key + " " + amount + "개를 지급했습니다.");
            return true;
        }

        player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <" + String.join("|", GIVE_ITEMS) + "> [개수] | /sf empower | /sf max | /sf setstar <0-10> | /sf transcend [설명] | /sf maxtranscend [설명] | /sf npc | /sf remove npc [반경|all] | /sf shop [scroll|gacha] | /sf gacha | /sf wave | /sf temple | /sf raid | /sf info");
        return true;
    }

    @Override
    public void onDisable() {
        for (UUID id : new ArrayList<>(activeAxeThrows.keySet())) {
            recallAxeThrow(id, false);
        }
        activeVerticalAxes.keySet().forEach(id -> recallVerticalAxeAnimated(id, false, false));
        activeYonduArrows.keySet().forEach(id -> recallYonduArrow(id, false));
        axeMegaJumpStormTasks.values().forEach(BukkitTask::cancel);
        axeMegaJumpStormTasks.clear();
        axeMegaJumpShiftLock.clear();
        axeMegaJumpAirborne.clear();
        for (UUID id : new ArrayList<>(activeTimeStopTasks.keySet())) { stopTimeStop(id, false); }
        activeWebSwings.clear();
        webFallImmune.clear();
        webShockwaveGuard.clear();
        chorusStormTasks.values().forEach(BukkitTask::cancel);
        chorusStormTasks.clear();
        chorusSneakCancelTasks.values().forEach(BukkitTask::cancel);
        chorusSneakCancelTasks.clear();
        axeArriveWatchTasks.values().forEach(BukkitTask::cancel);
        axeArriveWatchTasks.clear();
        extraReviveExpiryTasks.values().forEach(BukkitTask::cancel);
        extraReviveExpiryTasks.clear();
        shieldRepairExpiryTasks.values().forEach(BukkitTask::cancel);
        shieldRepairExpiryTasks.clear();
        nimbusTasks.values().forEach(BukkitTask::cancel);
        nimbusTasks.clear();
        nimbusActivePlayers.clear();
        for (Map.Entry<UUID, Float> entry : nimbusPreviousFlySpeed.entrySet()) {
            Player p = Bukkit.getPlayer(entry.getKey());
            if (p != null && p.isOnline()) {
                p.setFlySpeed(Math.max(-1.0f, Math.min(1.0f, entry.getValue())));
            }
        }
        nimbusPreviousFlySpeed.clear();
        try { stopWave(true); } catch (Throwable ignored) {}
        if (totemPassiveTask != null) { totemPassiveTask.cancel(); }
    }

    @Override
    public void onEnable() {
        this.KEY_STARFORCE = new NamespacedKey(this, "sf_starforce");
        this.KEY_TRANSCENDED = new NamespacedKey(this, "sf_transcended");
        this.KEY_WAVE_MOB = new NamespacedKey(this, "sf_wave_mob");
        this.KEY_MOB_ROLE = new NamespacedKey(this, "sf_mob_role");
        this.KEY_NPC_TYPE = new NamespacedKey(this, "sf_npc_type");
        this.totemIdKey = new NamespacedKey(this, "sf_totem_id");
        this.waveMobKey = new NamespacedKey(this, "sf_wave_mob_key");
        this.waveRoleKey = new NamespacedKey(this, "sf_wave_role_key");

        this.starKey = new NamespacedKey(this, "starforce_level");
        this.transcendKey = new NamespacedKey(this, "sf_transcend");
        this.transcendSigKey = new NamespacedKey(this, "sf_transcend_sig");
        this.enchantLinesKey = new NamespacedKey(this, "enchant_lines");
        this.totemChargesKey = new NamespacedKey(this, "totem_revive_charges");
        this.scrollTypeKey = new NamespacedKey(this, "scroll_type");
        this.explosiveArrowKey = new NamespacedKey(this, "explosive_arrow");
        this.tridentHitKey = new NamespacedKey(this, "trident_lightning_done");
        this.traderNpcKey = new NamespacedKey(this, "starforce_trader_npc");
        this.shopSafeZoneListener = new StarforceShopSafeZoneListener(this, this.traderNpcKey);
        Bukkit.getPluginManager().registerEvents(this.shopSafeZoneListener, this);
        this.chorusItemKey = new NamespacedKey(this, "sf_chorus_item");
        this.nimbusItemKey = new NamespacedKey(this, "nimbus_cloud_item");
        this.magicBookKey = new NamespacedKey(this, "sf_magic_book");
        this.consumableEmpoweredKey = new NamespacedKey(this, "sf_consumable_empowered");
        this.guideBookKey = new NamespacedKey(this, "sf_guide_book_received");
        this.specialItemKey = new NamespacedKey(this, "sf_item");
        this.webShooterKey = new NamespacedKey(this, "sf_web_shooter");
        this.throwableTypeKey = new NamespacedKey(this, "sf_throwable_type");
        this.awakenKey = new NamespacedKey(this, "sf_awakened");
        this.gachaItemKey = new NamespacedKey(this, "sf_gacha_item");
        this.mythicShieldKey = new NamespacedKey(this, "sf_mythic_shield");
        this.KEY_NPC_ROLE = new NamespacedKey(this, "sf_npc_role");
        getConfig().addDefault("restrict-wild-enchants", false);
        getConfig().options().copyDefaults(true);
        saveConfig();

        PluginCommand sfCmd = getCommand("sf");
        if (sfCmd != null) {
            sfCmd.setExecutor(this);
            sfCmd.setTabCompleter(this);
        }
        Bukkit.getPluginManager().registerEvents(this, this);
        Bukkit.getOnlinePlayers().forEach(p -> {
            syncChestplateMaxHealth(p);
            syncJumpFlightPermission(p);
            syncHelmetNightVision(p);
            syncFurnaceAndBowInfiniteEffects(p);
        });

        Bukkit.getScheduler().runTaskTimer(this, this::tickWebSwings, 1L, 1L);
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.isOnline() && !player.isDead()) {
                    tickWebActionBar(player);
                }
            }
        }, 5L, 5L);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (World world : Bukkit.getWorlds()) {
                for (Trident trident : world.getEntitiesByClass(Trident.class)) {
                    if (trident.isDead() || trident.isOnGround()) continue;
                    if (trident.getVelocity().lengthSquared() < 0.04) continue;

                    Location loc = trident.getLocation();
                    world.spawnParticle(Particle.ELECTRIC_SPARK, loc, 6, 0.25, 0.25, 0.25, 0.04);
                    world.spawnParticle(Particle.SOUL_FIRE_FLAME, loc, 3, 0.15, 0.15, 0.15, 0.02);

                    Player shooter = (trident.getShooter() instanceof Player p) ? p : null;
                    Set<UUID> hitSet = tridentFlightHitEntities.computeIfAbsent(trident.getUniqueId(), k -> ConcurrentHashMap.newKeySet());

                    for (Entity entity : world.getNearbyEntities(loc, TRIDENT_FLIGHT_RADIUS, TRIDENT_FLIGHT_RADIUS, TRIDENT_FLIGHT_RADIUS)) {
                        if (!(entity instanceof LivingEntity target)) continue;
                        if (shooter != null && target.getUniqueId().equals(shooter.getUniqueId())) continue;
                        if (!hitSet.add(target.getUniqueId())) continue;

                        if (shooter != null) {
                            target.damage(TRIDENT_FLIGHT_DAMAGE, shooter);
                        } else {
                            target.damage(TRIDENT_FLIGHT_DAMAGE);
                        }
                        Vector push = trident.getVelocity().clone().setY(0.25);
                        if (push.lengthSquared() > 0.001) {
                            target.setVelocity(push.normalize().multiply(0.45));
                        }
                        world.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.35f, 1.6f);
                    }
                }
            }
            tridentFlightHitEntities.keySet().removeIf(uuid -> Bukkit.getEntity(uuid) == null);
        }, 2L, 2L);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (UUID ownerId : new ArrayList<>(enderPearlShieldActive)) {
                Player owner = Bukkit.getPlayer(ownerId);
                if (owner == null || !owner.isOnline() || owner.isDead()) continue;
                Location center = owner.getLocation().add(0, 1.0, 0);
                World world = owner.getWorld();

                for (int i = 0; i < 16; i++) {
                    double angle = (2.0 * Math.PI * i) / 16.0;
                    Location ring = center.clone().add(Math.cos(angle) * 1.45, 0, Math.sin(angle) * 1.45);
                    world.spawnParticle(Particle.PORTAL, ring, 1, 0, 0, 0, 0.01);
                }

                for (Entity entity : world.getNearbyEntities(center, ENDER_PEARL_SHIELD_RADIUS, ENDER_PEARL_SHIELD_RADIUS, ENDER_PEARL_SHIELD_RADIUS)) {
                    if (entity.getUniqueId().equals(owner.getUniqueId())) continue;
                    if (entity instanceof ItemDisplay) continue;

                    if (entity instanceof Projectile proj) {
                        if (owner.equals(proj.getShooter())) continue;
                        Vector away = proj.getLocation().toVector().subtract(center.toVector());
                        if (away.lengthSquared() < 1e-4) away = owner.getLocation().getDirection().multiply(-1);
                        if (away.lengthSquared() > 1e-4) {
                            proj.setVelocity(away.normalize().multiply(1.85));
                        }
                        if (proj.getShooter() instanceof LivingEntity shooter && !shooter.getUniqueId().equals(ownerId)) {
                            shooter.damage(4.0, owner);
                        }
                        world.spawnParticle(Particle.ELECTRIC_SPARK, proj.getLocation(), 6, 0.15, 0.15, 0.15, 0.04);
                        continue;
                    }

                    Vector push = entity.getLocation().toVector().subtract(center.toVector());
                    push.setY(Math.max(0.35, push.getY()));
                    if (push.lengthSquared() > 1e-4) {
                        entity.setVelocity(push.normalize().multiply(1.75));
                    }
                    if (entity instanceof LivingEntity living) {
                        living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20, 1, false, false, false));
                    }
                }
            }
        }, 1L, 1L);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.isDead()) continue;

                ItemStack helmet = player.getInventory().getHelmet();
                int helmetStars = (helmet != null && helmet.getType().name().endsWith("_HELMET"))
                        ? getStars(helmet) : 0;

                if (helmetStars >= MAX_STARSSS) {
                    for (PotionEffectType badEffect : HELMET_BAD_EFFECTS) {
                        if (badEffect != null && player.hasPotionEffect(badEffect)) {
                            player.removePotionEffect(badEffect);
                        }
                    }
                    player.setRemainingAir(player.getMaximumAir());
                    player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, PotionEffect.INFINITE_DURATION, 0, false, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
                    helmetEffectsApplied.add(player.getUniqueId());
                } else if (helmetEffectsApplied.remove(player.getUniqueId())) {
                    player.removePotionEffect(PotionEffectType.NIGHT_VISION);
                    player.removePotionEffect(PotionEffectType.WATER_BREATHING);
                    player.removePotionEffect(PotionEffectType.SATURATION);
                }

                syncChestplateMaxHealth(player);
                syncFurnaceAndBowInfiniteEffects(player);

                ItemStack chestplate = player.getInventory().getChestplate();
                if (chestplate != null && chestplate.getType().name().endsWith("_CHESTPLATE")) {
                    int chestStars = getStars(chestplate);
                    if (chestStars > 0) {
                        Attribute maxHpAttr = attr("max_health");
                        double maxHp = (maxHpAttr != null && player.getAttribute(maxHpAttr) != null)
                                ? Objects.requireNonNull(player.getAttribute(maxHpAttr)).getValue()
                                : 20.0;

                        if (player.getHealth() < maxHp) {
                            double healAmount = chestStars * 0.25;
                            player.setHealth(Math.min(maxHp, player.getHealth() + healAmount));
                        }
                    }
                }

                clearShieldCooldownIfMax(player);
                syncJumpFlightPermission(player);
            }
        }, 20L, 20L);
        try { startTotemPassiveLoop(); } catch (Throwable ignored) {}
        try { startPassiveTotemTask(); } catch (Throwable ignored) {}
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!command.getName().equalsIgnoreCase("sf")) return Collections.emptyList();
        if (args.length == 1) {
            return filterPrefix(List.of("give", "empower", "awaken", "max", "setstar", "transcend", "maxtranscend", "npc", "shop", "remove", "info", "revive", "repairshield", "meteor", "nimbus", "cloud", "guide", "gacha", "wave", "temple", "raid"), args[0]);
        }
        if (args.length == 2) {
            return switch (args[0].toLowerCase(Locale.ROOT)) {
                case "give" -> filterPrefix(GIVE_ITEMS, args[1]);
                case "setstar" -> filterPrefix(List.of("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10"), args[1]);
                case "remove" -> filterPrefix(List.of("npc"), args[1]);
                case "npc" -> filterPrefix(List.of("remove"), args[1]);
                case "shop" -> filterPrefix(List.of("scroll", "gacha"), args[1]);
                case "wave" -> filterPrefix(List.of("start", "stop", "status"), args[1]);
                case "temple" -> filterPrefix(List.of("build", "tp"), args[1]);
                case "raid" -> filterPrefix(List.of("start", "stop"), args[1]);
                case "revive", "repairshield" -> filterPrefix(List.of("yes", "no"), args[1]);
                default -> Collections.emptyList();
            };
        }
        if (args.length == 3) {
            if (args[0].equalsIgnoreCase("give")) return filterPrefix(List.of("1", "10", "32", "64"), args[2]);
            if (args[0].equalsIgnoreCase("remove") && args[1].equalsIgnoreCase("npc")) return filterPrefix(List.of("10", "30", "all"), args[2]);
        }
        return Collections.emptyList();
    }

    private void activateChorusStorm(Player player, ItemStack item) {
        UUID id = player.getUniqueId();
        boolean empowered = isConsumableEmpowered(item);

        if (item.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        } else {
            item.setAmount(item.getAmount() - 1);
        }
        player.updateInventory();

        player.getWorld().strikeLightningEffect(player.getLocation());
        player.sendMessage(ChatColor.LIGHT_PURPLE + "천둥의 힘이 1분 동안 깃듭니다!" + (empowered ? " (각성)" : "") + " (시프트 10초 유지 시 해제)");

        BukkitTask oldTask = chorusStormTasks.remove(id);
        if (oldTask != null) oldTask.cancel();

        final long endTime = System.currentTimeMillis() + 60_000L;
        long periodTicks = empowered ? 4L : 6L;
        double damage = empowered ? 22.0 : 12.0;

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (!player.isOnline() || player.isDead() || System.currentTimeMillis() >= endTime) {
                BukkitTask removed = chorusStormTasks.remove(id);
                if (removed != null) removed.cancel();
                return;
            }

            Location baseLoc = player.getLocation();
            World world = baseLoc.getWorld();
            if (world == null) return;

            double angle = ThreadLocalRandom.current().nextDouble(0, Math.PI * 2);
            double dist = ThreadLocalRandom.current().nextDouble(2.0, 20.0);
            double x = baseLoc.getX() + Math.cos(angle) * dist;
            double z = baseLoc.getZ() + Math.sin(angle) * dist;
            double y = world.getHighestBlockYAt((int) x, (int) z) + 1.0;

            Location strikeLoc = new Location(world, x, y, z);
            world.strikeLightningEffect(strikeLoc);

            for (Entity entity : world.getNearbyEntities(strikeLoc, 3.0, 3.0, 3.0)) {
                if (entity instanceof LivingEntity living && !entity.getUniqueId().equals(id)) {
                    living.damage(damage, player);
                }
            }
        }, 5L, periodTicks);

        chorusStormTasks.put(id, task);
    }

    private void activateTimeStop(Player p) {
        UUID id = p.getUniqueId();
        long now = System.currentTimeMillis();
        if (now - lastTimeStopUseMs.getOrDefault(id, 0L) < TIMESTOP_COOLDOWN_MS) {
            p.sendMessage(ChatColor.RED + "타임스톱 재사용 대기 중입니다.");
            return;
        }
        lastTimeStopUseMs.put(id, now);
        Location center = p.getLocation().clone();
        timeStopCenters.put(id, center);
        p.getWorld().playSound(center, Sound.BLOCK_BEACON_DEACTIVATE, 2.0f, 0.5f);
        p.sendMessage(ChatColor.AQUA + "[타임스톱] 반경 30칸 시간이 10초간 정지합니다!");
        BukkitTask task = Bukkit.getScheduler().runTaskLater(this, () -> stopTimeStop(id), TIMESTOP_DURATION_TICKS);
        activeTimeStopTasks.put(id, task);
    }

    private void activateTimeStop(Player caster, ItemStack item) {
        UUID casterId = caster.getUniqueId();
        if (activeTimeStopTasks.containsKey(casterId)) {
            caster.sendMessage(ChatColor.YELLOW + "[타임스톱] 이미 타임스톱이 발동 중입니다. (중첩 불가)");
            return;
        }
        long now = System.currentTimeMillis();
        long remMs = TIMESTOP_COOLDOWN_MS - (now - lastTimeStopUseMs.getOrDefault(casterId, 0L));
        if (remMs > 0L) {
            caster.sendMessage(ChatColor.RED + "[타임스톱] 쿨타임이 " + ((remMs + 999L) / 1000L) + "초 남았습니다.");
            return;
        }

        if (item.getAmount() <= 1) caster.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        else item.setAmount(item.getAmount() - 1);
        caster.updateInventory();

        lastTimeStopUseMs.put(casterId, now);
        Location center = caster.getLocation().clone();
        timeStopCenters.put(casterId, center);
        World world = center.getWorld();
        if (world == null) return;

        world.playSound(center, Sound.BLOCK_BEACON_ACTIVATE, 2.0f, 0.55f);
        world.strikeLightningEffect(center);
        caster.sendMessage(ChatColor.AQUA + "[타임스톱] 10초 동안 반경 30블록의 시간이 정지됩니다!");

        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                ticks++;
                Player p = Bukkit.getPlayer(casterId);
                if (p == null || !p.isOnline() || p.isDead() || ticks > TIMESTOP_DURATION_TICKS) {
                    stopTimeStop(casterId, true);
                    return;
                }

                Location c = p.getLocation();
                timeStopCenters.put(casterId, c);
                World w = c.getWorld();
                if (w == null) return;

                if (ticks == TIMESTOP_DURATION_TICKS - 35 || ticks == TIMESTOP_DURATION_TICKS - 15) {
                    p.playSound(c, Sound.BLOCK_NOTE_BLOCK_PLING, 1.5f, 1.8f);
                    w.spawnParticle(Particle.REVERSE_PORTAL, c.clone().add(0, 1.2, 0), 35, 3.0, 1.5, 3.0, 0.08);
                }

                for (Entity e : w.getNearbyEntities(c, TIMESTOP_RADIUS, TIMESTOP_RADIUS, TIMESTOP_RADIUS)) {
                    if (e.getUniqueId().equals(casterId) || e instanceof ItemDisplay) continue;
                    if (shopSafeZoneListener.isStarforceTrader(e)) continue;
                    e.setVelocity(new Vector(0, 0, 0));
                    e.setFallDistance(0f);
                    if (e instanceof Mob mob) {
                        if (mob.hasAI()) {
                            mob.setAI(false);
                            timeStopFrozenMobs.computeIfAbsent(casterId, k -> new HashSet<>()).add(mob.getUniqueId());
                        }
                        mob.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 5, 255, false, false, false));
                    } else if (e instanceof Player target) {
                        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 5, 255, false, false, false));
                        target.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 5, 128, false, false, false));
                    }
                }
            }
        }.runTaskTimer(this, 0L, 1L);

        activeTimeStopTasks.put(casterId, task);
    }

    private void addBonus(ItemMeta meta, String attrKey, double value, AttributeModifier.Operation op, EquipmentSlotGroup slot, int stars) {
        Attribute attribute = attr(attrKey);
        if (attribute == null) return;
        NamespacedKey slotKey = new NamespacedKey(this, "starforce_" + slot.toString().toLowerCase() + "_" + attrKey);
        removeOurModifier(meta, attribute, slotKey);
        if (stars > 0) {
            meta.addAttributeModifier(attribute, new AttributeModifier(slotKey, value, op, slot));
        }
    }

    private void applyEnhancement(ItemStack item, int level, boolean transcend) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(KEY_STARFORCE, PersistentDataType.INTEGER, level);
        meta.getPersistentDataContainer().set(KEY_TRANSCENDED, PersistentDataType.BYTE, (byte) (transcend ? 1 : 0));

        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.removeIf(s -> s.contains("스타포스:") || s.contains("[초월]"));
        lore.add(ChatColor.GOLD + "스타포스: " + level + "성");
        if (transcend) {
            lore.add(ChatColor.LIGHT_PURPLE + "[초월] 고대 신전의 권능 각성");
            meta.addEnchant(Enchantment.SHARPNESS, Math.min(10, 5 + (level / 2)), true);
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
    }

    private void armExtraRevivePrompt(Player player) {
        UUID uuid = player.getUniqueId();
        BukkitTask prev = extraReviveExpiryTasks.remove(uuid);
        if (prev != null) prev.cancel();

        UUID token = UUID.randomUUID();
        extraRevivePromptTokens.put(uuid, token);

        Component msg = Component.text("[불토 10★] 레벨 10을 소모해 추가 부활 1회를 준비할까요? ", NamedTextColor.GOLD)
                .append(Component.text("[수락 (-10 LV)]", NamedTextColor.GREEN, TextDecoration.BOLD)
                        .clickEvent(ClickEvent.runCommand("/sf revive yes")))
                .append(Component.text("  "))
                .append(Component.text("[거절]", NamedTextColor.RED, TextDecoration.BOLD)
                        .clickEvent(ClickEvent.runCommand("/sf revive no")));
        player.sendMessage(msg);

        BukkitTask expiry = Bukkit.getScheduler().runTaskLater(this, () -> {
            if (!extraRevivePromptTokens.remove(uuid, token)) return;
            extraReviveExpiryTasks.remove(uuid);
            Player online = Bukkit.getPlayer(uuid);
            if (online != null && online.isOnline()) {
                online.sendMessage(Component.text("[불토 10★] 30초가 지나 추가 부활 선택이 만료되었습니다.", NamedTextColor.GRAY));
            }
        }, EXTRA_REVIVE_PROMPT_TIMEOUT_TICKS);
        extraReviveExpiryTasks.put(uuid, expiry);
    }

    private void armShieldRepairPrompt(Player player) {
        UUID uuid = player.getUniqueId();
        BukkitTask prev = shieldRepairExpiryTasks.remove(uuid);
        if (prev != null) prev.cancel();

        UUID token = UUID.randomUUID();
        shieldRepairPromptTokens.put(uuid, token);

        Component msg = Component.text("[방패 10★] 레벨 " + SHIELD_REPAIR_LEVEL_COST + "을 소모해 인벤토리 전체 아이템을 수리할까요? ", NamedTextColor.GOLD)
                .append(Component.text("[수락 (-1 LV)]", NamedTextColor.GREEN, TextDecoration.BOLD)
                        .clickEvent(ClickEvent.runCommand("/sf repairshield yes")))
                .append(Component.text("  "))
                .append(Component.text("[거절]", NamedTextColor.RED, TextDecoration.BOLD)
                        .clickEvent(ClickEvent.runCommand("/sf repairshield no")));
        player.sendMessage(msg);

        BukkitTask expiry = Bukkit.getScheduler().runTaskLater(this, () -> {
            if (!shieldRepairPromptTokens.remove(uuid, token)) return;
            shieldRepairExpiryTasks.remove(uuid);
            Player online = Bukkit.getPlayer(uuid);
            if (online != null && online.isOnline()) {
                online.sendMessage(Component.text("[방패 10★] 30초가 지나 전체 수리 선택이 만료되었습니다.", NamedTextColor.GRAY));
            }
        }, SHIELD_REPAIR_PROMPT_TIMEOUT_TICKS);
        shieldRepairExpiryTasks.put(uuid, expiry);
    }

    private void attemptEnchant(Player player, ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        int star = meta.getPersistentDataContainer().getOrDefault(KEY_STAR, PersistentDataType.INTEGER, 0);
        int level = 1 + (star / 5);
        item.addUnsafeEnchantment(org.bukkit.enchantments.Enchantment.SHARPNESS, Math.min(10, level));
        player.sendMessage(ChatColor.AQUA + "마법부여가 적용되었습니다. (예리함 " + Math.min(10, level) + ")");
    }

    // ==================== STARFORCE / ENCHANT / TRANSCEND ====================

    private void attemptStarforce(Player player, ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        int star = meta.getPersistentDataContainer().getOrDefault(KEY_STAR, PersistentDataType.INTEGER, 0);
        if (star >= MAX_STAR) {
            player.sendMessage(ChatColor.GOLD + "이미 최대 스타포스(" + MAX_STAR + "성)입니다.");
            return;
        }

        double successRate = Math.max(0.15, 0.95 - star * 0.035);
        double destroyRate = star >= 12 ? Math.min(0.25, (star - 11) * 0.02) : 0.0;

        double roll = random.nextDouble();
        if (roll < successRate) {
            star++;
            meta.getPersistentDataContainer().set(KEY_STAR, PersistentDataType.INTEGER, star);
            updateLoreTag(meta, "§e★ 스타포스: " + star + "성");
            item.setItemMeta(meta);
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1f, 1.3f);
            player.sendMessage(ChatColor.GREEN + "스타포스 강화 성공! (" + star + "성)");
        } else if (roll < successRate + destroyRate) {
            player.getInventory().setItemInMainHand(null);
            player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1f, 0.7f);
            player.sendMessage(ChatColor.RED + "스타포스 강화 실패! 아이템이 파괴되었습니다.");
        } else {
            if (star > 0 && star % 5 != 0) {
                star--;
                meta.getPersistentDataContainer().set(KEY_STAR, PersistentDataType.INTEGER, star);
                updateLoreTag(meta, "§e★ 스타포스: " + star + "성");
                item.setItemMeta(meta);
            }
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 0.7f);
            player.sendMessage(ChatColor.YELLOW + "스타포스 강화 실패! (현재 " + star + "성)");
        }
    }

    private void attemptTranscend(Player p, ItemStack item) {
        if (!isTargetEquipment(item.getType()) || getStars(item) < MAX_STARSSS) {
            p.sendMessage(ChatColor.RED + "10성 장비만 초월할 수 있습니다.");
            return;
        }
        if (isTranscended(item)) {
            p.sendMessage(ChatColor.YELLOW + "이미 초월된 장비입니다.");
            return;
        }
        if (ThreadLocalRandom.current().nextDouble() < TRANSCEND_SUCCESS_RATE) {
            setTranscended(item, true);
            refreshLore(item);
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.0f);
            p.sendMessage(ChatColor.DARK_AQUA + "[초월 성공!] 장비가 각성했습니다.");
            syncChestplateMaxHealth(p);
        } else {
            p.playSound(p.getLocation(), Sound.BLOCK_GLASS_BREAK, 1f, 0.6f);
            p.sendMessage(ChatColor.RED + "[초월 실패] 5% 확률을 뚫지 못했습니다.");
        }
    }

    private void attemptTranscend(Player player, int slot, ItemStack target, String customSig) {
        if (target == null || !isTargetEquipment(target.getType())) {
            player.sendMessage(ChatColor.RED + "초월할 장비를 손에 들어주세요.");
            return;
        }
        if (getStars(target) < MAX_STARSSS) {
            player.sendMessage(ChatColor.YELLOW + "10★ 미만 장비에도 초월을 시도합니다.");
        }
        if (isTranscended(target)) {
            player.sendMessage(ChatColor.YELLOW + "이미 초월된 장비입니다.");
            return;
        }
        if (!consumeScroll(player, "echo")) {
            player.sendMessage(ChatColor.RED + "초월석이 부족합니다.");
            return;
        }
        if (ThreadLocalRandom.current().nextDouble() <= TRANSCEND_SUCCESS_RATE) {
            setTranscended(target, true);
            setTranscendSignature(target, formatSignature(player.getName(), customSig));
            refreshLore(target);
            player.getInventory().setItem(slot, target);
            syncChestplateMaxHealth(player);
            syncFurnaceAndBowInfiniteEffects(player);
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
            player.sendMessage(ChatColor.AQUA + "초월 성공! (" + getTranscendSignature(target) + " · " + getTranscendDescription(target.getType()) + ")");
        } else {
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.9f, 0.7f);
            player.sendMessage(ChatColor.GOLD + "초월 실패... 장비는 파괴되지 않고 유지됩니다.");
        }
    }

    // ==================== 아이템 생성 / 상점 / 유틸 ====================

    private Attribute attr(String key) { return Registry.ATTRIBUTE.get(NamespacedKey.minecraft(key)); }

    private ItemStack bowOrFallback(Player player, ItemStack handItem) {
        if (handItem != null && handItem.getType() == Material.BOW) return handItem;
        ItemStack main = player.getInventory().getItemInMainHand();
        return (main != null && main.getType() == Material.BOW) ? main : handItem;
    }

    private void buildTemple(Location center) {
        World w = center.getWorld();
        if (w == null) return;
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();

        int radius = 20;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist > radius) continue;
                Material floor = dist > radius - 1.5 ? Material.STONE_BRICKS : Material.DEEPSLATE_TILES;
                if (x == 0 || z == 0 || Math.abs(dist - 10) < 0.7) floor = Material.POLISHED_BLACKSTONE_BRICKS;
                w.getBlockAt(cx + x, cy - 1, cz + z).setType(floor);
                for (int y = 0; y <= 14; y++) {
                    w.getBlockAt(cx + x, cy + y, cz + z).setType(Material.AIR);
                }
                // 외벽 (동서남북은 입구)
                if (dist > radius - 1.0 && Math.abs(x) > 3 && Math.abs(z) > 3) {
                    for (int y = 0; y <= 3; y++) w.getBlockAt(cx + x, cy + y, cz + z).setType(Material.STONE_BRICKS);
                }
            }
        }

        // 큰 기둥 8개
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI / 8 + i * Math.PI / 4;
            int px = cx + (int) Math.round(Math.cos(angle) * 16);
            int pz = cz + (int) Math.round(Math.sin(angle) * 16);
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    for (int y = 0; y <= 10; y++) {
                        w.getBlockAt(px + dx, cy + y, pz + dz).setType(y == 10 ? Material.SHROOMLIGHT : Material.QUARTZ_PILLAR);
                    }
                }
            }
        }

        Location altarLoc = new Location(w, cx, cy, cz);
        altarLoc.getBlock().setType(Material.RESPAWN_ANCHOR);
        w.getBlockAt(cx, cy - 1, cz).setType(Material.SEA_LANTERN);
        altarLocations.add(altarLoc.getBlock().getLocation());

        w.spawnParticle(Particle.TOTEM_OF_UNDYING, altarLoc.clone().add(0.5, 1.5, 0.5), 60, 1.5, 1.0, 1.5, 0.1);
        w.playSound(altarLoc, Sound.BLOCK_BEACON_ACTIVATE, 1.2f, 1.0f);
    }

    private Location buildWoodenShop(Player player) {
        World world = player.getWorld();
        Location base = player.getLocation().getBlock().getLocation();
        Vector forward = player.getLocation().getDirection().setY(0);
        if (forward.lengthSquared() < 1e-4) forward = new Vector(0, 0, 1);
        forward.normalize();
        Vector right = new Vector(-forward.getZ(), 0, forward.getX()).normalize();

        // Center of the 15x11 grand wooden house-shop, placed in front of the player
        Location center = base.clone().add(forward.clone().multiply(7.0));
        int cx = center.getBlockX();
        int cy = base.getBlockY();
        int cz = center.getBlockZ();

        int fx = (int) Math.round(forward.getX());
        int fz = (int) Math.round(forward.getZ());
        int rx = (int) Math.round(right.getX());
        int rz = (int) Math.round(right.getZ());

        // Clear & build 15 (width: -7..7) x 11 (depth: -5..5) x 6 (interior height 5)
        for (int w = -7; w <= 7; w++) {
            for (int d = -5; d <= 5; d++) {
                int bx = cx + rx * w + fx * d;
                int bz = cz + rz * w + fz * d;

                // Floor: oak planks with spruce border pattern
                boolean isOuter = (w == -7 || w == 7 || d == -5 || d == 5);
                boolean isCorner = ((w == -7 || w == 7) && (d == -5 || d == 5));
                boolean isInnerTrim = (Math.abs(w) == 6 || Math.abs(d) == 4);
                world.getBlockAt(bx, cy - 1, bz).setType(
                        (isOuter || isInnerTrim) ? Material.SPRUCE_PLANKS : Material.OAK_PLANKS
                );

                // Clear interior air up to height 8
                for (int h = 0; h <= 8; h++) {
                    world.getBlockAt(bx, cy + h, bz).setType(Material.AIR);
                }

                // Grand peaked spruce roof (height 5..8)
                int roofDist = Math.abs(d);
                int roofY = cy + 5 + Math.max(0, 3 - (roofDist / 2));
                if (roofDist <= 5) {
                    world.getBlockAt(bx, roofY, bz).setType(Material.SPRUCE_PLANKS);
                    // Flat ceiling rim on outer edge
                    if (isOuter) {
                        world.getBlockAt(bx, cy + 5, bz).setType(Material.DARK_OAK_PLANKS);
                    }
                }

                // Walls & pillars (height 0..4)
                if (isCorner) {
                    for (int h = 0; h <= 5; h++) {
                        world.getBlockAt(bx, cy + h, bz).setType(Material.DARK_OAK_LOG);
                    }
                    world.getBlockAt(bx, cy + 6, bz).setType(Material.LANTERN);
                } else if (isOuter) {
                    boolean isDoorway = (d == -5 && w >= -2 && w <= 2);
                    boolean isWindow = (hWindow(w, d));
                    for (int h = 0; h <= 4; h++) {
                        if (isDoorway && h <= 3) {
                            world.getBlockAt(bx, cy + h, bz).setType(Material.AIR);
                        } else if (isWindow && (h == 1 || h == 2 || h == 3)) {
                            world.getBlockAt(bx, cy + h, bz).setType(Material.GLASS_PANE);
                        } else if (h == 0 || h == 4) {
                            world.getBlockAt(bx, cy + h, bz).setType(Material.SPRUCE_PLANKS);
                        } else {
                            world.getBlockAt(bx, cy + h, bz).setType(Material.OAK_PLANKS);
                        }
                    }
                    // Gable fill for side walls
                    if (Math.abs(w) == 7) {
                        for (int h = 5; h < roofY; h++) {
                            world.getBlockAt(bx, cy + h, bz).setType(Material.OAK_PLANKS);
                        }
                    }
                }
            }
        }

        // Elegant wooden counter in front of the NPC
        for (int w = -2; w <= 2; w++) {
            int bx = cx + rx * w + fx * 1;
            int bz = cz + rz * w + fz * 1;
            world.getBlockAt(bx, cy, bz).setType(Material.SPRUCE_PLANKS);
        }

        // Warm interior chandeliers/lanterns
        int[][] lanternCoords = {{-4, -2}, {4, -2}, {-4, 2}, {4, 2}, {0, 0}};
        for (int[] lc : lanternCoords) {
            world.getBlockAt(cx + rx * lc[0] + fx * lc[1], cy + 4, cz + rz * lc[0] + fz * lc[1]).setType(Material.LANTERN);
        }

        // Carpet aisle leading from doorway to counter
        for (int d = -4; d <= 0; d++) {
            for (int w = -1; w <= 1; w++) {
                world.getBlockAt(cx + rx * w + fx * d, cy - 1, cz + rz * w + fz * d).setType(Material.RED_WOOL);
            }
        }

        // Workstations neatly spaced along the back wall (d = 4)
        world.getBlockAt(cx - rx * 4 + fx * 4, cy, cz - rz * 4 + fz * 4).setType(Material.ANVIL);
        world.getBlockAt(cx - rx * 2 + fx * 4, cy, cz - rz * 2 + fz * 4).setType(Material.ENCHANTING_TABLE);
        world.getBlockAt(cx + rx * 2 + fx * 4, cy, cz + rz * 2 + fz * 4).setType(Material.SMITHING_TABLE);
        world.getBlockAt(cx + rx * 4 + fx * 4, cy, cz + rz * 4 + fz * 4).setType(Material.FURNACE);
        world.getBlockAt(cx + rx * 0 + fx * 4, cy, cz + rz * 0 + fz * 4).setType(Material.CRAFTING_TABLE);

        // NPC behind the counter
        Location npcLoc = new Location(world, cx + 0.5 + fx * 2.0, cy, cz + 0.5 + fz * 2.0);
        npcLoc.setYaw(player.getLocation().getYaw() + 180.0f);
        npcLoc.setPitch(0.0f);
        return npcLoc;
    }

    private boolean canUseHomingArrow(Player player, ItemStack bowOrArrow) {
        ItemStack bow = (bowOrArrow != null && bowOrArrow.getType() == Material.BOW)
                ? bowOrArrow
                : player.getInventory().getItemInMainHand();
        if (bow == null || bow.getType() != Material.BOW) return false;
        return getStars(bow) > 0 || isTranscended(bow);
    }

    private boolean canUseSwordWave(Player player) {
        long now = System.currentTimeMillis();
        Long prev = lastSwordWaveMs.get(player.getUniqueId());
        if (prev != null && now - prev < SWORD_WAVE_COOLDOWN_MS) {
            return false;
        }
        lastSwordWaveMs.put(player.getUniqueId(), now);
        return true;
    }

    private boolean checkCooldown(Player p, String key, long ms) {
        UUID id = UUID.nameUUIDFromBytes((p.getUniqueId() + ":" + key).getBytes());
        long now = System.currentTimeMillis();
        Long exp = cooldowns.get(id);
        if (exp != null && now < exp) {
            return false;
        }
        cooldowns.put(id, now + ms);
        return true;
    }

    private void clearShieldCooldownIfMax(Player player) {
        if (getEquippedTenStarShield(player) != null) {
            try {
                player.setCooldown(Material.SHIELD, 0);
            } catch (Throwable ignored) {}
        }
    }

    private void clearStaleAxeLocks(UUID playerId) {
        ActiveAxeThrow oldBoom = activeAxeThrows.get(playerId);
        if (oldBoom != null && (oldBoom.task().isCancelled() || oldBoom.display().isDead())) {
            activeAxeThrows.remove(playerId);
        }
        ActiveVerticalAxe oldVert = activeVerticalAxes.get(playerId);
        if (oldVert != null && (oldVert.task().isCancelled() || !oldVert.display().isValid())) {
            activeVerticalAxes.remove(playerId);
            verticalAxeLocations.remove(playerId);
        }
    }

    private ItemStack cloneWithAmount(ItemStack src, int amount) {
        ItemStack copy = src.clone();
        copy.setAmount(amount);
        return copy;
    }

    private Set<String> collectTotems(Player player) {
        Set<String> ids = new HashSet<>();
        for (ItemStack item : player.getInventory().getContents()) {
            if (item == null || !item.hasItemMeta()) continue;
            String id = item.getItemMeta().getPersistentDataContainer().get(KEY_TOTEM_ID, PersistentDataType.STRING);
            if (id != null) ids.add(id);
        }
        return ids;
    }

    private void confirmExtraRevive(Player player, boolean accept) {
        UUID uuid = player.getUniqueId();
        if (!extraReviveConfirming.add(uuid)) return;
        try {
            UUID token = extraRevivePromptTokens.remove(uuid);
            BukkitTask expiry = extraReviveExpiryTasks.remove(uuid);
            if (expiry != null) expiry.cancel();

            if (token == null) {
                player.sendMessage(Component.text("[불토 10★] 이미 처리되었거나 만료된 선택입니다.", NamedTextColor.GRAY));
                return;
            }
            if (!accept) {
                player.sendMessage(Component.text("[불토 10★] 추가 부활을 취소했습니다.", NamedTextColor.GRAY));
                return;
            }
            if (player.getLevel() < EXTRA_REVIVE_LEVEL_COST) {
                player.sendMessage(Component.text("[불토 10★] 레벨이 부족합니다.", NamedTextColor.RED));
                return;
            }
            player.setLevel(player.getLevel() - EXTRA_REVIVE_LEVEL_COST);
            extraReviveArmed.add(uuid);
            player.sendMessage(Component.text("[불토 10★] 추가 부활 1회가 준비되었습니다!", NamedTextColor.GREEN));
        } finally {
            extraReviveConfirming.remove(uuid);
        }
    }

    private void confirmShieldRepair(Player player, boolean accept) {
        UUID uuid = player.getUniqueId();
        if (!shieldRepairConfirming.add(uuid)) return;
        try {
            UUID token = shieldRepairPromptTokens.remove(uuid);
            BukkitTask expiry = shieldRepairExpiryTasks.remove(uuid);
            if (expiry != null) expiry.cancel();

            if (token == null) {
                player.sendMessage(Component.text("[방패 10★] 이미 처리되었거나 만료된 선택입니다.", NamedTextColor.GRAY));
                return;
            }
            if (!accept) {
                player.sendMessage(Component.text("[방패 10★] 내구도 수리를 취소했습니다.", NamedTextColor.GRAY));
                return;
            }
            if (getEquippedTenStarShield(player) == null) {
                player.sendMessage(Component.text("[방패 10★] 10★ 방패를 장착/소지하고 있어야 합니다.", NamedTextColor.YELLOW));
                return;
            }
            if (player.getLevel() < SHIELD_REPAIR_LEVEL_COST) {
                player.sendMessage(Component.text("[방패 10★] 레벨이 부족합니다.", NamedTextColor.RED));
                return;
            }
            player.setLevel(player.getLevel() - SHIELD_REPAIR_LEVEL_COST);
            int repaired = repairAllInventoryItems(player);
            player.sendMessage(Component.text("[방패 10★] 레벨 " + SHIELD_REPAIR_LEVEL_COST + "을 소모해 전체 아이템(" + repaired + "개)을 수리했습니다!", NamedTextColor.GREEN));
        } finally {
            shieldRepairConfirming.remove(uuid);
        }
    }

    private boolean consumeScroll(Player player, String type) {
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            if (item == null || !item.hasItemMeta()) continue;
            String tag = item.getItemMeta().getPersistentDataContainer().get(scrollTypeKey, PersistentDataType.STRING);
            if (type.equals(tag)) {
                item.setAmount(item.getAmount() - 1);
                if (item.getAmount() <= 0) inv.setItem(i, null);
                return true;
            }
        }
        return false;
    }

    private boolean consumeStardust(Player p, int amount) {
        return consumeTaggedAmount(p, "stardust", amount);
    }

    private boolean consumeTaggedAmount(Player player, String tag, int amount) {
        PlayerInventory inv = player.getInventory();
        int total = 0;
        for (ItemStack it : inv.getContents()) {
            if (it != null && it.hasItemMeta() && tag.equals(it.getItemMeta().getPersistentDataContainer().get(scrollTypeKey, PersistentDataType.STRING))) {
                total += it.getAmount();
            }
        }
        if (total < amount) return false;
        int need = amount;
        for (int i = 0; i < inv.getSize() && need > 0; i++) {
            ItemStack it = inv.getItem(i);
            if (it == null || !it.hasItemMeta()) continue;
            if (!tag.equals(it.getItemMeta().getPersistentDataContainer().get(scrollTypeKey, PersistentDataType.STRING))) continue;
            int take = Math.min(it.getAmount(), need);
            it.setAmount(it.getAmount() - take);
            if (it.getAmount() <= 0) inv.setItem(i, null);
            need -= take;
        }
        return true;
    }

    private ItemStack createChorusFruitItem(int amount) {
        ItemStack item = new ItemStack(Material.CHORUS_FRUIT, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.LIGHT_PURPLE + "" + ChatColor.BOLD + "천둥의 후렴과");
            meta.setLore(List.of(
                    ChatColor.GRAY + "우클릭 시 1분 동안 주변 반경 20칸에",
                    ChatColor.GRAY + "무작위 번개가 내리칩니다. (시프트 10초 유지 시 해제)",
                    ChatColor.DARK_GRAY + "각성 마법서로 강화 가능"
            ));
            meta.getPersistentDataContainer().set(chorusItemKey, PersistentDataType.BYTE, (byte) 1);
            meta.getPersistentDataContainer().set(specialItemKey, PersistentDataType.STRING, "chorus");
            item.setItemMeta(meta);
        }
        return item;
    }

    // ==================== WEAPONS & MOVEMENT SKILLS ====================

    private ItemStack createCustomItem(Material mat, String id, String name, String lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(List.of("§7" + lore));
        meta.getPersistentDataContainer().set(KEY_CUSTOM_ITEM, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createEchoShard(int amount) {
        ItemStack shard = new ItemStack(Material.AMETHYST_SHARD, amount);
        ItemMeta meta = shard.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.AQUA + "초월석");
            meta.setLore(List.of(ChatColor.GRAY + "장비 초월 재료 (강화 단계 무관, 5%, 실패 시 파괴 없음)"));
            meta.getPersistentDataContainer().set(scrollTypeKey, PersistentDataType.STRING, "echo");
            shard.setItemMeta(meta);
        }
        return shard;
    }

    // ==================== HELPERS ====================
    private ItemStack createGuiItem(Material mat, String name, String... lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(Arrays.asList(lore));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createGuideBook() {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        org.bukkit.inventory.meta.BookMeta meta = (org.bukkit.inventory.meta.BookMeta) book.getItemMeta();
        if (meta != null) {
            meta.setTitle("스타포스 가이드북");
            meta.setAuthor("Starforce");
            meta.setGeneration(org.bukkit.inventory.meta.BookMeta.Generation.ORIGINAL);
            meta.addPage(
                    "§6§l[스타포스 가이드 1/5]\n"
                            + "§0• /sf info : 상태 확인\n"
                            + "§0• /sf give <" + String.join("|", GIVE_ITEMS) + ">\n"
                            + "§0• /sf empower : 소모품 각성\n"
                            + "§0• /sf npc : 대장장이 소환\n"
                            + "§0• /sf guide : 가이드북 재지급",
                    "§5§l[무기 10★ & 초월 2/5]\n"
                            + "§0• 검: 흡혈 20%(초월 20%) + 24° 초승달 검기\n"
                            + "§0• 도끼: 투척·돌진·메가점프·강타(초월 낙뢰)\n"
                            + "§0• 삼지창: 번개·감전·급류 대시\n"
                            + "§0• 창: 초음파(40, 반경 7.0, 확률 패널티)\n"
                            + "§0• 활: 상시버프·격자폭발(발광화살 차단)",
                    "§2§l[방어구 10★ & 초월 3/5]\n"
                            + "§0• 투구: 야간투시·수중호흡·포화·정화\n"
                            + "§0• 흉갑: 자동회복(초월 최대체력 100)\n"
                            + "§0• 레깅스: 공중도약(초월 강화)\n"
                            + "§0• 부츠: 낙하면역·Shift 내리찍기·번개충격파",
                    "§1§l[특수장비 10★ 4/5]\n"
                            + "§0• 방패: 쿨타임 제거·80% 반사·1LV 수리\n"
                            + "§0• 불토: 사망 시 [수락(-10LV)/거절] 추가부활\n"
                            + "§0• 엔더진주: 방어막·음파무효화(좌클릭 해제)\n"
                            + "§0• 웹슈터: 강화(1★+) 시 스윙·당기기·새총",
                    "§b§l[소모품·쿨타임 5/5]\n"
                            + "§0• 네더의 별: 최대 64개 중첩, 우클릭 메테오(쿨타임 1분)\n"
                            + "§0• 근두운: NPC 다이아 64개, 다회성·우클릭 회수\n"
                            + "§0• 각성 마법서: 돌 채굴 0.001% 드롭, 소모품 각성"
            );
            book.setItemMeta(meta);
        }
        return book;
    }

    private ItemStack createMagicBookItem(int amount) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = book.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.LIGHT_PURPLE + "각성 마법서");
            meta.setLore(List.of(
                    ChatColor.GRAY + "인벤토리에서 대상 소모품 위에 겹쳐 사용합니다.",
                    ChatColor.AQUA + "대상: 네더의 별 · 발광 화살 · 엔더 진주 · 하얀/발광 양털 · 근두운",
                    ChatColor.YELLOW + "1개 소모 시 소모품 능력 부여"
            ));
            meta.getPersistentDataContainer().set(magicBookKey, PersistentDataType.BYTE, (byte) 1);
            book.setItemMeta(meta);
        }
        return book;
    }

    private ItemStack createNamedMagicItem(Material material, String displayName, String loreLine, int amount, String pdcKey) {
        ItemStack item = new ItemStack(material, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(displayName);
            meta.setLore(List.of(
                    ChatColor.GRAY + loreLine,
                    ChatColor.YELLOW + "일회용"
            ));
            meta.getPersistentDataContainer().set(specialItemKey, PersistentDataType.STRING, pdcKey);
            if (material == Material.NETHER_STAR) {
                meta.setMaxStackSize(64);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createNimbusCloudItem(int amount) {
        ItemStack item = new ItemStack(Material.WHITE_WOOL, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.AQUA + "근두운 (다회성)");
            meta.setLore(List.of(
                    ChatColor.WHITE + "우클릭으로 구름에 탑승하거나 회수합니다.",
                    ChatColor.GRAY + "탑승 중 자유 비행 · 구름 트레일 · 해제 시 낙하 면역",
                    ChatColor.GOLD + "소모되지 않는 전용 근두운 (NPC 다이아 64개)"
            ));
            meta.getPersistentDataContainer().set(nimbusItemKey, PersistentDataType.BYTE, (byte) 1);
            meta.getPersistentDataContainer().set(specialItemKey, PersistentDataType.STRING, "nimbus");
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createRarityGear(Rarity rarity, Random rand) {
        Material[] pool;
        switch (rarity) {
            case RARE:
                pool = new Material[]{
                        Material.IRON_SWORD, Material.IRON_PICKAXE, Material.IRON_AXE, Material.IRON_SHOVEL,
                        Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS
                };
                break;
            case EPIC:
                pool = new Material[]{
                        Material.GOLDEN_HELMET, Material.GOLDEN_CHESTPLATE, Material.GOLDEN_LEGGINGS, Material.GOLDEN_BOOTS
                };
                break;
            case MYTHIC:
                pool = new Material[]{
                        Material.DIAMOND_SWORD, Material.DIAMOND_AXE,
                        Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE, Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS
                };
                break;
            case LEGENDARY:
            default:
                pool = new Material[]{
                        Material.NETHERITE_SWORD, Material.NETHERITE_AXE,
                        Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS
                };
                break;
        }

        ItemStack item = new ItemStack(pool[rand.nextInt(pool.length)]);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(rarity.color + "[" + rarity.label + "] " + item.getType().name().replace("_", " "));
            item.setItemMeta(meta);
        }
        return item;
    }

    private MerchantRecipe createRecipe(ItemStack result, ItemStack ingredient) {
        MerchantRecipe recipe = new MerchantRecipe(result, Integer.MAX_VALUE);
        recipe.setUses(0);
        recipe.setMaxUses(Integer.MAX_VALUE);
        recipe.setExperienceReward(false);
        recipe.addIngredient(ingredient);
        return recipe;
    }

    private ItemStack createRuinedItem(int amount) {
        ItemStack item = new ItemStack(Material.FLINT, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.DARK_RED + "파괴된 잔재");
            meta.setLore(List.of(ChatColor.GRAY + "파괴 장비 잔재 · 분해 시 별가루 1개 · 9개 합치기 가능"));
            meta.getPersistentDataContainer().set(scrollTypeKey, PersistentDataType.STRING, "ruined");
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createSafeguard(int amount) {
        ItemStack item = new ItemStack(Material.QUARTZ, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GOLD + "강화 안정제");
            meta.setLore(List.of(ChatColor.GRAY + "별가루 9개 또는 파괴된 잔재 9개로 합성"));
            meta.getPersistentDataContainer().set(scrollTypeKey, PersistentDataType.STRING, "safeguard");
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createScroll(String type, String displayName, String loreText, int amount) {
        ItemStack scroll = new ItemStack(Material.PAPER, amount);
        ItemMeta meta = scroll.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(displayName);
            meta.setLore(List.of(ChatColor.GRAY + loreText));
            meta.getPersistentDataContainer().set(scrollTypeKey, PersistentDataType.STRING, type);
            scroll.setItemMeta(meta);
        }
        return scroll;
    }

    // ==================== 용광로 분해·합치기 재료 ====================
    private ItemStack createStardust(int amount) {
        ItemStack item = new ItemStack(Material.GLOWSTONE_DUST, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.AQUA + "별가루");
            meta.setLore(List.of(ChatColor.GRAY + "용광로 분해 부산물 · 9개 모으면 강화 안정제 제작"));
            meta.getPersistentDataContainer().set(scrollTypeKey, PersistentDataType.STRING, "stardust");
            item.setItemMeta(meta);
        }
        return item;
    }

    // ==================== 연막탄 & 수류탄 ====================
    private ItemStack createThrowableItem(String type, String name, String desc, int amount) {
        ItemStack item = new ItemStack(Material.SNOWBALL, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(List.of(
                    ChatColor.GRAY + desc,
                    ChatColor.YELLOW + "각성 마법서로 각성해야 투척 가능"
            ));
            meta.getPersistentDataContainer().set(throwableTypeKey, PersistentDataType.STRING, type);
            meta.getPersistentDataContainer().set(specialItemKey, PersistentDataType.STRING, type);
            item.setItemMeta(meta);
        }
        return item;
    }

    // ==========================================
    // 병합된 신규 기능 (타임스탑, 투척물, 삼지창 연쇄번개, 용광로 분해/합성, 보호권 등)
    // ==========================================

    private ItemStack createTimeStopItem(int amount) {
        ItemStack item = new ItemStack(Material.CLOCK, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.AQUA + "" + ChatColor.BOLD + "타임스톱 마법서 (시계)");
            meta.setLore(List.of(
                    ChatColor.GRAY + "우클릭으로 사용",
                    ChatColor.GRAY + "1회용 · 반경 30블록 · 10초 무딜 정지",
                    ChatColor.GRAY + "시전자 외 이동/투사체/낙하/대시 차단",
                    ChatColor.DARK_GRAY + "쿨타임 5분 · 중첩 방지"
            ));
            meta.getPersistentDataContainer().set(specialItemKey, PersistentDataType.STRING, "timestop");
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createTotem(TotemType type) {
        ItemStack item = new ItemStack(Material.TOTEM_OF_UNDYING);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(type.rarity.color + "[" + type.rarity.label + "] " + type.displayName);
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + type.description,
                    type.rarity.color + "등급: " + type.rarity.label
            ));
            meta.getPersistentDataContainer().set(KEY_TOTEM_ID, PersistentDataType.STRING, type.name());
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            item.setItemMeta(meta);
        }
        return item;
    }

    // ==================== 토템 & 웨이브 시스템 ====================

    private ItemStack createTotemItem(String id) {
        if (!TOTEM_IDS.contains(id)) return null;
        Material mat = switch (id) {
            case "wind", "leap", "haste", "aqua", "lantern", "abundance" -> Material.FEATHER;
            case "ward", "recovery" -> Material.AMETHYST_SHARD;
            case "weapon1", "armor1", "range1" -> Material.ECHO_SHARD;
            case "absorption", "execution", "purification", "attraction" -> Material.HEART_OF_THE_SEA;
            default -> Material.TOTEM_OF_UNDYING;
        };
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GOLD + "[토템] " + id.toUpperCase(Locale.ROOT));
            meta.setLore(List.of(
                    ChatColor.GRAY + "소지 시 고유 효과 적용",
                    ChatColor.DARK_GRAY + "20칸 무효화(NULL) 영역 내에서는 정지"
            ));
            meta.getPersistentDataContainer().set(totemIdKey, PersistentDataType.STRING, id);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createWeaponItem(Material mat, String type, String name, String lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(List.of("§7" + lore));
        meta.getPersistentDataContainer().set(KEY_WEAPON_TYPE, PersistentDataType.STRING, type);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createWebShooterItem(int amount) {
        ItemStack item = new ItemStack(Material.COBWEB, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.WHITE + "" + ChatColor.BOLD + "스파이더 웹슈터");
            meta.setLore(List.of(
                    ChatColor.GRAY + "강화(1★+ 또는 초월) 시 발사·스윙 가능",
                    ChatColor.GRAY + "좌클릭: 근접 타격 데미지 + 감속",
                    ChatColor.GRAY + "우클릭: 블록에 거미줄 발사 & 스윙",
                    ChatColor.GRAY + "Shift 유지: 당겨서 끌려감",
                    ChatColor.GRAY + "재우클릭: 줄을 끊고 새총처럼 도약"
            ));
            meta.getPersistentDataContainer().set(webShooterKey, PersistentDataType.BYTE, (byte) 1);
            meta.getPersistentDataContainer().set(specialItemKey, PersistentDataType.STRING, "webshooter");
            item.setItemMeta(meta);
        }
        return item;
    }

    private void dashTowardThrownAxe(Player player, Location targetLoc) {
        UUID playerId = player.getUniqueId();
        Location from = player.getLocation();
        if (targetLoc == null || targetLoc.getWorld() == null || !targetLoc.getWorld().equals(from.getWorld())) {
            stopAxeArriveWatcher(playerId);
            return;
        }

        axeDashPendingRecall.add(playerId);
        axeWarpFallImmune.add(playerId);
        bootAlwaysSlamFallImmune.add(playerId);
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 120, 0, false, false, false));
        player.setFireTicks(0);

        Vector toAxeInit = targetLoc.toVector().subtract(from.toVector());
        double distInit = toAxeInit.length();
        Location lookLoc = from.clone();
        if (distInit > 0.1) {
            Vector dirInit = toAxeInit.clone().normalize();
            lookLoc.setDirection(dirInit);
            player.teleport(lookLoc);
            player.setSwimming(true);
            player.setGliding(true);
            double speed = Math.min(4.2, Math.max(2.1, distInit * 0.32));
            Vector kick = dirInit.multiply(speed);
            kick.setY(Math.max(kick.getY(), 0.35));
            player.setVelocity(kick);
        }

        player.getWorld().playSound(from, Sound.ITEM_TRIDENT_RIPTIDE_3, 1.2f, 1.15f);
        player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, from.clone().add(0, 1.0, 0), 4, 0.5, 0.3, 0.5, 0.05);
        player.getWorld().spawnParticle(Particle.FLAME, from.clone().add(0, 0.8, 0), 16, 0.4, 0.4, 0.4, 0.12);

        BukkitTask old = axeArriveWatchTasks.remove(playerId);
        if (old != null) old.cancel();

        BukkitTask watch = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            int ticks = 0;

            @Override
            public void run() {
                ticks++;
                Player owner = Bukkit.getPlayer(playerId);
                Location axeLoc = verticalAxeLocations.get(playerId);
                if (axeLoc == null) {
                    ActiveVerticalAxe act = activeVerticalAxes.get(playerId);
                    if (act != null && act.display().isValid()) axeLoc = act.display().getLocation();
                }
                if (owner == null || !owner.isOnline() || !axeDashPendingRecall.contains(playerId) || axeLoc == null || ticks > 45) {
                    stopAxeArriveWatcher(playerId);
                    return;
                }
                if (!owner.getWorld().equals(axeLoc.getWorld())) return;

                Location cur = owner.getLocation();
                Vector toAxe = axeLoc.toVector().subtract(cur.toVector());
                double distSq = toAxe.lengthSquared();

                if (distSq <= AXE_ARRIVE_RADIUS_SQ || ticks >= 25) {
                    stopAxeArriveWatcher(playerId);
                    verticalAxeLocations.remove(playerId);
                    owner.setSwimming(false);
                    owner.setGliding(false);
                    recallVerticalAxe(playerId, true);
                    triggerAxeSlam(owner, owner.getLocation());
                    Vector finishVel = owner.getLocation().getDirection().normalize().multiply(1.1);
                    finishVel.setY(Math.max(0.28, finishVel.getY() + 0.15));
                    owner.setVelocity(finishVel);
                    return;
                }

                double d = Math.sqrt(distSq);
                if (d > 0.1) {
                    Vector pull = toAxe.normalize().multiply(Math.min(4.0, Math.max(2.0, d * 0.38)));
                    pull.setY(Math.max(pull.getY(), 0.2));
                    owner.setSwimming(true);
                    owner.setGliding(true);
                    owner.setFallDistance(0f);
                    owner.setFireTicks(0);
                    owner.setVelocity(pull);
                    if (d <= 6.5) {
                        Location snap = axeLoc.clone().subtract(0, 0.5, 0);
                        snap.setYaw(owner.getLocation().getYaw());
                        snap.setPitch(owner.getLocation().getPitch());
                        owner.teleport(snap);
                    }
                    owner.getWorld().spawnParticle(Particle.FLAME, cur.clone().add(0, 0.8, 0), 6, 0.3, 0.3, 0.3, 0.08);
                    owner.getWorld().spawnParticle(Particle.CLOUD, cur.clone().add(0, 0.8, 0), 4, 0.25, 0.25, 0.25, 0.04);
                }
            }
        }, 1L, 1L);
        axeArriveWatchTasks.put(playerId, watch);
    }

    private void fillBorder(Inventory gui, Material pane) {
        ItemStack glass = new ItemStack(pane);
        ItemMeta meta = glass.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            glass.setItemMeta(meta);
        }
        for (int i = 0; i < gui.getSize(); i++) {
            gui.setItem(i, glass);
        }
    }

    private List<String> filterPrefix(List<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String opt : options) {
            if (opt.toLowerCase(Locale.ROOT).startsWith(lower)) result.add(opt);
        }
        return result;
    }

    private ItemStack findSpectralArrowStack(Player player) {
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            if (item != null && item.getType() == Material.SPECTRAL_ARROW && item.getAmount() > 0) {
                return item;
            }
        }
        return null;
    }

    private String formatSignature(String playerName, String customSig) {
        return (customSig == null || customSig.isBlank()) ? playerName : customSig;
    }

    private int getDecompositionStardustYield(ItemStack item) {
        if (isTranscended(item)) return -1;
        String key = item.hasItemMeta() ? item.getItemMeta().getPersistentDataContainer().get(scrollTypeKey, PersistentDataType.STRING) : null;
        if ("ruined".equals(key)) return 1;
        int stars = getStars(item);
        if (stars >= 10) return 10;
        if (stars >= 8) return 5;
        if (stars >= 6) return 4;
        if (stars >= 3) return 2;
        return 1;
    }

    private int getEnchantLines(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 1;
        ItemMeta meta = item.getItemMeta();
        int savedLines = meta.getPersistentDataContainer().getOrDefault(enchantLinesKey, PersistentDataType.INTEGER, 1);
        int currentEnchants = meta.getEnchants().size();
        return Math.min(MAX_ENCHANT_LINES, Math.max(1, Math.max(savedLines, currentEnchants)));
    }

    private List<Enchantment> getEnchantPool(ItemStack item) {
        List<Enchantment> pool = new ArrayList<>();
        for (Enchantment ench : Registry.ENCHANTMENT) {
            if (INCLUDE_CURSED_ENCHANTS || !ench.isCursed()) {
                pool.add(ench);
            }
        }
        return pool;
    }

    private ItemStack getEquippedTenStarShield(Player player) {
        PlayerInventory inv = player.getInventory();
        ItemStack main = inv.getItemInMainHand();
        if (main.getType() == Material.SHIELD && getStars(main) >= MAX_STARSSS) return main;
        ItemStack off = inv.getItemInOffHand();
        if (off.getType() == Material.SHIELD && getStars(off) >= MAX_STARSSS) return off;
        return null;
    }

    private TotemType getHeldTotem(Player p) {
        ItemStack off = p.getInventory().getItemInOffHand();
        if (off != null && off.hasItemMeta()) {
            String id = off.getItemMeta().getPersistentDataContainer().get(KEY_TOTEM_ID, PersistentDataType.STRING);
            if (id != null) {
                try { return TotemType.valueOf(id); } catch (IllegalArgumentException ignored) {}
            }
        }
        return null;
    }

    private Set<String> getHeldTotems(Player player) {
        Set<String> found = new HashSet<>();
        for (ItemStack it : player.getInventory().getContents()) {
            String id = getTotemId(it);
            if (id != null && !"null".equals(id)) found.add(id);
        }
        return found;
    }

    private String getItemDisplayName(ItemStack item) {
        if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) return item.getItemMeta().getDisplayName();
        return item.getType().name();
    }

    private double getMaxHealthSafe(Player player) {
        Attribute maxHpAttr = attr("max_health");
        if (maxHpAttr == null) return 20.0;
        AttributeInstance inst = player.getAttribute(maxHpAttr);
        return inst != null ? inst.getValue() : 20.0;
    }

    private double getMaxHealthSafeEntity(LivingEntity e) {
        Attribute a = attr("max_health");
        return (a != null && e.getAttribute(a) != null) ? Objects.requireNonNull(e.getAttribute(a)).getValue() : 20.0;
    }

    private float getNimbusFlySpeed(Player player, UUID id, boolean empowered) {
        float baseSpeed = Math.max(0.05f, nimbusPreviousFlySpeed.getOrDefault(id, player.getFlySpeed()));
        float normalScaled = baseSpeed * 3.0f * 0.25f;
        float finalSpeed = empowered ? normalScaled * 2.0f : normalScaled;
        return Math.max(0.05f, Math.min(1.0f, finalSpeed));
    }

    private double[] getRateForItem(Material type, int stars) {
        int idx = Math.max(0, Math.min(RATES.length - 1, stars));
        double[] base = RATES[idx];
        if (!isSpear(type)) return base;

        double success = Math.max(0.05, base[0] * SPEAR_SUCCESS_MULTIPLIER);
        double destroy = Math.min(0.95, base[1]);
        if (success + destroy > 0.99) {
            success = Math.max(0.05, 0.99 - destroy);
        }
        return new double[]{success, destroy};
    }

    private int getRemainingWaveMobs() {
        waveMobs.removeIf(id -> {
            Entity e = Bukkit.getEntity(id);
            return e == null || !e.isValid() || e.isDead();
        });
        return waveMobs.size();
    }

    private int getStarforce(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        return item.getItemMeta().getPersistentDataContainer().getOrDefault(KEY_STARFORCE, PersistentDataType.INTEGER, 0);
    }

    private int getStars(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        return item.getItemMeta().getPersistentDataContainer().getOrDefault(starKey, PersistentDataType.INTEGER, 0);
    }

    private String getThrowableType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(throwableTypeKey, PersistentDataType.STRING);
    }

    private int getTotemCharges(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        return item.getItemMeta().getPersistentDataContainer().getOrDefault(totemChargesKey, PersistentDataType.INTEGER, 0);
    }

    private String getTotemId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(totemIdKey, PersistentDataType.STRING);
    }

    private String getTranscendDescription(Material type) {
        String name = type.name();
        if (type == Material.COBWEB) return "근접 타격 밸런스 + 스윙/끌려가기/해제 충격파";
        if (name.endsWith("_SWORD")) return "흡혈량 30% 상승 + 24° 초승달 검기(타격/우클릭)";
        if (name.endsWith("_AXE")) return "투척 번개 낙뢰 + 화염 내리찍기/폭발 강화";
        if (name.equals("MACE")) return "철퇴 공격력·공격속도 대폭 강화";
        if (type == Material.TRIDENT) return "번개(18) · 궤적 감전(9) · 토르 급류 대시 강화";
        if (isPlainSpear(type)) return "워든 초음파(40) · 관통 돌진(Shift+우클릭) · 지면 꽂기 충격 고리 강화";
        if (type == Material.BOW) return "25발 격자 폭발 화살 발사 (발광 화살 발사 차단)";
        if (type == Material.SPECTRAL_ARROW) return "발광 화살(유도/폭발) 피해·범위 강화";
        if (isFurnaceType(type)) return "10★+ 상시 무한 화염저항·성급속도";
        if (type == Material.ENDER_PEARL) return "방어막 반경·밀어내기 강화 + 음파 무효화 (좌클릭 시 해제, 소모품)";
        if (type == Material.SHIELD) return "쿨타임 제거 · 반사 강화 · 수리 확인 질문";
        if (type == Material.TOTEM_OF_UNDYING) return "사망 시 채팅 [수락(-10LV)/거절]으로 추가 부활 선택";
        if (type == Material.NETHER_STAR) return "더 큰 범위 폭발 + 블록 파괴 + 화염 생성 (시전자 무적)";
        if (name.endsWith("_PICKAXE")) return "3x3 범위 채굴 · 채굴 효율 강화";
        if (name.endsWith("_HELMET")) return "항시 야간투시 · 수중호흡 · 포화 · 디버프 해제";
        if (name.endsWith("_CHESTPLATE")) return "최대 체력 100(하트 50개) + 자동 회복";
        if (name.endsWith("_LEGGINGS")) return "공중 도약 강화 · 방어/넉백 추가 상승";
        if (name.endsWith("_BOOTS")) return "초월 질주 · 광역 번개 충격파 강화";
        return "초월 각성 효과 적용";
    }

    private String getTranscendSignature(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(transcendSigKey, PersistentDataType.STRING);
    }

    private double getWebMaxRange(int stars, boolean transcended) {
        double base = WEB_BASE_RANGE + stars * 7.0;
        if (stars >= MAX_STARSSS) base += 60.0;
        if (transcended) base += 40.0;
        return base;
    }

    private double getWebMeleeDamage(ItemStack item) {
        int stars = getStars(item);
        boolean transcended = isTranscended(item);
        double dmg = 3.0 + stars * 1.4;
        if (stars >= MAX_STARSSS) dmg += 4.0;
        if (transcended) dmg += 8.0;
        return dmg;
    }

    private void giveGuideBook(Player player, boolean force) {
        if (player == null || !player.isOnline()) return;
        Byte received = player.getPersistentDataContainer().get(guideBookKey, PersistentDataType.BYTE);
        if (!force && received != null && received == (byte) 1) return;

        player.getPersistentDataContainer().set(guideBookKey, PersistentDataType.BYTE, (byte) 1);
        HashMap<Integer, ItemStack> overflow = player.getInventory().addItem(createGuideBook());
        for (ItemStack extra : overflow.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), extra);
        }
        player.sendMessage(ChatColor.AQUA + "[스타포스] 전체 규칙이 담긴 가이드북이 지급되었습니다.");
    }

    private void giveVerticalAxeItem(Player player, ActiveVerticalAxe active) {
        ItemStack toReturn = active.item().clone();
        toReturn.setAmount(1);

        PlayerInventory inv = player.getInventory();
        ItemStack cur = inv.getItem(active.slot());
        if (cur == null || cur.getType().isAir()) {
            inv.setItem(active.slot(), toReturn);
            player.updateInventory();
            return;
        }

        HashMap<Integer, ItemStack> overflow = inv.addItem(toReturn);
        for (ItemStack drop : overflow.values()) {
            if (drop != null && !drop.getType().isAir()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
        player.updateInventory();
    }

    private boolean hWindow(int w, int d) {
        if (Math.abs(w) == 7 && (d == -2 || d == -1 || d == 1 || d == 2)) return true;
        if (d == 5 && (Math.abs(w) == 3 || Math.abs(w) == 4)) return true;
        if (d == -5 && (Math.abs(w) == 4 || Math.abs(w) == 5)) return true;
        return false;
    }

    private boolean handleEnhance(Player player, ItemStack item) {
        int currentStars = getStars(item);
        if (currentStars >= MAX_STARSSS) {
            player.sendMessage(ChatColor.GOLD + "이미 최대 성급(" + MAX_STARSSS + "★)입니다.");
            return false;
        }

        double[] rate = getRateForItem(item.getType(), currentStars);
        double roll = ThreadLocalRandom.current().nextDouble();

        if (roll < rate[0]) {
            int nextStars = currentStars + 1;
            setStarsAndStats(item, nextStars);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.3f);
            player.sendMessage(ChatColor.GREEN + "[스타포스] 강화 성공! (" + currentStars + "★ → " + nextStars + "★)");
            if (nextStars >= 8) {
                Bukkit.broadcastMessage(ChatColor.GOLD + "[알림] " + player.getName() + "님이 " + nextStars + "★ 강화에 성공했습니다!");
            }
            return false;
        } else if (consumeScroll(player, "safeguard")) {
            player.playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1f, 1.1f);
            player.sendMessage(ChatColor.GOLD + "[강화 안정제] 강화는 실패했지만 안정제 1개를 쓰고 " + currentStars + "★를 지켰습니다!");
            return false;
        } else if (roll < rate[0] + rate[1]) {
            String itemName = item.getType().name();
            player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_BREAK_BLOCK, 1f, 0.7f);
            Bukkit.broadcastMessage(ChatColor.DARK_RED + "[파괴] " + ChatColor.RED + player.getName() + "님의 " + currentStars + "★ " + itemName + " 장비가 파괴되었습니다!");
            return true;
        } else {
            int nextStars = Math.max(0, currentStars - 1);
            setStarsAndStats(item, nextStars);
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 0.8f);
            player.sendMessage(ChatColor.RED + "[스타포스] 강화 실패! (" + currentStars + "★ → " + nextStars + "★)");
            return false;
        }
    }

    private void handleRaidCmd(Player player, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("stop")) {
            RaidSession old = activeRaids.remove(player.getUniqueId());
            if (old != null) {
                old.cleanup();
                player.sendMessage(ChatColor.YELLOW + "진행 중인 레이드를 중단했습니다.");
            }
            return;
        }
        startRaid(player, player.getLocation().clone());
    }

    private void handleReroll(Player player, ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        int currentLines = getEnchantLines(item);
        if (currentLines < MAX_ENCHANT_LINES && ThreadLocalRandom.current().nextDouble() < LINE_EXPAND_CHANCE) {
            currentLines++;
            player.sendMessage(ChatColor.GOLD + "✦ 대박! 인챈트 줄이 영구적으로 " + currentLines + "줄로 늘어났습니다!");
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.4f);
        }
        meta.getPersistentDataContainer().set(enchantLinesKey, PersistentDataType.INTEGER, currentLines);

        for (Enchantment ench : new ArrayList<>(meta.getEnchants().keySet())) {
            meta.removeEnchant(ench);
        }

        List<Enchantment> pool = getEnchantPool(item);
        if (pool.isEmpty()) {
            player.sendMessage(ChatColor.RED + "마법부여 옵션을 굴릴 수 없는 아이템입니다.");
            return;
        }

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        int count = Math.min(currentLines, pool.size());
        Collections.shuffle(pool, rng);

        for (int i = 0; i < count; i++) {
            Enchantment chosen = pool.get(i);
            int level = rng.nextInt(1, chosen.getMaxLevel() + 1);
            meta.addEnchant(chosen, level, true);
        }

        item.setItemMeta(meta);
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1f, 1.2f);
        player.sendMessage(ChatColor.LIGHT_PURPLE + "[마법부여] " + ChatColor.WHITE + "옵션이 재설정되었습니다! (현재 " + currentLines + "줄)");
    }

    private void handleSafeZoneCmd(Player player, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("clear")) {
            safeZones.remove(player.getUniqueId());
            player.sendMessage(ChatColor.YELLOW + "안전구역이 해제되었습니다.");
            return;
        }
        safeZones.put(player.getUniqueId(), player.getLocation().clone());
        player.sendMessage(ChatColor.GREEN + "현재 위치 기준 반경 " + SAFE_ZONE_RADIUS + "블록 안전구역이 설정되었습니다.");
    }

    private void handleSfItemCmd(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(ChatColor.GOLD + "사용법: /sfitem <cloud|web|clock|grenade|lightning|bow|blade|trident|spear|axe|yondu|stardust>");
            return;
        }
        ItemStack created = switch (args[0].toLowerCase(Locale.ROOT)) {
            case "cloud" -> createCustomItem(Material.WHITE_WOOL, "CLOUD", "§f§l근두운", "우클릭 시 하늘을 가로지릅니다.");
            case "web" -> createCustomItem(Material.COBWEB, "WEB_SHOOTER", "§c§l웹슈터", "우클릭 시 대상을 속박하고 이동합니다.");
            case "clock" -> createCustomItem(Material.CLOCK, "TIME_CLOCK", "§e§l타임스톱 시계", "우클릭 시 주변 시간을 정지합니다.");
            case "grenade" -> createCustomItem(Material.FIRE_CHARGE, "GRENADE", "§6§l수류탄", "우클릭 시 투척 후 폭발합니다.");
            case "lightning" -> createCustomItem(Material.LIGHTNING_ROD, "LIGHTNING_ORB", "§b§l번개 구슬", "우클릭 시 낙뢰를 소환합니다.");
            case "bow" -> createWeaponItem(Material.BOW, "PATTERN_BOW", "§d§l패턴 활", "다중 투사체 패턴 발사");
            case "blade" -> createWeaponItem(Material.NETHERITE_SWORD, "SWORD_WAVE", "§b§l검기 대검", "우클릭 시 참격 검기 발사");
            case "trident" -> createWeaponItem(Material.TRIDENT, "STORM_TRIDENT", "§3§l폭풍 삼지창", "낙뢰 연쇄 타격");
            case "spear" -> createWeaponItem(Material.END_ROD, "SONIC_SPEAR", "§a§l음파 창", "관통 음파 충격파");
            case "axe" -> createWeaponItem(Material.NETHERITE_AXE, "BOOMERANG_AXE", "§6§l투척 도끼", "좌클릭 부메랑 / 우클릭 수직 강타");
            case "yondu" -> createWeaponItem(Material.ARROW, "YONDU_ARROW", "§9§l욘두 화살", "적을 추적하며 연속 타격");
            case "stardust" -> createStardust(5);
            default -> null;
        };
        if (created == null) {
            player.sendMessage(ChatColor.RED + "알 수 없는 아이템 코드입니다.");
            return;
        }
        player.getInventory().addItem(created);
        player.sendMessage(ChatColor.GREEN + "지급됨: " + created.getItemMeta().getDisplayName());
    }

    private void handleStarforceCmd(Player player, String[] args) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR) {
            player.sendMessage(ChatColor.RED + "손에 강화할 아이템을 들어주세요.");
            return;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("transcend")) {
            attemptTranscend(player, item);
            return;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("enchant")) {
            attemptEnchant(player, item);
            return;
        }
        attemptStarforce(player, item);
    }

    private void handleWaveCommand(Player p, String[] args) {
        if (args.length < 2) {
            p.sendMessage(ChatColor.YELLOW + "사용법: /sf wave <start [1~10]|stop|status>");
            return;
        }
        switch (args[1].toLowerCase()) {
            case "start":
                int stage = (args.length >= 3) ? Math.max(1, Math.min(10, parseInt(args[2], 1))) : 1;
                startWave(p, p.getLocation(), stage);
                break;
            case "stop":
                stopWave(true);
                p.sendMessage(ChatColor.YELLOW + "[웨이브] 강제 종료되었습니다.");
                break;
            case "status":
                p.sendMessage(ChatColor.GOLD + "[웨이브 상태] 진행 중: " + waveActive
                        + " | 현재 단계: " + currentWaveStage
                        + " | 남은 몬스터: " + activeWaveMobs.size());
                break;
        }
    }

    private boolean hasMaxStarLeggings(Player player) {
        ItemStack leggings = player.getInventory().getLeggings();
        return leggings != null
                && leggings.getType().name().endsWith("_LEGGINGS")
                && getStars(leggings) >= MAX_STARSSS;
    }

    private boolean hasTenStarBow(Player player) {
        PlayerInventory inv = player.getInventory();
        ItemStack main = inv.getItemInMainHand();
        ItemStack off = inv.getItemInOffHand();
        return (main != null && main.getType() == Material.BOW && getStars(main) >= MAX_STARSSS)
                || (off != null && off.getType() == Material.BOW && getStars(off) >= MAX_STARSSS);
    }

    private boolean hasTenStarFurnace(Player player) {
        PlayerInventory inv = player.getInventory();
        ItemStack main = inv.getItemInMainHand();
        ItemStack off = inv.getItemInOffHand();
        if (main != null && isFurnaceType(main.getType()) && getStars(main) >= MAX_STARSSS) return true;
        if (off != null && isFurnaceType(off.getType()) && getStars(off) >= MAX_STARSSS) return true;
        for (ItemStack item : inv.getContents()) {
            if (item != null && isFurnaceType(item.getType()) && getStars(item) >= MAX_STARSSS) {
                return true;
            }
        }
        return false;
    }

    private boolean isChorusFruitItem(ItemStack item) {
        if (item == null || item.getType() != Material.CHORUS_FRUIT || !item.hasItemMeta()) return false;
        Byte tag = item.getItemMeta().getPersistentDataContainer().get(chorusItemKey, PersistentDataType.BYTE);
        return tag != null && tag == (byte) 1;
    }

    private boolean isConsumableBookTarget(ItemStack item) {
        if (item == null || item.getType().isAir()) return false;
        Material type = item.getType();
        return type == Material.NETHER_STAR
                || type == Material.ENDER_PEARL
                || type == Material.SPECTRAL_ARROW
                || isNimbusCloudItem(item)
                || isChorusFruitItem(item);
    }

    private boolean isConsumableEmpowered(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Byte tag = item.getItemMeta().getPersistentDataContainer().get(consumableEmpoweredKey, PersistentDataType.BYTE);
        return tag != null && tag == (byte) 1;
    }

    private boolean isEnhanceable(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        String name = item.getType().name();
        return name.endsWith("_SWORD") || name.endsWith("_AXE") || name.endsWith("_HELMET")
                || name.endsWith("_CHESTPLATE") || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS");
    }

    private boolean isFurnaceType(Material type) {
        return type == Material.FURNACE || type == Material.BLAST_FURNACE || type == Material.SMOKER;
    }

    private boolean isMagicBookItem(ItemStack item) {
        if (item == null || item.getType() != Material.ENCHANTED_BOOK || !item.hasItemMeta()) return false;
        Byte tag = item.getItemMeta().getPersistentDataContainer().get(magicBookKey, PersistentDataType.BYTE);
        return tag != null && tag == (byte) 1;
    }

    private boolean isNimbusCloudItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Byte tag = item.getItemMeta().getPersistentDataContainer().get(nimbusItemKey, PersistentDataType.BYTE);
        return tag != null && tag == (byte) 1;
    }

    private boolean isNullTotemActive(Location loc, double radius) {
        if (loc == null || loc.getWorld() == null) return false;
        double r2 = radius * radius;
        for (Player p : loc.getWorld().getPlayers()) {
            if (p.getLocation().distanceSquared(loc) > r2) continue;
            if ("null".equals(getTotemId(p.getInventory().getItemInMainHand()))
                    || "null".equals(getTotemId(p.getInventory().getItemInOffHand()))) {
                return true;
            }
        }
        return false;
    }

    private boolean isPlainSpear(Material type) {
        String name = type.name();
        return name.endsWith("_SPEAR") || name.equals("SPEAR");
    }

    private boolean isSpear(Material type) {
        return type == Material.TRIDENT || isPlainSpear(type);
    }

    private boolean isStardust(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(KEY_STARDUST, PersistentDataType.INTEGER);
    }

    private boolean isStoneType(Material mat) {
        if (mat == null) return false;
        String n = mat.name();
        return n.equals("STONE")
                || n.equals("COBBLESTONE")
                || n.equals("MOSSY_COBBLESTONE")
                || n.equals("SMOOTH_STONE")
                || n.equals("DEEPSLATE")
                || n.equals("COBBLED_DEEPSLATE")
                || n.equals("GRANITE")
                || n.equals("POLISHED_GRANITE")
                || n.equals("DIORITE")
                || n.equals("POLISHED_DIORITE")
                || n.equals("ANDESITE")
                || n.equals("POLISHED_ANDESITE")
                || n.equals("TUFF")
                || n.equals("CALCITE")
                || n.equals("BASALT")
                || n.equals("SMOOTH_BASALT")
                || n.equals("BLACKSTONE")
                || n.equals("SANDSTONE")
                || n.equals("RED_SANDSTONE")
                || n.equals("END_STONE");
    }

    private boolean isTargetEquipment(Material type) {
        String name = type.name();
        return name.endsWith("_SWORD")
                || name.endsWith("_AXE")
                || name.endsWith("_PICKAXE")
                || name.endsWith("_SHOVEL")
                || name.endsWith("_HOE")
                || name.endsWith("_HELMET")
                || name.endsWith("_CHESTPLATE")
                || name.endsWith("_LEGGINGS")
                || name.endsWith("_BOOTS")
                || name.equals("MACE")
                || isSpear(type)
                || isFurnaceType(type)
                || type == Material.BOW
                || type == Material.CROSSBOW
                || type == Material.SHIELD
                || type == Material.TOTEM_OF_UNDYING
                || type == Material.COBWEB;
    }

    private boolean isTimeStopItem(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return false;
        String special = item.getItemMeta().getPersistentDataContainer().get(specialItemKey, PersistentDataType.STRING);
        return "timestop".equals(special)
                || "TIME_CLOCK".equals(item.getItemMeta().getPersistentDataContainer().get(KEY_CUSTOM_ITEM, PersistentDataType.STRING));
    }

    private boolean isTranscended(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Byte val = item.getItemMeta().getPersistentDataContainer().get(transcendKey, PersistentDataType.BYTE);
        return val != null && val == (byte) 1;
    }

    private boolean isWebShooterEnhanced(ItemStack item) {
        return isWebShooterItem(item) && (getStars(item) > 0 || isTranscended(item));
    }

    private boolean isWebShooterItem(ItemStack item) {
        if (item == null || item.getType() != Material.COBWEB || !item.hasItemMeta()) return false;
        Byte tag = item.getItemMeta().getPersistentDataContainer().get(webShooterKey, PersistentDataType.BYTE);
        return tag != null && tag == (byte) 1;
    }

    private boolean isYonduArrowItem(ItemStack item) {
        if (item == null || item.getType().isAir()) return false;
        if (item.getType() == Material.SPECTRAL_ARROW) return true;
        if (item.hasItemMeta()) {
            String special = item.getItemMeta().getPersistentDataContainer().get(specialItemKey, PersistentDataType.STRING);
            if ("spectral_arrow".equals(special) || "yondubas".equals(special) || "yondu_arrow".equals(special)) return true;
            String name = item.getItemMeta().getDisplayName();
            if (name != null && (name.contains("유도 화살") || name.contains("유도화살") || name.contains("유도바스"))) return true;
        }
        return false;
    }

    private String joinSignatureArgs(String[] args, int startIdx, String fallback) {
        if (args.length <= startIdx) return fallback;
        return String.join(" ", Arrays.copyOfRange(args, startIdx, args.length)).trim();
    }

    private void launchAxeBoomerang(Player player, ItemStack axe, int slot) {
        ItemStack snapshot = axe.clone();
        snapshot.setAmount(1);
        player.getInventory().setItem(slot, new ItemStack(Material.AIR));
        player.updateInventory();

        Location start = player.getEyeLocation().clone().add(player.getLocation().getDirection().multiply(0.8));
        Vector dir = player.getLocation().getDirection().normalize();
        World world = start.getWorld();
        if (world == null) {
            player.getInventory().setItem(slot, snapshot);
            return;
        }

        ItemDisplay display = world.spawn(start, ItemDisplay.class, d -> {
            d.setItemStack(snapshot);
            d.setTransformation(new Transformation(
                    new Vector3f(0, 0, 0),
                    new AxisAngle4f(0, 0, 1, 0),
                    new Vector3f(1.3f, 1.3f, 1.3f),
                    new AxisAngle4f(0, 0, 1, 0)
            ));
            d.setInterpolationDuration(1);
        });

        final UUID playerId = player.getUniqueId();
        final Set<UUID> hitOut = new HashSet<>();
        final Set<UUID> hitBack = new HashSet<>();

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            int tick = 0;
            boolean returning = false;
            boolean exploded = false;

            @Override
            public void run() {
                Player owner = Bukkit.getPlayer(playerId);
                if (owner == null || owner.isDead() || !owner.isOnline() || display.isDead()) {
                    recallAxeThrow(playerId, true);
                    return;
                }

                tick++;
                Location cur = display.getLocation();
                float angle = tick * 0.95f;
                display.setTransformation(new Transformation(
                        new Vector3f(0, 0, 0),
                        new AxisAngle4f(angle, 0, 1, 0),
                        new Vector3f(1.3f, 1.3f, 1.3f),
                        new AxisAngle4f(0, 0, 1, 0)
                ));

                cur.getWorld().spawnParticle(Particle.FLAME, cur, 8, 0.25, 0.25, 0.25, 0.04);
                cur.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, cur, 4, 0.15, 0.15, 0.15, 0.02);

                if (!returning) {
                    Location next = cur.clone().add(dir.clone().multiply(2.45));
                    Block block = next.getBlock();
                    boolean hitBlock = !block.isPassable();
                    double traveled = next.distance(start);

                    if (hitBlock && !exploded) {
                        exploded = true;
                        triggerAxeImpactExplosion(owner, cur);
                        returning = true;
                    } else if (traveled >= AXE_BOOMERANG_RANGE || tick > 42) {
                        returning = true;
                    } else {
                        display.teleport(next);
                    }

                    for (Entity e : cur.getWorld().getNearbyEntities(cur, 1.8, 1.8, 1.8)) {
                        if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(playerId)) continue;
                        if (!hitOut.add(target.getUniqueId())) continue;
                        target.setFireTicks(80);
                        target.damage(AXE_BOOMERANG_HIT_DAMAGE, owner);
                    }
                } else {
                    Location returnTarget = owner.getEyeLocation().clone().subtract(0, 0.3, 0);
                    Vector toOwner = returnTarget.toVector().subtract(cur.toVector());
                    if (toOwner.length() <= 2.2 || tick > 110) {
                        recallAxeThrow(playerId, true);
                        return;
                    }
                    Location next = cur.clone().add(toOwner.normalize().multiply(2.75));
                    display.teleport(next);

                    for (Entity e : cur.getWorld().getNearbyEntities(cur, 1.8, 1.8, 1.8)) {
                        if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(playerId)) continue;
                        if (!hitBack.add(target.getUniqueId())) continue;
                        target.setFireTicks(60);
                        target.damage(AXE_BOOMERANG_HIT_DAMAGE * 0.75, owner);
                    }
                }
            }
        }, 1L, 1L);

        activeAxeThrows.put(playerId, new ActiveAxeThrow(display, task, snapshot, slot));
    }

    private void launchMeteor(Player caster, Location target) {
        World world = target.getWorld();
        if (world == null) return;

        Location spawn = target.clone().add(0, 38.0, 0);
        org.bukkit.entity.LargeFireball meteor = world.spawn(spawn, org.bukkit.entity.LargeFireball.class, fb -> {
            fb.setShooter(caster);
            fb.setDirection(new Vector(0, -1.6, 0));
            fb.setVelocity(new Vector(0, -1.6, 0));
            fb.setYield(6.5f);
            fb.setIsIncendiary(true);
        });
        world.playSound(spawn, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.4f, 0.6f);

        Bukkit.getScheduler().runTaskTimer(this, task -> {
            if (meteor.isDead() || !meteor.isValid()) {
                world.spawnParticle(Particle.EXPLOSION_EMITTER, target, 4, 2.0, 1.0, 2.0, 0.1);
                world.spawnParticle(Particle.FLAME, target, 120, 4.0, 1.5, 4.0, 0.2);
                world.playSound(target, Sound.ENTITY_GENERIC_EXPLODE, 1.8f, 0.6f);
                for (Entity e : world.getNearbyEntities(target, 12.0, 12.0, 12.0)) {
                    if (e instanceof LivingEntity living && !living.getUniqueId().equals(caster.getUniqueId())) {
                        living.damage(NETHER_STAR_DAMAGE, caster);
                        living.setFireTicks(160);
                    }
                }
                task.cancel();
                return;
            }
            Location cur = meteor.getLocation();
            world.spawnParticle(Particle.FLAME, cur, 20, 0.8, 0.8, 0.8, 0.08);
            world.spawnParticle(Particle.LARGE_SMOKE, cur, 10, 0.7, 0.7, 0.7, 0.04);
        }, 1L, 1L);
    }

    private void launchScaledMeteor(Player caster, Location target, int stars, boolean transcended) {
        World world = target.getWorld();
        if (world == null) return;

        float yield = transcended ? 20.0f : Math.max(4.5f, 3.0f + stars * 0.9f);
        double radius = transcended ? 26.0 : Math.max(7.5, 6.0 + stars * 1.1);
        double damage = transcended ? NETHER_STAR_TRANSCEND_DAMAGE : Math.max(NETHER_STAR_DAMAGE, stars * 12.0);
        int particles = transcended ? 360 : Math.max(70, 45 + stars * 15);
        float scale = transcended ? 6.5f : Math.min(4.2f, 1.6f + stars * 0.25f);

        Location spawn = target.clone().add(0, transcended ? 54.0 : 38.0, 0);
        org.bukkit.entity.LargeFireball meteor = world.spawn(spawn, org.bukkit.entity.LargeFireball.class, fb -> {
            fb.setShooter(caster);
            fb.setDirection(new Vector(0, transcended ? -2.2 : -1.7, 0));
            fb.setVelocity(new Vector(0, transcended ? -2.2 : -1.7, 0));
            fb.setYield(yield);
            fb.setIsIncendiary(true);
        });

        ItemDisplay fireballVisual = world.spawn(spawn, ItemDisplay.class, d -> {
            d.setItemStack(new ItemStack(Material.FIRE_CHARGE));
            d.setTeleportDuration(1);
            d.setInterpolationDuration(1);
            d.setTransformation(new Transformation(
                    new Vector3f(0, 0, 0),
                    new AxisAngle4f(0, 0, 1, 0),
                    new Vector3f(scale, scale, scale),
                    new AxisAngle4f(0, 0, 1, 0)
            ));
        });

        world.strikeLightningEffect(target);
        world.playSound(spawn, Sound.ENTITY_ENDER_DRAGON_GROWL, transcended ? 2.4f : 1.4f, transcended ? 0.4f : 0.75f);

        final int[] tickHolder = {0};
        Bukkit.getScheduler().runTaskTimer(this, task -> {
            tickHolder[0]++;
            int tick = tickHolder[0];
            if (meteor.isDead() || !meteor.isValid()) {
                if (fireballVisual.isValid()) fireballVisual.remove();
                world.strikeLightningEffect(target);
                int bolts = transcended ? 6 : 2;
                double boltRing = transcended ? 9.0 : 4.0;
                for (int i = 0; i < bolts; i++) {
                    double angle = (2.0 * Math.PI * i) / bolts;
                    world.strikeLightningEffect(target.clone().add(Math.cos(angle) * boltRing, 0, Math.sin(angle) * boltRing));
                }
                world.spawnParticle(Particle.EXPLOSION_EMITTER, target, transcended ? 14 : 5, transcended ? 5.0 : 1.8, 1.5, transcended ? 5.0 : 1.8, 0.2);
                world.spawnParticle(Particle.FLAME, target, particles, transcended ? 10.0 : 3.5, 2.5, transcended ? 10.0 : 3.5, 0.3);
                world.playSound(target, Sound.ENTITY_GENERIC_EXPLODE, transcended ? 2.8f : 1.6f, transcended ? 0.4f : 0.75f);
                netherStarBlastImmune.add(caster.getUniqueId());
                try {
                    for (Entity e : world.getNearbyEntities(target, radius, radius, radius)) {
                        if (e instanceof LivingEntity living && !living.getUniqueId().equals(caster.getUniqueId())) {
                            living.damage(damage, caster);
                            living.setFireTicks(transcended ? 280 : 100);
                        }
                    }
                } finally {
                    Bukkit.getScheduler().runTaskLater(this, () -> netherStarBlastImmune.remove(caster.getUniqueId()), 40L);
                }
                task.cancel();
                return;
            }
            Location cur = meteor.getLocation();
            if (fireballVisual.isValid()) {
                fireballVisual.teleport(cur);
                fireballVisual.setTransformation(new Transformation(
                        new Vector3f(0, 0, 0),
                        new AxisAngle4f(tick * 0.35f, 0.5f, 1.0f, 0.2f),
                        new Vector3f(scale, scale, scale),
                        new AxisAngle4f(0, 0, 1, 0)
                ));
            }
            if (tick % 8 == 0) {
                world.strikeLightningEffect(cur);
            }
            world.spawnParticle(Particle.FLAME, cur, transcended ? 55 : 16, transcended ? 2.5 : 0.9, 2.5, transcended ? 2.5 : 0.9, 0.12);
            world.spawnParticle(Particle.LARGE_SMOKE, cur, transcended ? 30 : 8, transcended ? 2.0 : 0.6, 2.0, transcended ? 2.0 : 0.6, 0.06);
        }, 1L, 1L);
    }

    private void launchThorRiptideDash(Player player, ItemStack trident) {
        UUID playerId = player.getUniqueId();
        long now = System.currentTimeMillis();
        long last = lastTridentRiptideDashMs.getOrDefault(playerId, 0L);
        if (now - last < TRIDENT_RIPTIDE_DASH_COOLDOWN_MS) return;
        lastTridentRiptideDashMs.put(playerId, now);

        World world = player.getWorld();
        Location start = player.getEyeLocation().clone().add(player.getLocation().getDirection().normalize().multiply(0.8));
        Vector dir = player.getLocation().getDirection().normalize();

        axeWarpFallImmune.add(playerId);
        bootAlwaysSlamFallImmune.add(playerId);

        ItemStack displayStack = trident.clone();
        displayStack.setAmount(1);
        ItemDisplay display = world.spawn(start, ItemDisplay.class, d -> {
            d.setItemStack(displayStack);
            d.setTeleportDuration(1);
            d.setInterpolationDuration(1);
        });

        Vector dashVel = dir.clone().multiply(2.55);
        dashVel.setY(Math.max(0.35, dashVel.getY() * 0.85 + 0.25));
        player.setSwimming(true);
        player.setGliding(true);
        player.setVelocity(dashVel);
        world.playSound(player.getLocation(), Sound.ITEM_TRIDENT_RIPTIDE_3, 1.3f, 1.0f);

        final Set<UUID> hitTargets = new HashSet<>();
        final AtomicReference<BukkitTask> taskRef = new AtomicReference<>();

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            int tick = 0;
            Location spearLoc = start.clone();

            @Override
            public void run() {
                tick++;
                Player owner = Bukkit.getPlayer(playerId);
                BukkitTask self = taskRef.get();
                if (owner == null || !owner.isOnline() || owner.isDead() || tick > 16) {
                    if (display.isValid()) display.remove();
                    if (self != null) self.cancel();
                    return;
                }

                spearLoc.add(dir.clone().multiply(2.4));
                if (display.isValid()) {
                    float dYaw = (float) Math.atan2(-dir.getX(), dir.getZ());
                    float dPitch = (float) Math.asin(Math.max(-1.0, Math.min(1.0, dir.getY())));
                    Quaternionf lyingRot = new Quaternionf()
                            .rotationY(dYaw)
                            .rotateX(-dPitch + (float) (Math.PI / 2.0))
                            .rotateZ(tick * 0.35f);
                    display.teleport(spearLoc);
                    display.setTransformation(new Transformation(
                            new Vector3f(0, 0, 0),
                            lyingRot,
                            new Vector3f(1.4f, 1.4f, 1.4f),
                            new Quaternionf()
                    ));
                }

                Vector toSpear = spearLoc.toVector().subtract(owner.getLocation().add(0, 1, 0).toVector());
                if (toSpear.lengthSquared() > 1e-4) {
                    Vector followVel = toSpear.normalize().multiply(2.2);
                    followVel.setY(Math.max(-0.2, followVel.getY()));
                    owner.setVelocity(followVel);
                }

                Location pLoc = owner.getLocation().add(0, 1.0, 0);
                world.spawnParticle(Particle.ELECTRIC_SPARK, pLoc, 10, 0.4, 0.4, 0.4, 0.06);
                world.spawnParticle(Particle.SPLASH, pLoc, 12, 0.45, 0.35, 0.45, 0.08);

                for (Entity e : world.getNearbyEntities(spearLoc, 2.4, 2.4, 2.4)) {
                    if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(playerId)) continue;
                    if (!hitTargets.add(target.getUniqueId())) continue;
                    target.damage(TRIDENT_FLIGHT_DAMAGE, owner);
                    world.strikeLightningEffect(target.getLocation());
                }

                if (tick == 16) {
                    owner.setSwimming(false);
                    owner.setGliding(false);
                    triggerTridentLightningArea(owner, owner.getLocation());
                    if (display.isValid()) display.remove();
                }
            }
        }, 1L, 1L);
        taskRef.set(task);
    }

    private void launchTranscendCrescentBarrage(Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.2f, 0.75f);

        for (int burst = 0; burst < CRESCENT_WAVE_BURSTS; burst++) {
            final double yawOffset = (burst % 2 == 0) ? -1.0 : 1.0;
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (!player.isOnline() || player.isDead()) return;
                spawnCrescentFan(player, yawOffset);
            }, burst * CRESCENT_WAVE_BURST_DELAY_TICKS);
        }
    }

    // ==================== 삼지창 연쇄 낙뢰 ====================
    private void launchTridentChainLightning(Player caster) {
        Location eyeLoc = caster.getEyeLocation();
        Vector dir = eyeLoc.getDirection().normalize();
        World world = caster.getWorld();

        RayTraceResult ray = world.rayTraceBlocks(eyeLoc, dir, TRIDENT_CHAIN_DEFAULT_RANGE, FluidCollisionMode.NEVER, true);
        double maxRange = (ray != null)
                ? Math.max(TRIDENT_CHAIN_STEP, ray.getHitPosition().distance(eyeLoc.toVector()))
                : TRIDENT_CHAIN_DEFAULT_RANGE;
        int totalSteps = Math.max(1, (int) Math.ceil(maxRange / TRIDENT_CHAIN_STEP));

        world.playSound(eyeLoc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.5f, 0.7f);
        world.playSound(eyeLoc, Sound.ITEM_TRIDENT_THUNDER, 1.6f, 0.85f);
        Set<UUID> hitOnce = new HashSet<>();

        new BukkitRunnable() {
            int step = 1;
            @Override
            public void run() {
                if (!caster.isOnline() || caster.isDead()) {
                    cancel();
                    return;
                }
                double dist = Math.min(step * TRIDENT_CHAIN_STEP, maxRange);
                Location strike = eyeLoc.clone().add(dir.clone().multiply(dist));
                boolean finale = (step >= totalSteps);

                world.strikeLightningEffect(strike);
                world.spawnParticle(Particle.ELECTRIC_SPARK, strike.clone().add(0, 0.6, 0), finale ? 50 : 18, 0.6, 0.8, 0.6, 0.15);
                if (finale) {
                    world.spawnParticle(Particle.EXPLOSION_EMITTER, strike, 1);
                    world.playSound(strike, Sound.ENTITY_GENERIC_EXPLODE, 1.6f, 0.65f);
                    world.playSound(strike, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 2.0f, 0.65f);
                } else {
                    world.playSound(strike, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1.0f, 1.15f);
                }

                if (!shopSafeZoneListener.isInShopSafeZone(strike)) {
                    for (Entity e : world.getNearbyEntities(strike, TRIDENT_CHAIN_HIT_RADIUS, TRIDENT_CHAIN_HIT_RADIUS + 0.8, TRIDENT_CHAIN_HIT_RADIUS)) {
                        if (!(e instanceof LivingEntity living) || e.getUniqueId().equals(caster.getUniqueId())) continue;
                        if (hitOnce.add(living.getUniqueId()) || finale) {
                            living.damage(finale ? TRIDENT_CHAIN_FINALE_DAMAGE : TRIDENT_CHAIN_DAMAGE, caster);
                            Vector kb = dir.clone().setY(0.35).normalize().multiply(finale ? 1.15 : 0.45);
                            living.setVelocity(living.getVelocity().add(kb));
                        }
                    }
                }
                if (finale) cancel();
                step++;
            }
        }.runTaskTimer(this, 0L, 1L);
    }

    private void launchVerticalAxe(Player player, ItemStack axeItem, int slot) {
        UUID playerId = player.getUniqueId();
        World world = player.getWorld();
        Location start = player.getEyeLocation().clone().add(0, -0.2, 0);
        Vector dir = player.getLocation().getDirection().normalize();
        float zBiasRad = (float) Math.toRadians(-45.0);

        ItemStack displayStack = axeItem.clone();
        displayStack.setAmount(1);
        player.getInventory().setItem(slot, null);
        player.updateInventory();

        ItemDisplay display = world.spawn(start, ItemDisplay.class, d -> {
            d.setItemStack(displayStack);
            d.setTeleportDuration(1);
            d.setInterpolationDuration(1);
        });

        verticalAxeEmbedded.remove(playerId);
        verticalAxeEmbedTimeMs.remove(playerId);
        verticalAxeLocations.put(playerId, start.clone());

        AtomicReference<BukkitTask> taskRef = new AtomicReference<>();
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            int tick = 0;
            Location cur = start.clone();
            boolean embedded = false;
            int embeddedTicks = 0;

            @Override
            public void run() {
                tick++;
                Player owner = Bukkit.getPlayer(playerId);
                BukkitTask self = taskRef.get();
                if (owner == null || !owner.isOnline() || !display.isValid()) {
                    recallVerticalAxe(playerId, true);
                    if (self != null) self.cancel();
                    return;
                }

                if (embedded) {
                    embeddedTicks++;
                    if (embeddedTicks >= AXE_EMBEDDED_RECALL_TICKS && !axeDashPendingRecall.contains(playerId)) {
                        recallVerticalAxe(playerId, true);
                        if (self != null) self.cancel();
                        return;
                    }
                    float spinX = tick * 0.35f;
                    Quaternionf rot = new Quaternionf()
                            .rotationY((float) (Math.PI / 2.0))
                            .rotateX(spinX)
                            .rotateZ(zBiasRad);
                    display.setTransformation(new Transformation(
                            new Vector3f(0f, -0.35f, 0f),
                            rot,
                            new Vector3f(2.4f, 2.4f, 2.4f),
                            new Quaternionf()
                    ));
                    return;
                }

                if (tick > 95 && !axeDashPendingRecall.contains(playerId)) {
                    recallVerticalAxe(playerId, true);
                    if (self != null) self.cancel();
                    return;
                }

                Location next = cur.clone().add(dir.clone().multiply(3.85));
                if (!next.getBlock().isPassable() && next.getBlock().getType().isOccluding()) {
                    embedded = true;
                    verticalAxeEmbedded.add(playerId);
                    verticalAxeEmbedTimeMs.put(playerId, System.currentTimeMillis());
                    verticalAxeLocations.put(playerId, cur.clone());
                    display.teleport(cur.clone());
                    triggerAxeImpactExplosion(owner, cur);
                    return;
                }

                cur = next;
                verticalAxeLocations.put(playerId, cur.clone());

                float spinX = tick * (AXE_SPIN_STEP * 1.5f);
                Quaternionf gravityWheelRot = new Quaternionf()
                        .rotationY((float) (Math.PI / 2.0))
                        .rotateX(spinX)
                        .rotateZ(zBiasRad);
                display.teleport(cur);
                display.setTransformation(new Transformation(
                        new Vector3f(0f, -0.35f, 0f),
                        gravityWheelRot,
                        new Vector3f(2.5f, 2.5f, 2.5f),
                        new Quaternionf()
                ));

                if (isTranscended(axeItem)) {
                    owner.getWorld().spawnParticle(Particle.FLAME, cur, 5, 0.35, 0.35, 0.35, 0.03);
                    if (tick % 8 == 0) owner.getWorld().strikeLightningEffect(cur);
                }

                for (Entity e : owner.getWorld().getNearbyEntities(cur, 3.8, 3.8, 3.8)) {
                    if (e instanceof LivingEntity target && !target.getUniqueId().equals(playerId)) {
                        target.damage(AXE_BOOMERANG_HIT_DAMAGE * 0.75, owner);
                    }
                }
            }
        }, 1L, 1L);

        taskRef.set(task);
        axeDashPendingRecall.remove(playerId);
        activeVerticalAxes.put(playerId, new ActiveVerticalAxe(axeItem, slot, display, task));
    }

    private void launchYonduArrow(Player player, ItemStack bow, int slot) {
        UUID playerId = player.getUniqueId();
        World world = player.getWorld();
        Location start = player.getEyeLocation().clone().add(player.getLocation().getDirection().normalize().multiply(0.9));
        world.playSound(player.getLocation(), YONDU_SOUND_KEY, 1.4f, 1.0f);
        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (player.isOnline()) player.stopSound(YONDU_SOUND_KEY);
        }, 20L);

        ItemStack spectralStack = findSpectralArrowStack(player);
        boolean spectralEmpowered = isConsumableEmpowered(spectralStack);
        if (false && spectralStack != null && spectralEmpowered) {
            if (spectralStack.getAmount() <= 1) {
                spectralStack.setType(Material.AIR);
            } else {
                spectralStack.setAmount(spectralStack.getAmount() - 1);
            }
            player.updateInventory();
        }
        int spectralStars = getStars(spectralStack);
        boolean spectralTranscended = isTranscended(spectralStack) || spectralEmpowered;
        boolean bowTranscended = (bow != null && bow.getType() == Material.BOW) && isTranscended(bow);
        double yonduDamage = 3.5 + spectralStars * 0.4 + (spectralTranscended ? 2.5 : 0.0) + (bowTranscended ? 1.0 : 0.0);

        ItemStack displayItem = (spectralStack != null) ? spectralStack.clone() : new ItemStack(Material.SPECTRAL_ARROW);
        displayItem.setAmount(1);
        ItemDisplay display = world.spawn(start, ItemDisplay.class, d -> {
            d.setItemStack(displayItem);
            d.setTeleportDuration(1);
            d.setInterpolationDuration(1);
        });

        AtomicReference<BukkitTask> taskRef = new AtomicReference<>();
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            int tick = 0;
            Location cur = start.clone();

            @Override
            public void run() {
                tick++;
                Player owner = Bukkit.getPlayer(playerId);
                BukkitTask self = taskRef.get();
                if (owner == null || !owner.isOnline() || owner.isDead() || !display.isValid()) {
                    recallYonduArrow(playerId, true);
                    if (self != null) self.cancel();
                    return;
                }
                if (tick > YONDU_MAX_TICKS) {
                    recallYonduArrow(playerId, true);
                    owner.sendMessage(ChatColor.GRAY + "[유도 화살] 60초가 지나 자동으로 회수되었습니다.");
                    if (self != null) self.cancel();
                    return;
                }

                LivingEntity bestTarget = null;
                double bestScore = Double.MAX_VALUE;
                Vector lookDir = owner.getLocation().getDirection().normalize();
                Location eyeLoc = owner.getEyeLocation();

                for (Entity e : world.getNearbyEntities(cur, 28.0, 20.0, 28.0)) {
                    if (!(e instanceof LivingEntity candidate)) continue;
                    if (candidate.getUniqueId().equals(playerId) || candidate.isDead()) continue;
                    Location aimLoc = candidate.getLocation().add(0, candidate.getHeight() * 0.55, 0);
                    Vector toCand = aimLoc.toVector().subtract(eyeLoc.toVector());
                    double distToArrow = aimLoc.distance(cur);
                    double dot = toCand.lengthSquared() > 1e-4 ? lookDir.dot(toCand.normalize()) : 0.0;
                    double score = distToArrow - (dot * 18.0);
                    if (score < bestScore) {
                        bestScore = score;
                        bestTarget = candidate;
                    }
                }

                Vector desiredDir;
                if (bestTarget != null) {
                    Location aimLoc = bestTarget.getLocation().add(0, bestTarget.getHeight() * 0.55, 0);
                    Vector toTarget = aimLoc.toVector().subtract(cur.toVector());
                    desiredDir = toTarget.lengthSquared() > 1e-4 ? toTarget.normalize() : lookDir;
                } else {
                    RayTraceResult gazeHit = world.rayTraceBlocks(eyeLoc, lookDir, 64.0);
                    Location gazeTarget = (gazeHit != null)
                            ? gazeHit.getHitPosition().toLocation(world)
                            : eyeLoc.clone().add(lookDir.clone().multiply(36.0));
                    Vector toGaze = gazeTarget.toVector().subtract(cur.toVector());
                    desiredDir = toGaze.lengthSquared() > 1e-4 ? toGaze.normalize() : lookDir;
                }

                cur.add(desiredDir.clone().multiply(1.65));
                display.teleport(cur);
                display.setTransformation(new Transformation(
                        new Vector3f(0f, 0f, 0f),
                        new AxisAngle4f(tick * 0.35f, 0f, 0f, 1f),
                        new Vector3f(1.25f, 1.25f, 1.25f),
                        new AxisAngle4f(0f, 0f, 1f, 0f)
                ));

                world.spawnParticle(Particle.END_ROD, cur, 3, 0.06, 0.06, 0.06, 0.01);
                world.spawnParticle(Particle.SOUL_FIRE_FLAME, cur, 1, 0.03, 0.03, 0.03, 0.01);

                for (Entity e : world.getNearbyEntities(cur, 2.2, 1.8, 2.2)) {
                    if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(playerId)) continue;
                    target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 200, 0, false, true, true));
                    target.damage(yonduDamage, owner);
                }
            }
        }, 1L, 1L);

        taskRef.set(task);
        activeYonduArrows.put(playerId, new ActiveYonduArrow(bow.clone(), slot, display, task));
    }

    private ItemStack makeGuiItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack namedItem(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    // ==================== ALTAR INTERACTION & GUI ====================
    @EventHandler
    public void onAltarInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getClickedBlock() == null) return;
        if (e.getClickedBlock().getType() != Material.RESPAWN_ANCHOR) return;

        Location bLoc = e.getClickedBlock().getLocation();
        if (!altarLocations.contains(bLoc)) return;
        e.setCancelled(true);

        Player p = e.getPlayer();
        if (waveActive) {
            p.sendMessage(ChatColor.RED + "[제단] 이미 웨이브가 진행 중입니다!");
            return;
        }

        ItemStack held = p.getInventory().getItemInMainHand();
        if (held != null && isEnhanceable(held)) {
            // 원본에 표식을 남겨, 클리어 때 복사본 지급 없이 원본을 강화
            ItemMeta heldMeta = held.getItemMeta();
            heldMeta.getPersistentDataContainer().set(new NamespacedKey(this, "sf_altar_id"), PersistentDataType.STRING, UUID.randomUUID().toString());
            held.setItemMeta(heldMeta);
            p.getInventory().setItemInMainHand(held);
            altarOfferings.put(p.getUniqueId(), held.clone());
            p.sendMessage(ChatColor.GOLD + "[제단] 장비 등록 완료: " + getItemDisplayName(held));
        }

        openAltarGUI(p);
    }

    @EventHandler
    public void onBlockInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK && action != Action.RIGHT_CLICK_AIR) return;

        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();
        int currentTick = Bukkit.getCurrentTick();

        if (event.getHand() != null && event.getHand() != EquipmentSlot.HAND) return;

        ActiveVerticalAxe activeVertAxeTop = activeVerticalAxes.get(playerId);
        if (activeVertAxeTop != null && !axeDashPendingRecall.contains(playerId)) {
            Location axeLocTop = verticalAxeLocations.get(playerId);
            if (axeLocTop == null && activeVertAxeTop.display().isValid()) {
                axeLocTop = activeVertAxeTop.display().getLocation();
            }
            if (axeLocTop != null && axeLocTop.getWorld() != null && axeLocTop.getWorld().equals(player.getWorld())) {
                event.setCancelled(true);
                event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
                event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
                dashTowardThrownAxe(player, axeLocTop);
                return;
            }
        }

        ItemStack handItem = player.getInventory().getItemInMainHand();
        if (handItem == null || handItem.getType().isAir()) return;
        Block block = event.getClickedBlock();

        if (isNimbusCloudItem(handItem)) {
            event.setCancelled(true);
            event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
            event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
            toggleNimbusCloud(player);
            return;
        }

        if (isChorusFruitItem(handItem)) {
            event.setCancelled(true);
            event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
            event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
            activateChorusStorm(player, handItem);
            return;
        }

        if (isTimeStopItem(handItem)) {
            event.setCancelled(true);
            event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
            event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
            activateTimeStop(player, handItem);
            return;
        }

        String throwType = getThrowableType(handItem);
        if (throwType != null) {
            event.setCancelled(true);
            event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
            event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
            throwBomb(player, handItem, throwType);
            return;
        }

        if (block != null && isFurnaceType(block.getType()) && !activeVerticalAxes.containsKey(playerId)) {
            event.setCancelled(true);
            openFurnaceRecycleGui(player);
            return;
        }

        if (block != null && isTargetEquipment(handItem.getType()) && !activeVerticalAxes.containsKey(playerId)) {
            Material blockType = block.getType();
            if (blockType == Material.ENCHANTING_TABLE) {
                event.setCancelled(true);
                openEnchantGui(player, handItem);
                return;
            }
            if (blockType == Material.ANVIL || blockType == Material.CHIPPED_ANVIL || blockType == Material.DAMAGED_ANVIL) {
                event.setCancelled(true);
                if (handItem.getEnchantments().isEmpty()) {
                    player.sendMessage(ChatColor.RED + "먼저 마법부여대에서 인챈트를 해야 강화할 수 있습니다!");
                    return;
                }
                openEnhanceGui(player, handItem);
                return;
            }
            if (blockType == Material.SMITHING_TABLE) {
                event.setCancelled(true);
                openTranscendGui(player, handItem);
                return;
            }
        }

        if (isWebShooterItem(handItem) || activeWebSwings.containsKey(playerId)) {
            event.setCancelled(true);
            event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
            event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
            toggleOrShootWeb(player, handItem);
            return;
        }

        if (handItem.getType() == Material.TOTEM_OF_UNDYING && getStars(handItem) >= MAX_STARSSS) {
            event.setCancelled(true);
            if (!extraRevivePromptTokens.containsKey(playerId)) {
                armExtraRevivePrompt(player);
            }
            return;
        }
        if (handItem.getType() == Material.SHIELD && getStars(handItem) >= MAX_STARSSS) {
            event.setCancelled(true);
            if (!shieldRepairPromptTokens.containsKey(playerId)) {
                armShieldRepairPrompt(player);
            }
            return;
        }

        if (handItem.getType() == Material.ENDER_PEARL && getStars(handItem) >= MAX_STARSSS) {
            event.setCancelled(true);
            int amount = handItem.getAmount();
            if (amount <= 1) {
                player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
            } else {
                handItem.setAmount(amount - 1);
            }
            player.updateInventory();

            enderPearlShieldActive.add(playerId);
            if (isConsumableEmpowered(handItem)) {
                empoweredEnderShieldPlayers.add(playerId);
            }
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.2f, 1.3f);
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.4f);
            player.sendMessage(ChatColor.DARK_PURPLE + "[엔더 진주] 소모되어 좌클릭할 때까지 방어막(음파 무효화·이동 판정)이 유지됩니다!");
            return;
        }

        if (handItem.getType() == Material.NETHER_STAR) {
            event.setCancelled(true);
            event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
            event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
            long now = System.currentTimeMillis();
            long lastUse = lastNetherStarUseTimeMs.getOrDefault(playerId, 0L);
            long remainingMs = NETHER_STAR_COOLDOWN_MS - (now - lastUse);
            if (remainingMs > 0L) {
                long remainingSec = (remainingMs + 999L) / 1000L;
                player.sendMessage(ChatColor.RED + "[네더의 별] 쿨타임이 " + remainingSec + "초 남았습니다.");
                return;
            }
            lastNetherStarUseTimeMs.put(playerId, now);
            Vector look = player.getEyeLocation().getDirection().normalize();
            RayTraceResult hit = player.getWorld().rayTraceBlocks(
                    player.getEyeLocation(),
                    look,
                    180.0
            );
            Location baseTarget = (hit != null)
                    ? hit.getHitPosition().toLocation(player.getWorld())
                    : player.getLocation().add(look.clone().multiply(45.0));
            Vector backOffset = new Vector(-look.getX(), 0, -look.getZ());
            if (backOffset.lengthSquared() > 1e-4) {
                baseTarget.add(backOffset.normalize().multiply(3.5));
            }
            int stars = getStars(handItem);
            boolean empowered = isConsumableEmpowered(handItem);
            boolean transcended = isTranscended(handItem) || empowered;
            if (empowered) {
                if (handItem.getAmount() <= 1) {
                    player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
                } else {
                    handItem.setAmount(handItem.getAmount() - 1);
                }
                player.updateInventory();
            }
            launchScaledMeteor(player, baseTarget, Math.max(stars, empowered ? MAX_STARSSS : stars), transcended);
            player.sendMessage(ChatColor.GOLD + (transcended ? "[초월/각성 별] 초대형 메테오 + 번개 낙하!" : "[별 " + stars + "★] 메테오 + 번개 낙하!"));
            return;
        }

        Integer lastYonduTick = lastYonduToggleTick.get(playerId);
        if (activeYonduArrows.containsKey(playerId)) {
            event.setCancelled(true);
            event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
            event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
            if (lastYonduTick == null || lastYonduTick != currentTick) {
                lastYonduToggleTick.put(playerId, currentTick);
                recallYonduArrow(playerId, true);
            }
            return;
        }
        if (isYonduArrowItem(handItem) || (handItem.getType() == Material.BOW && player.isSneaking())) {
            if (lastYonduTick == null || lastYonduTick != currentTick) {
                event.setCancelled(true);
                event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
                event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
                lastYonduToggleTick.put(playerId, currentTick);
                ItemStack launchItem = handItem.getType() == Material.BOW ? bowOrFallback(player, handItem) : handItem;
                launchYonduArrow(player, launchItem, player.getInventory().getHeldItemSlot());
                return;
            }
        }

        ActiveVerticalAxe activeVertAxe = activeVerticalAxes.get(playerId);
        Location axeLoc = verticalAxeLocations.get(playerId);
        if (axeLoc == null && activeVertAxe != null && activeVertAxe.display().isValid()) {
            axeLoc = activeVertAxe.display().getLocation();
        }
        if (activeVertAxe != null && axeLoc != null
                && axeLoc.getWorld() != null && axeLoc.getWorld().equals(player.getWorld())
                && !axeDashPendingRecall.contains(playerId)) {
            event.setCancelled(true);
            event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
            event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
            dashTowardThrownAxe(player, axeLoc);
            return;
        }

        if (handItem.getType().name().endsWith("_SWORD") && getStars(handItem) >= MAX_STARSSS && isTranscended(handItem)) {
            long now = System.currentTimeMillis();
            long last = lastSwordWaveTimeMs.getOrDefault(playerId, 0L);
            if (now - last >= SWORD_WAVE_COOLDOWN_MS) {
                lastSwordWaveTimeMs.put(playerId, now);
                launchTranscendCrescentBarrage(player);
            }
            return;
        }

        clearStaleAxeLocks(playerId);
        if (handItem.getType().name().endsWith("_AXE") && getStars(handItem) >= MAX_STARSSS) {
            if (!player.isSneaking()) {
                event.setCancelled(true);
                event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
                event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
                launchVerticalAxe(player, handItem, player.getInventory().getHeldItemSlot());
                return;
            }
            if (!activeAxeThrows.containsKey(playerId) && !activeVerticalAxes.containsKey(playerId)) {
                long now = System.currentTimeMillis();
                long last = lastAxeThrowTimeMs.getOrDefault(playerId, 0L);
                if (now - last >= AXE_BOOMERANG_COOLDOWN_MS) {
                    event.setCancelled(true);
                    event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
                    event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
                    lastAxeThrowTimeMs.put(playerId, now);
                    launchAxeBoomerang(player, handItem, player.getInventory().getHeldItemSlot());
                    return;
                }
            }
        }

        if (handItem.getType() == Material.TRIDENT && getStars(handItem) >= MAX_STARSSS) {
            if (player.isSneaking() || handItem.containsEnchantment(Enchantment.RIPTIDE)) {
                event.setCancelled(true);
                launchThorRiptideDash(player, handItem);
                return;
            }

            long now = System.currentTimeMillis();
            long last = lastTridentLightningTimeMs.getOrDefault(playerId, 0L);
            if (now - last < TRIDENT_RIGHT_CLICK_COOLDOWN_MS) return;
            lastTridentLightningTimeMs.put(playerId, now);

            RayTraceResult hit = player.getWorld().rayTraceBlocks(
                    player.getEyeLocation(),
                    player.getEyeLocation().getDirection(),
                    64.0
            );
            Location targetLoc = (hit != null)
                    ? hit.getHitPosition().toLocation(player.getWorld())
                    : player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(24.0));

            triggerTridentLightningArea(player, targetLoc);
            return;
        }

        if (isPlainSpear(handItem.getType()) && getStars(handItem) >= MAX_STARSSS) {
            long now = System.currentTimeMillis();
            if (!player.isOnGround() && player.getLocation().getPitch() >= 45.0f) {
                long lastSlam = lastSpearGroundSlamMs.getOrDefault(playerId, 0L);
                if (now - lastSlam < SPEAR_GROUND_SLAM_COOLDOWN_MS) return;
                lastSpearGroundSlamMs.put(playerId, now);
                event.setCancelled(true);
                triggerSpearGroundSlam(player, isTranscended(handItem));
                return;
            }
            if (player.isSprinting() || player.isSneaking()) {
                event.setCancelled(true);
                triggerSpearLanceCharge(player, isTranscended(handItem));
                return;
            }

            long last = lastSpearSonicTimeMs.getOrDefault(playerId, 0L);
            if (now - last < SPEAR_RIGHT_CLICK_COOLDOWN_MS) return;
            lastSpearSonicTimeMs.put(playerId, now);

            RayTraceResult hit = player.getWorld().rayTraceBlocks(
                    player.getEyeLocation(),
                    player.getEyeLocation().getDirection(),
                    64.0
            );
            Location targetLoc = (hit != null)
                    ? hit.getHitPosition().toLocation(player.getWorld())
                    : player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(24.0));

            triggerWardenSonicBoom(player, targetLoc);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBootAlwaysSlam(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();

        if (event.isSneaking()) {
            lastAxeSneakTimeMs.put(playerId, System.currentTimeMillis());

            if (chorusStormTasks.containsKey(playerId)) {
                BukkitTask oldCancel = chorusSneakCancelTasks.remove(playerId);
                if (oldCancel != null) oldCancel.cancel();
                BukkitTask cancelTask = Bukkit.getScheduler().runTaskLater(this, () -> {
                    chorusSneakCancelTasks.remove(playerId);
                    Player online = Bukkit.getPlayer(playerId);
                    if (online != null && online.isOnline() && online.isSneaking()) {
                        BukkitTask storm = chorusStormTasks.remove(playerId);
                        if (storm != null) storm.cancel();
                        online.sendMessage(ChatColor.YELLOW + "[천둥의 후렴과] 10초 시프트 유지로 번개가 해제되었습니다.");
                    }
                }, CHORUS_SNEAK_CANCEL_MS / 50L);
                chorusSneakCancelTasks.put(playerId, cancelTask);
            }

            if (activeWebSwings.containsKey(playerId)) {
                return;
            }

            Location loc = player.getLocation();
            ItemStack boots = player.getInventory().getBoots();
            boolean hasBoots = boots != null && boots.getType().name().endsWith("_BOOTS") && getStars(boots) >= MAX_STARSSS;
            ItemStack hand = player.getInventory().getItemInMainHand();
            boolean hasAxe = hand.getType().name().endsWith("_AXE") && getStars(hand) >= MAX_STARSSS;
            if (!hasBoots && !hasAxe) return;

            if (!player.isOnGround()) {
                Vector vel = player.getVelocity();
                vel.setY(Math.min(vel.getY(), -1.65));
                player.setVelocity(vel);
                bootAlwaysSlamFallImmune.add(playerId);
                if (hasAxe) pendingAxeGroundSlam.add(playerId);
                if (hasBoots) pendingBootsGroundSlam.add(playerId);
                return;
            }

            if (hasAxe && player.isOnGround()) {
                return;
            }
            if (hasBoots) {
                triggerBootsSlam(player, loc);
            }
        } else {
            axeMegaJumpShiftLock.remove(playerId);
            BukkitTask cancelTask = chorusSneakCancelTasks.remove(playerId);
            if (cancelTask != null) cancelTask.cancel();
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBowInfiniteLeftOrRightClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand == null || hand.getType() != Material.BOW) return;
        if (event.getHand() != null && event.getHand() != EquipmentSlot.HAND) return;

        Action action = event.getAction();
        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            if (!player.getInventory().contains(Material.ARROW) && !player.getInventory().contains(Material.TIPPED_ARROW)) {
                event.setCancelled(true);
                UUID id = player.getUniqueId();
                long now = System.currentTimeMillis();
                long last = lastBowInstantFireMs.getOrDefault(id, 0L);
                long remainingMs = BOW_DRAW_COOLDOWN_MS - (now - last);
                if (remainingMs > 0L) {
                    double remSec = remainingMs / 1000.0;
                    player.sendActionBar(Component.text(String.format("활 당기는 중... %.1f초", remSec), NamedTextColor.YELLOW));
                    return;
                }
                lastBowInstantFireMs.put(id, now);
                player.setCooldown(Material.BOW, (int) (BOW_DRAW_COOLDOWN_MS / 50L));

                int stars = getStars(hand);
                double speed = 2.6 * (1.0 + (stars * 0.04));
                double totalDamage = Math.max(BOW_MIN_BASE_DAMAGE, 6.0 + stars * BOW_DAMAGE_PER_STAR) + (stars * BOW_DAMAGE_PER_STAR);
                Vector dir = player.getEyeLocation().getDirection().normalize();
                Arrow arrow = player.launchProjectile(Arrow.class, dir.clone().multiply(speed));
                arrow.setCritical(true);
                arrow.setPickupStatus(AbstractArrow.PickupStatus.CREATIVE_ONLY);
                spawnBowPattern(player, hand, arrow, dir, speed, totalDamage);
                player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1.0f, 1.0f);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBowShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack bow = event.getBow();
        if (bow == null || bow.getType() != Material.BOW) return;

        Entity projEntity = event.getProjectile();
        if (projEntity instanceof SpectralArrow
                || (event.getConsumable() != null && event.getConsumable().getType() == Material.SPECTRAL_ARROW)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "[활 제한] 활로는 유도 화살을 발사할 수 없습니다.");
            return;
        }

        if (event.getForce() < 0.75f) {
            event.setCancelled(true);
            player.sendActionBar(Component.text("활을 끝까지 당겨야 발사됩니다!", NamedTextColor.YELLOW));
            return;
        }
        int stars = getStars(bow);
        if (stars <= 0) return;
        if (!(projEntity instanceof Projectile proj)) return;
        Arrow originalArrow;
        if (proj instanceof Arrow arr) {
            originalArrow = arr;
        } else {
            Vector v = proj.getVelocity();
            proj.remove();
            originalArrow = player.launchProjectile(Arrow.class, v);
            originalArrow.setPickupStatus(AbstractArrow.PickupStatus.CREATIVE_ONLY);
        }

        double bonusDamage = stars * BOW_DAMAGE_PER_STAR;
        double speedMultiplier = 1.0 + (stars * 0.04);

        Vector baseDir = originalArrow.getVelocity().clone().normalize();
        double speed = originalArrow.getVelocity().length() * speedMultiplier;

        double totalArrowDamage = Math.max(originalArrow.getDamage(), BOW_MIN_BASE_DAMAGE) + bonusDamage;
        spawnBowPattern(player, bow, originalArrow, baseDir, speed, totalArrowDamage);
    }

    @EventHandler
    public void onChorusConsume(PlayerItemConsumeEvent event) {
        if (isChorusFruitItem(event.getItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player p) {
            Location center = safeZones.get(p.getUniqueId());
            if (center != null && center.getWorld().equals(p.getWorld()) && center.distance(p.getLocation()) <= SAFE_ZONE_RADIUS) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFrozenDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player p && activeTimeStopTasks.containsKey(p.getUniqueId())) return;
        for (Map.Entry<UUID, Location> entry : timeStopCenters.entrySet()) {
            if (!activeTimeStopTasks.containsKey(entry.getKey())) continue;
            Location c = entry.getValue();
            if (c.getWorld() != null && c.getWorld().equals(event.getEntity().getWorld())
                    && event.getEntity().getLocation().distanceSquared(c) <= TIMESTOP_RADIUS * TIMESTOP_RADIUS) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFrozenMove(PlayerMoveEvent event) {
        Player p = event.getPlayer();
        if (activeTimeStopTasks.containsKey(p.getUniqueId())) return;
        if (event.getTo() == null || event.getFrom().distanceSquared(event.getTo()) < 1e-6) return;
        for (Map.Entry<UUID, Location> entry : timeStopCenters.entrySet()) {
            if (!activeTimeStopTasks.containsKey(entry.getKey())) continue;
            Location c = entry.getValue();
            if (c.getWorld() != null && c.getWorld().equals(p.getWorld())
                    && p.getLocation().distanceSquared(c) <= TIMESTOP_RADIUS * TIMESTOP_RADIUS) {
                event.setTo(event.getFrom());
                return;
            }
        }
    }

    @EventHandler
    public void onGUIClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        Player p = (Player) e.getWhoClicked();
        String title = ChatColor.stripColor(e.getView().getTitle());
        int slot = e.getRawSlot();

        if (title.contains("고대 신전 제단")) {
            e.setCancelled(true);
            if (slot >= 9 && slot <= 18) {
                int stage = slot - 8;
                p.closeInventory();
                startWave(p, p.getLocation(), stage);
            }
        } else if (title.contains("SF 스타포스 상점")) {
            e.setCancelled(true);
            if (slot == 11) {
                if (p.getInventory().containsAtLeast(new ItemStack(Material.EMERALD), 1)) {
                    p.getInventory().removeItem(new ItemStack(Material.EMERALD, 1));
                    p.getInventory().addItem(createStardust(5));
                    p.sendMessage(ChatColor.AQUA + "[상점] 에메랄드 1개로 스타더스트 5개를 구매했습니다!");
                } else {
                    p.sendMessage(ChatColor.RED + "[상점] 에메랄드가 부족합니다.");
                }
            }
        } else if (title.contains("토템·장비 뽑기 상인")) {
            e.setCancelled(true);
            if (slot == 11) {
                if (consumeStardust(p, 5)) performGacha(p, 1);
                else p.sendMessage(ChatColor.RED + "[뽑기] 스타더스트 5개가 필요합니다!");
            } else if (slot == 15) {
                if (consumeStardust(p, 45)) performGacha(p, 10);
                else p.sendMessage(ChatColor.RED + "[뽑기] 스타더스트 45개가 필요합니다!");
            }
        }
    }



    // ==================== EVENTS ====================

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player p = event.getPlayer();
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        Action action = event.getAction();
        boolean rightClick = action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK;
        boolean leftClick = action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK;

        String customId = item.getItemMeta().getPersistentDataContainer().get(KEY_CUSTOM_ITEM, PersistentDataType.STRING);
        if (customId != null && rightClick) {
            event.setCancelled(true);
            switch (customId) {
                case "CLOUD" -> {
                    if (!checkCooldown(p, "cloud", 2500)) return;
                    p.setVelocity(p.getLocation().getDirection().multiply(2.1).setY(0.85));
                    p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 25, 0.5, 0.2, 0.5, 0.05);
                }
                case "WEB_SHOOTER" -> {
                    if (!checkCooldown(p, "web", 3000)) return;
                    p.setVelocity(p.getLocation().getDirection().multiply(1.8).setY(0.6));
                    for (Entity e : p.getNearbyEntities(7, 7, 7)) {
                        if (e instanceof LivingEntity le && !e.getUniqueId().equals(p.getUniqueId())) {
                            le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 10));
                        }
                    }
                }
                case "TIME_CLOCK" -> { } // onBlockInteract 에서만 처리
                case "GRENADE" -> {
                    if (!checkCooldown(p, "grenade", 1500)) return;
                    Snowball proj = p.launchProjectile(Snowball.class);
                    proj.setVelocity(p.getLocation().getDirection().multiply(1.6));
                    proj.setCustomName("SF_GRENADE");
                }
                case "LIGHTNING_ORB" -> {
                    if (!checkCooldown(p, "lightning", 3000)) return;
                    Block target = p.getTargetBlockExact(30);
                    if (target != null) p.getWorld().strikeLightning(target.getLocation());
                }
            }
            return;
        }

        String weaponType = item.getItemMeta().getPersistentDataContainer().get(KEY_WEAPON_TYPE, PersistentDataType.STRING);
        if (weaponType != null) {
            switch (weaponType) {
                case "PATTERN_BOW" -> {
                    if (rightClick && checkCooldown(p, "bow", 1200)) {
                        for (double angle : List.of(-0.2, 0.0, 0.2)) {
                            Arrow arrow = p.launchProjectile(Arrow.class);
                            Vector dir = p.getLocation().getDirection().rotateAroundY(angle).multiply(2.0);
                            arrow.setVelocity(dir);
                        }
                    }
                }
                case "SWORD_WAVE" -> {
                    if (rightClick && checkCooldown(p, "sword", 1400)) {
                        Vector dir = p.getLocation().getDirection().normalize();
                        Location loc = p.getEyeLocation().clone();
                        for (int i = 1; i <= 10; i++) {
                            loc.add(dir);
                            p.getWorld().spawnParticle(Particle.SWEEP_ATTACK, loc, 2);
                            for (Entity e : p.getWorld().getNearbyEntities(loc, 1.5, 1.5, 1.5)) {
                                if (e instanceof LivingEntity le && !e.getUniqueId().equals(p.getUniqueId())) {
                                    le.damage(8.0, p);
                                }
                            }
                        }
                    }
                }
                case "STORM_TRIDENT" -> {
                    if (rightClick && checkCooldown(p, "trident", 2500)) {
                        for (Entity e : p.getNearbyEntities(8, 8, 8)) {
                            if (e instanceof LivingEntity le && !e.getUniqueId().equals(p.getUniqueId())) {
                                p.getWorld().strikeLightning(e.getLocation());
                            }
                        }
                    }
                }
                case "SONIC_SPEAR" -> {
                    if (rightClick && checkCooldown(p, "spear", 1800)) {
                        Vector dir = p.getLocation().getDirection().normalize();
                        Location loc = p.getEyeLocation().clone();
                        for (int i = 1; i <= 14; i++) {
                            loc.add(dir);
                            p.getWorld().spawnParticle(Particle.SONIC_BOOM, loc, 1);
                            for (Entity e : p.getWorld().getNearbyEntities(loc, 1.6, 1.6, 1.6)) {
                                if (e instanceof LivingEntity le && !e.getUniqueId().equals(p.getUniqueId())) {
                                    le.damage(10.0, p);
                                }
                            }
                        }
                    }
                }
                case "BOOMERANG_AXE" -> {
                    if (leftClick && checkCooldown(p, "axe_boom", 2000)) {
                        Vector dir = p.getLocation().getDirection().normalize();
                        for (Entity e : p.getNearbyEntities(9, 5, 9)) {
                            if (e instanceof LivingEntity le && !e.getUniqueId().equals(p.getUniqueId())) {
                                le.damage(9.0, p);
                                le.setVelocity(dir.clone().multiply(-0.8).setY(0.4));
                            }
                        }
                    } else if (rightClick && checkCooldown(p, "axe_slam", 2500)) {
                        p.setVelocity(new Vector(0, -1.6, 0));
                        p.getWorld().createExplosion(p.getLocation(), 2.0f, false, false, p);
                    }
                }
                case "YONDU_ARROW" -> {
                    if (rightClick && checkCooldown(p, "yondu", 2200)) {
                        for (Entity e : p.getNearbyEntities(12, 8, 12)) {
                            if (e instanceof LivingEntity le && !e.getUniqueId().equals(p.getUniqueId())) {
                                p.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, le.getLocation().add(0, 1, 0), 15);
                                le.damage(9.5, p);
                            }
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (event.getRightClicked() instanceof Villager v && "§d§l가챠 상인".equals(v.getCustomName())) {
            event.setCancelled(true);
            Player p = event.getPlayer();
            String id = TOTEM_IDS.get(random.nextInt(TOTEM_IDS.size()));
            p.getInventory().addItem(createTotemItem(id));
            p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.4f);
            p.sendMessage(ChatColor.LIGHT_PURPLE + "가챠 결과: " + id + " 토템 획득!");
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        if (title.equals(FURNACE_GUI_TITLE)) {
            event.setCancelled(true);
            if (!(event.getWhoClicked() instanceof Player player)) return;
            int slot = event.getRawSlot();
            if (slot == 11) {
                ItemStack hand = player.getInventory().getItemInMainHand();
                if (hand == null || hand.getType().isAir()) {
                    player.sendMessage(ChatColor.RED + "[용광로] 손에 분해할 아이템을 들어주세요.");
                    return;
                }
                int yield = getDecompositionStardustYield(hand);
                if (yield < 0) {
                    player.sendMessage(ChatColor.RED + "[용광로] 초월 장비는 분해할 수 없습니다.");
                    return;
                }
                if (!isTargetEquipment(hand.getType()) && !(hand.hasItemMeta() && "ruined".equals(hand.getItemMeta().getPersistentDataContainer().get(scrollTypeKey, PersistentDataType.STRING)))) {
                    player.sendMessage(ChatColor.RED + "[용광로] 장비 또는 파괴된 잔재만 분해할 수 있습니다.");
                    return;
                }
                if (hand.getAmount() <= 1) {
                    player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
                } else {
                    hand.setAmount(hand.getAmount() - 1);
                }
                HashMap<Integer, ItemStack> overflow = player.getInventory().addItem(createStardust(yield));
                for (ItemStack drop : overflow.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
                player.updateInventory();
                player.playSound(player.getLocation(), Sound.BLOCK_FURNACE_FIRE_CRACKLE, 1.0f, 1.2f);
                player.sendMessage(ChatColor.AQUA + "[용광로] 분해 완료! 별가루 " + yield + "개를 획득했습니다.");
            } else if (slot == 15) {
                if (consumeTaggedAmount(player, "stardust", 9) || consumeTaggedAmount(player, "ruined", 9)) {
                    HashMap<Integer, ItemStack> overflow = player.getInventory().addItem(createSafeguard(1));
                    for (ItemStack drop : overflow.values()) {
                        player.getWorld().dropItemNaturally(player.getLocation(), drop);
                    }
                    player.updateInventory();
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.3f);
                    player.sendMessage(ChatColor.GOLD + "[용광로] 합치기 완료! 강화 안정제 1개를 획득했습니다.");
                } else {
                    player.sendMessage(ChatColor.RED + "[용광로] 별가루 9개 또는 파괴된 잔재 9개가 필요합니다.");
                }
            }
            return;
        }
        if (!title.equals(ENCHANT_GUI_TITLE) && !title.equals(ENHANCE_GUI_TITLE) && !title.equals(TRANSCEND_GUI_TITLE)) {
            if (event.getWhoClicked() instanceof Player player) {
                ItemStack cursor = event.getCursor();
                ItemStack current = event.getCurrentItem();
                if (isMagicBookItem(cursor) && isConsumableBookTarget(current)) {
                    event.setCancelled(true);
                    ItemStack upgraded = current.clone();
                    upgraded.setAmount(1);
                    setConsumableEmpowered(upgraded, true);

                    if (current.getAmount() <= 1) {
                        event.setCurrentItem(upgraded);
                    } else {
                        ItemStack remain = current.clone();
                        remain.setAmount(current.getAmount() - 1);
                        event.setCurrentItem(remain);
                        HashMap<Integer, ItemStack> overflow = player.getInventory().addItem(upgraded);
                        for (ItemStack drop : overflow.values()) {
                            player.getWorld().dropItemNaturally(player.getLocation(), drop);
                        }
                    }

                    int left = cursor.getAmount() - 1;
                    if (left <= 0) {
                        player.setItemOnCursor(null);
                    } else {
                        ItemStack nextCursor = cursor.clone();
                        nextCursor.setAmount(left);
                        player.setItemOnCursor(nextCursor);
                    }
                    player.updateInventory();
                    player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.35f);
                    player.sendMessage(ChatColor.LIGHT_PURPLE + "[마법서] 1개를 소모해 1개 아이템(" + current.getType().name() + ")에 각성 능력을 부여했습니다!");
                    return;
                }
                Bukkit.getScheduler().runTask(this, () -> {
                    syncChestplateMaxHealth(player);
                    syncJumpFlightPermission(player);
                    syncHelmetNightVision(player);
                    syncFurnaceAndBowInfiniteEffects(player);
                });
            }
            return;
        }

        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getRawSlot() != 22) return;

        ItemStack handItem = player.getInventory().getItemInMainHand();
        if (!isTargetEquipment(handItem.getType())) {
            player.closeInventory();
            player.sendMessage(ChatColor.RED + "손에 장비를 들고 있어야 합니다.");
            return;
        }

        if (title.equals(ENCHANT_GUI_TITLE)) {
            if (!consumeScroll(player, "enchant")) {
                player.sendMessage(ChatColor.RED + "인벤토리에 [마법부여 주문서]가 필요합니다!");
                return;
            }
            handleReroll(player, handItem);
            openEnchantGui(player, handItem);
        } else if (title.equals(ENHANCE_GUI_TITLE)) {
            if (handItem.getType() != Material.COBWEB && !isFurnaceType(handItem.getType()) && handItem.getEnchantments().isEmpty()) {
                player.closeInventory();
                player.sendMessage(ChatColor.RED + "먼저 마법부여대에서 인챈트를 해야 강화할 수 있습니다!");
                return;
            }
            if (!consumeScroll(player, "enhance")) {
                player.sendMessage(ChatColor.RED + "인벤토리에 [강화 주문서]가 필요합니다!");
                return;
            }
            boolean destroyed = handleEnhance(player, handItem);
            if (destroyed) {
                player.closeInventory();
            } else {
                openEnhanceGui(player, player.getInventory().getItemInMainHand());
            }
        } else if (title.equals(TRANSCEND_GUI_TITLE)) {
            attemptTranscend(player, player.getInventory().getHeldItemSlot(), handItem, "");
            openTranscendGui(player, player.getInventory().getItemInMainHand());
        }
        syncJumpFlightPermission(player);
        syncHelmetNightVision(player);
        syncFurnaceAndBowInfiniteEffects(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onItemDamage(PlayerItemDamageEvent event) {
        ItemStack item = event.getItem();
        if (item == null || item.getType().isAir()) return;
        Material type = item.getType();
        if (type == Material.SHIELD) {
            event.setCancelled(true);
            return;
        }
        if (isTargetEquipment(type) && (getStars(item) > 0 || isTranscended(item))) {
            ItemMeta meta = item.getItemMeta();
            if (meta instanceof Damageable dmg) {
                int maxDurability = type.getMaxDurability();
                if (maxDurability > 0 && dmg.getDamage() + event.getDamage() >= maxDurability) {
                    event.setCancelled(true);
                    dmg.setDamage(Math.max(0, maxDurability - 1));
                    item.setItemMeta(dmg);
                    Player player = event.getPlayer();
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.6f, 1.4f);
                    player.sendMessage(ChatColor.AQUA + "[스타포스] 장비가 파괴되지 않고 내구도가 보호되었습니다.");
                }
            }
        }
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack next = player.getInventory().getItem(event.getNewSlot());
        Bukkit.getScheduler().runTask(this, () -> {
            syncJumpFlightPermission(player);
            tryTridentEquipBolt(player, next);
            clearShieldCooldownIfMax(player);
            syncFurnaceAndBowInfiniteEffects(player);
            tickWebActionBar(player);
        });
    }

    @EventHandler
    public void onLeftClickCancelEnderShield(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.LEFT_CLICK_AIR && action != Action.LEFT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        if (enderPearlShieldActive.remove(player.getUniqueId())) {
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 1.2f);
            player.sendMessage(ChatColor.GRAY + "[엔더 진주 10★] 좌클릭으로 방어막을 해제했습니다.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onLeftClickForgeArrow(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.LEFT_CLICK_AIR && action != Action.LEFT_CLICK_BLOCK) return;
        if (event.getHand() != null && event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand == null || hand.getType().isAir()) return;

        if (hand.getType() == Material.ANVIL || hand.getType() == Material.CHIPPED_ANVIL || hand.getType() == Material.DAMAGED_ANVIL) {
            if (!hand.hasItemMeta()) return;
            String special = hand.getItemMeta().getPersistentDataContainer().get(specialItemKey, PersistentDataType.STRING);
            if (!"forge_arrow".equals(special)) return;

            event.setCancelled(true);
            Vector dir = player.getEyeLocation().getDirection().normalize().multiply(2.1);
            Arrow arrow = player.launchProjectile(Arrow.class, dir);
            arrow.setCritical(true);
            arrow.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED);
            arrow.getPersistentDataContainer().set(explosiveArrowKey, PersistentDataType.BYTE, (byte) 1);
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_ANVIL_PLACE, 1.0f, 1.15f);
        }
    }

    @EventHandler
    public void onNPCInteract(PlayerInteractEntityEvent e) {
        if (!(e.getRightClicked() instanceof Villager)) return;
        Villager v = (Villager) e.getRightClicked();
        String npcType = v.getPersistentDataContainer().get(KEY_NPC_TYPE, PersistentDataType.STRING);
        if (npcType == null) return;

        e.setCancelled(true);
        Player p = e.getPlayer();
        if (npcType.equals("SHOP")) {
            openShopGUI(p);
        } else if (npcType.equals("GACHA")) {
            openGachaGUI(p);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickaxeBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block center = event.getBlock();
        tryDropMagicBookFromStone(center);

        if (player.isSneaking() || player.getGameMode() == GameMode.CREATIVE) return;
        if (mining3x3.contains(player.getUniqueId())) return;

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (!tool.getType().name().endsWith("_PICKAXE")) return;
        if (getStars(tool) < MAX_STARSSS) return;

        BlockFace face = player.getTargetBlockFace(6);
        if (face == null) face = BlockFace.UP;

        mining3x3.add(player.getUniqueId());
        try {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) continue;

                    Block target = (face == BlockFace.UP || face == BlockFace.DOWN)
                            ? center.getRelative(dx, 0, dy)
                            : (face == BlockFace.NORTH || face == BlockFace.SOUTH)
                                    ? center.getRelative(dx, dy, 0)
                                    : center.getRelative(0, dy, dx);

                    Material mat = target.getType();
                    if (mat.isAir() || mat == Material.BEDROCK || mat == Material.BARRIER || mat == Material.OBSIDIAN) continue;
                    if (mat.getHardness() < 0) continue;

                    tryDropMagicBookFromStone(target);
                    target.breakNaturally(tool);
                }
            }
        } finally {
            mining3x3.remove(player.getUniqueId());
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        stopTimeStop(event.getEntity().getUniqueId(), false);
        if (waveActive && event.getEntity().getUniqueId().equals(waveOwnerId)) {
            stopWave(true);
            Bukkit.broadcastMessage(ChatColor.RED + "[웨이브 실패] " + event.getEntity().getName() + "님이 쓰러졌습니다.");
        }
    }

    // ==================== 상호작용 / 투사체 / 이동 이벤트 ====================

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player p = event.getPlayer();
        ItemStack item = event.getItem();
        if (item == null || item.getType().isAir()) return;

        // 웹슈터
        if (item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(webShooterKey, PersistentDataType.BYTE)) {
            event.setCancelled(true);
            long now = System.currentTimeMillis();
            if (now - lastWebShotMs.getOrDefault(p.getUniqueId(), 0L) < WEB_COOLDOWN_MS) return;
            lastWebShotMs.put(p.getUniqueId(), now);
            RayTraceResult hit = p.getWorld().rayTraceBlocks(p.getEyeLocation(), p.getEyeLocation().getDirection(), WEB_BASE_RANGE, FluidCollisionMode.NEVER, true);
            if (hit != null && hit.getHitPosition() != null) {
                Location anchor = hit.getHitPosition().toLocation(p.getWorld());
                activeWebSwings.put(p.getUniqueId(), new ActiveWebSwing(anchor, anchor.distance(p.getLocation()), 40, true, getStars(item), isTranscended(item)));
                p.playSound(p.getLocation(), Sound.ENTITY_SPIDER_AMBIENT, 0.8f, 1.8f);
            }
            return;
        }

        // 근두운(Nimbus)
        if (item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(nimbusItemKey, PersistentDataType.BYTE)) {
            event.setCancelled(true);
            toggleNimbus(p);
            return;
        }

        // 타임스톱 시계
        String sp = item.hasItemMeta() ? item.getItemMeta().getPersistentDataContainer().get(specialItemKey, PersistentDataType.STRING) : null;
        if ("timestop".equals(sp)) {
            return; // onBlockInteract 에서만 처리
        }

        // 엔더진주 결계 토글
        if ("ender_pearl".equals(sp)) {
            event.setCancelled(true);
            UUID id = p.getUniqueId();
            if (enderPearlShieldActive.remove(id)) {
                p.sendMessage(ChatColor.GRAY + "[결계] 엔더 결계 해제.");
            } else {
                enderPearlShieldActive.add(id);
                p.sendMessage(ChatColor.DARK_PURPLE + "[결계] 엔더 결계 활성화.");
            }
            return;
        }

        // 네더의 별 광역 폭발
        if ("nether_star".equals(sp)) {
            event.setCancelled(true);
            long now = System.currentTimeMillis();
            if (now - lastNetherStarUseTimeMs.getOrDefault(p.getUniqueId(), 0L) < NETHER_STAR_COOLDOWN_MS) {
                p.sendMessage(ChatColor.RED + "네더의 별 재사용 대기 중입니다.");
                return;
            }
            lastNetherStarUseTimeMs.put(p.getUniqueId(), now);
            double dmg = isTranscended(item) ? NETHER_STAR_TRANSCEND_DAMAGE : NETHER_STAR_DAMAGE;
            netherStarBlastImmune.add(p.getUniqueId());
            p.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, p.getLocation(), 3);
            p.getWorld().playSound(p.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.7f);
            for (Entity e : p.getWorld().getNearbyEntities(p.getLocation(), 12.0, 8.0, 12.0)) {
                if (e instanceof LivingEntity le && !le.getUniqueId().equals(p.getUniqueId())) {
                    le.damage(dmg, p);
                }
            }
            netherStarBlastImmune.remove(p.getUniqueId());
            return;
        }

        // 수류탄 / 연막탄 투척
        String thr = item.hasItemMeta() ? item.getItemMeta().getPersistentDataContainer().get(throwableTypeKey, PersistentDataType.STRING) : null;
        if ("grenade".equals(thr) || "smoke".equals(thr)) {
            event.setCancelled(true);
            Snowball sb = p.launchProjectile(Snowball.class);
            sb.getPersistentDataContainer().set(throwableTypeKey, PersistentDataType.STRING, thr);
            if (p.getGameMode() != GameMode.CREATIVE) item.setAmount(item.getAmount() - 1);
            p.playSound(p.getLocation(), Sound.ENTITY_SNOWBALL_THROW, 1f, 0.9f);
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        for (ItemStack item : p.getInventory().getContents()) {
            if (item != null && isTargetEquipment(item.getType()) && getStars(item) > 0) {
                refreshLore(item);
            }
        }
        syncChestplateMaxHealth(p);
        syncJumpFlightPermission(p);
        syncHelmetNightVision(p);
        syncFurnaceAndBowInfiniteEffects(p);
        clearShieldCooldownIfMax(p);
        giveGuideBook(p, false);
    }

    @EventHandler
    public void onPlayerLevelUp(PlayerLevelChangeEvent event) {
        if (event.getNewLevel() <= event.getOldLevel()) return;

        Player player = event.getPlayer();
        PlayerInventory inv = player.getInventory();
        ItemStack mainHand = inv.getItemInMainHand();
        ItemStack offHand = inv.getItemInOffHand();

        boolean stackedAny = false;
        if (mainHand.getType() == Material.TOTEM_OF_UNDYING && getStars(mainHand) >= MAX_STARSSS) {
            setTotemCharges(mainHand, getTotemCharges(mainHand) + 1);
            refreshLore(mainHand);
            stackedAny = true;
        }
        if (offHand.getType() == Material.TOTEM_OF_UNDYING && getStars(offHand) >= MAX_STARSSS) {
            setTotemCharges(offHand, getTotemCharges(offHand) + 1);
            refreshLore(offHand);
            stackedAny = true;
        }
        if (stackedAny) {
            player.sendMessage(ChatColor.GOLD + "[불토 10★] 레벨업 감지: 추가 부활을 사용하려면 사망 시 채팅 [수락/거절]을 선택하세요.");
        }
        if (mainHand.getType() == Material.SHIELD && getStars(mainHand) >= MAX_STARSSS) {
            UUID pid = player.getUniqueId();
            long now = System.currentTimeMillis();
            long lastPrompt = lastShieldRepairPromptTimeMs.getOrDefault(pid, 0L);
            if (!shieldRepairPromptTokens.containsKey(pid) && (now - lastPrompt) >= SHIELD_REPAIR_PROMPT_COOLDOWN_MS) {
                lastShieldRepairPromptTimeMs.put(pid, now);
                armShieldRepairPrompt(player);
            }
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        UUID pid = player.getUniqueId();
        float fall = player.getFallDistance();
        if (fall > 0.1f) {
            lastFallDistance.put(pid, (double) fall);
        }

        if (event.getTo() != null && event.getTo().getY() > event.getFrom().getY() + 0.08 && !player.isOnGround()) {
            long now = System.currentTimeMillis();
            if (player.isSneaking() || (now - lastAxeSneakTimeMs.getOrDefault(pid, 0L)) <= AXE_SNEAK_WINDOW_MS) {
                tryAxeMegaJump(player);
            }
        }

        if (player.isOnGround()) {
            if (pendingAxeGroundSlam.remove(pid)) {
                pendingBootsGroundSlam.remove(pid);
                lastFallDistance.remove(pid);
                triggerAxeSlam(player, player.getLocation());
            } else if (pendingBootsGroundSlam.remove(pid)) {
                lastFallDistance.remove(pid);
                triggerBootsSlam(player, player.getLocation());
            } else {
                Double recorded = lastFallDistance.remove(pid);
                if (recorded != null && recorded >= BOOTS_SLAM_MIN_FALL) {
                    ItemStack boots = player.getInventory().getBoots();
                    if (boots != null && boots.getType().name().endsWith("_BOOTS") && getStars(boots) >= MAX_STARSSS) {
                        triggerBootsSlam(player, player.getLocation());
                    }
                }
            }
        }
        syncJumpFlightPermission(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        stopTimeStop(id, false);
        BukkitTask ct = chorusStormTasks.remove(id);
        if (ct != null) ct.cancel();
        BukkitTask cs = chorusSneakCancelTasks.remove(id);
        if (cs != null) cs.cancel();
        mining3x3.remove(id);
        helmetEffectsApplied.remove(id);
        furnaceBowEffectsApplied.remove(id);
        enderPearlShieldActive.remove(id);
        activeWebSwings.remove(id);
        lastWebShotMs.remove(id);
        lastBowInstantFireMs.remove(id);
        webFallImmune.remove(id);
        webShockwaveGuard.remove(id);
        stopNimbusCloud(id);
        lastInfiniteJumpTimeMs.remove(id);
        lastNetherStarUseTimeMs.remove(id);
        lastSwordWaveTimeMs.remove(id);
        lastSpearSonicTimeMs.remove(id);
        lastTridentLightningTimeMs.remove(id);
        lastTridentRiptideDashMs.remove(id);
        lastTridentEquipBoltMs.remove(id);
        lastAxeThrowTimeMs.remove(id);
        lastAxeSneakTimeMs.remove(id);
        lastAxeMegaJumpTimeMs.remove(id);
        lastBootsSlamTimeMs.remove(id);
        lastSpearLanceMs.remove(id);
        lastSpearGroundSlamMs.remove(id);
        lastFallDistance.remove(id);
        spearEffectGuard.remove(id);
        lifestealGuard.remove(id);
        reflectingShieldDamage.remove(id);
        recallAxeThrow(id, true);
        recallVerticalAxeAnimated(id, true, false);
        stopAxeArriveWatcher(id);
        axeWarpFallImmune.remove(id);
        bootAlwaysSlamFallImmune.remove(id);
        pendingAxeGroundSlam.remove(id);
        pendingBootsGroundSlam.remove(id);
        lastYonduToggleTick.remove(id);
        recallYonduArrow(id, true);

        extraReviveArmed.remove(id);
        extraRevivePromptTokens.remove(id);
        extraReviveConfirming.remove(id);
        BukkitTask t1 = extraReviveExpiryTasks.remove(id);
        if (t1 != null) t1.cancel();

        shieldRepairPromptTokens.remove(id);
        shieldRepairConfirming.remove(id);
        lastShieldRepairPromptTimeMs.remove(id);
        BukkitTask t2 = shieldRepairExpiryTasks.remove(id);
        if (t2 != null) t2.cancel();
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerRiptide(PlayerRiptideEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (item.getType() != Material.TRIDENT) return;

        axeWarpFallImmune.add(player.getUniqueId());
        bootAlwaysSlamFallImmune.add(player.getUniqueId());

        if (getStars(item) >= MAX_STARSSS) {
            triggerTridentLightningArea(player, player.getLocation());
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (event.getEntity() instanceof Trident trident) {
            tridentFlightHitEntities.remove(trident.getUniqueId());
            Byte done = trident.getPersistentDataContainer().get(tridentHitKey, PersistentDataType.BYTE);
            if (done == null || done != (byte) 1) {
                trident.getPersistentDataContainer().set(tridentHitKey, PersistentDataType.BYTE, (byte) 1);
                Player shooter = (trident.getShooter() instanceof Player p) ? p : null;
                Location strikeLoc = (event.getHitEntity() instanceof LivingEntity hitTarget)
                        ? hitTarget.getLocation()
                        : trident.getLocation();
                triggerTridentLightningArea(shooter, strikeLoc);
            }
            if (trident.getShooter() instanceof Player shooter) {
                Bukkit.getScheduler().runTask(this, () -> tryTridentEquipBolt(shooter, shooter.getInventory().getItemInMainHand()));
            }
            return;
        }

        if (!(event.getEntity() instanceof Arrow arrow)) return;
        Byte flag = arrow.getPersistentDataContainer().get(explosiveArrowKey, PersistentDataType.BYTE);
        if (flag == null || flag != (byte) 1) return;

        Player shooter = (arrow.getShooter() instanceof Player p) ? p : null;
        Location hitLoc = arrow.getLocation();

        arrow.getWorld().createExplosion(hitLoc, BOW_EXPLOSION_POWER, false, false, shooter);
        arrow.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, hitLoc, 2, 0.5, 0.5, 0.5, 0.05);

        for (Entity entity : arrow.getWorld().getNearbyEntities(hitLoc, BOW_EXPLOSION_RADIUS, BOW_EXPLOSION_RADIUS, BOW_EXPLOSION_RADIUS)) {
            if (!(entity instanceof LivingEntity target)) continue;
            if (shooter != null && target.getUniqueId().equals(shooter.getUniqueId())) continue;

            double distance = target.getLocation().distance(hitLoc);
            if (distance > BOW_EXPLOSION_RADIUS) continue;

            double falloff = 1.0 - (distance / BOW_EXPLOSION_RADIUS);
            double extraDmg = BOW_EXPLOSION_EXTRA_DAMAGE * falloff;
            if (extraDmg > 0.5) {
                if (shooter != null) {
                    target.damage(extraDmg, shooter);
                } else {
                    target.damage(extraDmg);
                }
            }
        }

        arrow.remove();
    }

    @EventHandler
    public void onResurrect(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        ItemStack off = p.getInventory().getItemInOffHand();
        ItemStack main = p.getInventory().getItemInMainHand();
        ItemStack totem = (main.getType() == Material.TOTEM_OF_UNDYING) ? main : off;
        if (totem.getType() != Material.TOTEM_OF_UNDYING) return;
        int charges = getTotemCharges(totem);
        if (charges > 1) {
            ItemStack copy = totem.clone();
            ItemMeta m = copy.getItemMeta();
            if (m != null) {
                m.getPersistentDataContainer().set(totemChargesKey, PersistentDataType.INTEGER, charges - 1);
                copy.setItemMeta(m);
            }
            Bukkit.getScheduler().runTask(this, () -> {
                if (main.getType() == Material.TOTEM_OF_UNDYING) p.getInventory().setItemInMainHand(copy);
                else p.getInventory().setItemInOffHand(copy);
            });
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onShieldDamage(PlayerItemDamageEvent event) {
        if (event.getItem().getType() != Material.SHIELD) return;
    }

    @EventHandler
    public void onShootBow(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        ItemStack bow = event.getBow();
        if (bow == null || getStars(bow) <= 0) return;
        if (event.getProjectile() instanceof AbstractArrow arrow) {
            arrow.setDamage(arrow.getDamage() + getStars(bow) * BOW_DAMAGE_PER_STAR);
            if (getStars(bow) >= MAX_STARSSS) {
                arrow.getPersistentDataContainer().set(explosiveArrowKey, PersistentDataType.BYTE, (byte) 1);
            }
        }
    }

    @EventHandler
    public void onSpecialDamageImmunity(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        EntityDamageEvent.DamageCause cause = event.getCause();

        if (cause == EntityDamageEvent.DamageCause.SONIC_BOOM
                && enderPearlShieldActive.contains(player.getUniqueId())) {
            event.setCancelled(true);
            player.getWorld().spawnParticle(Particle.SONIC_BOOM, player.getLocation().add(0, 1.0, 0), 1);
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 1.5f);

            for (Entity nearby : player.getWorld().getNearbyEntities(player.getLocation(), 12.0, 8.0, 12.0)) {
                if (nearby instanceof LivingEntity living && !living.getUniqueId().equals(player.getUniqueId())) {
                    living.damage(ENDER_PEARL_SONIC_REFLECT_DAMAGE, player);
                }
            }
            return;
        }

        if (cause == EntityDamageEvent.DamageCause.FALL) {
            UUID id = player.getUniqueId();
            if (axeWarpFallImmune.remove(id) || bootAlwaysSlamFallImmune.remove(id) || nimbusFallImmune.remove(id) || webFallImmune.remove(id)) {
                event.setCancelled(true);
                return;
            }
            ItemStack boots = player.getInventory().getBoots();
            if (boots != null && boots.getType().name().endsWith("_BOOTS") && getStars(boots) >= MAX_STARSSS) {
                double fall = Math.max(player.getFallDistance(), lastFallDistance.getOrDefault(id, 0.0));
                event.setCancelled(true);
                if (fall >= BOOTS_SLAM_MIN_FALL) {
                    lastFallDistance.remove(id);
                    triggerBootsSlam(player, player.getLocation());
                }
            }
            return;
        }

        if (cause == EntityDamageEvent.DamageCause.FIRE
                || cause == EntityDamageEvent.DamageCause.FIRE_TICK
                || cause == EntityDamageEvent.DamageCause.LAVA
                || cause == EntityDamageEvent.DamageCause.HOT_FLOOR
                || cause == EntityDamageEvent.DamageCause.POISON
                || cause == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
                || cause == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) {
            if (netherStarBlastImmune.contains(player.getUniqueId())) {
                event.setCancelled(true);
                player.setFireTicks(0);
                return;
            }
            ItemStack helmet = player.getInventory().getHelmet();
            if (helmet != null && helmet.getType().name().endsWith("_HELMET") && getStars(helmet) >= MAX_STARSSS) {
                event.setCancelled(true);
                if (cause == EntityDamageEvent.DamageCause.FIRE_TICK || cause == EntityDamageEvent.DamageCause.FIRE) {
                    player.setFireTicks(0);
                }
            }
        }
    }

    @EventHandler
    public void onThrowableHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball ball)) return;
        String type = ball.getPersistentDataContainer().get(throwableTypeKey, PersistentDataType.STRING);
        if (type == null) return;

        Player shooter = (ball.getShooter() instanceof Player p) ? p : null;
        Location loc = ball.getLocation();
        World world = loc.getWorld();
        if (world == null) return;

        boolean inSafeZone = shopSafeZoneListener.isInShopSafeZone(loc);

        if ("smoke".equals(type)) {
            world.playSound(loc, Sound.BLOCK_FIRE_EXTINGUISH, 1.6f, 0.7f);
            new BukkitRunnable() {
                int t = 0;
                @Override
                public void run() {
                    t++;
                    if (t > 120) {
                        cancel();
                        return;
                    }
                    world.spawnParticle(Particle.CAMPFIRE_SIGNAL_SMOKE, loc, 28, 3.6, 1.6, 3.6, 0.02);
                    world.spawnParticle(Particle.CLOUD, loc, 35, 3.8, 1.4, 3.8, 0.03);
                    for (Entity e : world.getNearbyEntities(loc, 5.5, 3.5, 5.5)) {
                        if (e instanceof LivingEntity living && (shooter == null || !living.getUniqueId().equals(shooter.getUniqueId()))) {
                            living.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 40, 1, false, false, false));
                        }
                    }
                }
            }.runTaskTimer(this, 0L, 2L);
            return;
        }

        if ("grenade".equals(type)) {
            world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.75f);
            world.spawnParticle(Particle.EXPLOSION_EMITTER, loc, 3, 0.8, 0.8, 0.8, 0.05);
            if (!inSafeZone) {
                world.createExplosion(loc, GRENADE_EXPLOSION_POWER, true, true, shooter);
                for (Entity e : world.getNearbyEntities(loc, GRENADE_RADIUS, GRENADE_RADIUS, GRENADE_RADIUS)) {
                    if (!(e instanceof LivingEntity target)) continue;
                    if (shooter != null && target.getUniqueId().equals(shooter.getUniqueId())) continue;
                    target.damage(GRENADE_DAMAGE, shooter);
                }
            } else if (shooter != null) {
                shooter.sendMessage(ChatColor.YELLOW + "[안전구역] 상점 25블록 이내에서는 수류탄 피해와 블록 파손이 차단됩니다.");
            }
        }
    }

    @EventHandler
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }
        if (nimbusActivePlayers.contains(player.getUniqueId())) {
            return;
        }
        if (!hasMaxStarLeggings(player)) return;

        event.setCancelled(true);
        player.setAllowFlight(true);
        player.setFlying(false);

        long now = System.currentTimeMillis();
        long last = lastInfiniteJumpTimeMs.getOrDefault(player.getUniqueId(), 0L);
        if (now - last < INFINITE_JUMP_COOLDOWN_MS) return;
        lastInfiniteJumpTimeMs.put(player.getUniqueId(), now);

        ItemStack leggings = player.getInventory().getLeggings();
        double jumpPower = (leggings != null && isTranscended(leggings)) ? 0.95 : 0.78;
        Vector jump = player.getLocation().getDirection().multiply(0.55).setY(jumpPower);
        player.setVelocity(jump);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 0.9f, 1.25f);
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 12, 0.3, 0.1, 0.3, 0.05);
    }

    // ==================== TOTEM COMBAT HOOKS ====================
    @EventHandler
    public void onTotemCombat(EntityDamageByEntityEvent e) {
        if (e.getEntity() instanceof Player) {
            Player victim = (Player) e.getEntity();
            TotemType t = getHeldTotem(victim);
            if (t == TotemType.NULL && Math.random() < 0.15) {
                e.setCancelled(true);
                victim.sendMessage(ChatColor.GRAY + "[무효의 토템] 피해를 무효화했습니다!");
            } else if (t == TotemType.AEGIS) {
                e.setDamage(e.getDamage() * 0.7);
            } else if (t == TotemType.MIRROR && e.getDamager() instanceof LivingEntity) {
                UUID victimId = victim.getUniqueId();
                if (chainDamageGuard.add(victimId)) {
                    try { ((LivingEntity) e.getDamager()).damage(e.getDamage() * 0.25, victim); }
                    finally { chainDamageGuard.remove(victimId); }
                }
            }
        }

        if (e.getDamager() instanceof Player && e.getEntity() instanceof LivingEntity) {
            Player attacker = (Player) e.getDamager();
            LivingEntity target = (LivingEntity) e.getEntity();
            TotemType t = getHeldTotem(attacker);
            if (t == TotemType.GUILLOTINE) {
                Attribute maxHpAttr4689 = attr("max_health");
                double max = (maxHpAttr4689 != null && target.getAttribute(maxHpAttr4689) != null)
                        ? target.getAttribute(maxHpAttr4689).getValue()
                        : 20.0;
                if (target.getHealth() <= max * 0.25 && Math.random() < 0.2) {
                    e.setDamage(9999);
                    attacker.sendMessage(ChatColor.DARK_RED + "[단두대의 토템] 처형 발동!");
                }
            } else if (t == TotemType.THUNDER && Math.random() < 0.15) {
                target.getWorld().strikeLightningEffect(target.getLocation());
                UUID attackerId = attacker.getUniqueId();
                if (chainDamageGuard.add(attackerId)) {
                    try { target.damage(6.0, attacker); }
                    finally { chainDamageGuard.remove(attackerId); }
                }
            } else if (t == TotemType.EXECUTIONER && target.getPersistentDataContainer().has(KEY_WAVE_MOB, PersistentDataType.BYTE)) {
                e.setDamage(e.getDamage() * 1.25);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onTotemResurrect(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        PlayerInventory inv = player.getInventory();
        ItemStack mainHand = inv.getItemInMainHand();
        ItemStack offHand = inv.getItemInOffHand();

        boolean mainIsMaxTotem = mainHand.getType() == Material.TOTEM_OF_UNDYING && getStars(mainHand) >= MAX_STARSSS;
        boolean offIsMaxTotem = offHand.getType() == Material.TOTEM_OF_UNDYING && getStars(offHand) >= MAX_STARSSS;
        if (!mainIsMaxTotem && !offIsMaxTotem) return;

        UUID uuid = player.getUniqueId();
        if (extraReviveArmed.remove(uuid)) {
            extraRevivePromptTokens.remove(uuid);
            event.setCancelled(false);
            player.sendMessage(Component.text("[불토 10★] 추가 부활이 발동되었습니다!", NamedTextColor.AQUA));
            return;
        }

        event.setCancelled(true);
        if (player.getLevel() < EXTRA_REVIVE_LEVEL_COST) {
            player.sendMessage(Component.text("[불토 10★] 추가 부활에 레벨 " + EXTRA_REVIVE_LEVEL_COST + "이 필요합니다.", NamedTextColor.RED));
            return;
        }
        if (!extraRevivePromptTokens.containsKey(uuid)) {
            armExtraRevivePrompt(player);
        }
    }

    private void syncAllPlayerStates(Player p) {
        syncChestplateMaxHealth(p);
        syncJumpFlightPermission(p);
        syncHelmetNightVision(p);
        syncFurnaceAndBowInfiniteEffects(p);
        clearShieldCooldownIfMax(p);
    }

    private ItemStack createGachaBox(int amount) {
        ItemStack box = new ItemStack(Material.CHEST, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = box.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.LIGHT_PURPLE + "스타포스 가챠 상자");
            meta.setLore(List.of(ChatColor.GRAY + "땅에 설치하면 열립니다."));
            meta.getPersistentDataContainer().set(new NamespacedKey(this, "sf_gacha_box"), PersistentDataType.BYTE, (byte) 1);
            box.setItemMeta(meta);
        }
        return box;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGachaBoxPlace(BlockPlaceEvent event) {
        ItemStack hand = event.getItemInHand();
        if (!hand.hasItemMeta() || !hand.getItemMeta().getPersistentDataContainer()
                .has(new NamespacedKey(this, "sf_gacha_box"), PersistentDataType.BYTE)) return;
        event.setCancelled(true); // 블록은 놓지 않고 연출만
        Player player = event.getPlayer();
        Location loc = event.getBlock().getLocation().add(0.5, 0.2, 0.5);
        EquipmentSlot slot = event.getHand();
        // 설치 이벤트가 끝난 다음 틱에 상자를 1개 소모
        Bukkit.getScheduler().runTask(this, () -> {
            ItemStack current = player.getInventory().getItem(slot);
            if (current == null || !current.hasItemMeta() || !current.getItemMeta().getPersistentDataContainer()
                    .has(new NamespacedKey(this, "sf_gacha_box"), PersistentDataType.BYTE)) return;
            current.setAmount(current.getAmount() - 1);
            openGachaBox(player, loc);
        });
    }

    private void openGachaBox(Player player, Location loc) {
        int roll = ThreadLocalRandom.current().nextInt(100);
        ItemStack prize = rollDiamondGachaItem(roll);
        String grade = roll < 45 ? ChatColor.GRAY + "일반" : roll < 70 ? ChatColor.GREEN + "고급"
                : roll < 85 ? ChatColor.AQUA + "희귀" : roll < 95 ? ChatColor.LIGHT_PURPLE + "영웅"
                : ChatColor.GOLD + "" + ChatColor.BOLD + "전설";
        ItemMeta meta = prize.getItemMeta();
        if (meta != null) {
            List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
            lore.add(ChatColor.WHITE + "등급: " + grade);
            meta.setLore(lore);
            prize.setItemMeta(meta);
        }

        for (int i = 0; i < 8; i++) {
            Bukkit.getScheduler().runTaskLater(this, () -> launchGachaFirework(loc), i * 5L);
        }
        Bukkit.getScheduler().runTaskLater(this, () -> {
            String name = getItemDisplayName(prize);
            if (player.isOnline()) {
                giveOrDrop(player, prize);
                player.sendMessage(ChatColor.GOLD + "[가챠] [" + grade + ChatColor.GOLD + "] " + name + ChatColor.GOLD + " 획득!");
            } else {
                loc.getWorld().dropItemNaturally(loc, prize);
            }
            if (roll >= 95) {
                Bukkit.broadcastMessage(ChatColor.GOLD + "★ [전설] " + player.getName() + "님이 " + name + ChatColor.GOLD + "을(를) 뽑았습니다! ★");
            }
        }, 45L);
    }

    private void launchGachaFirework(Location loc) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        Location at = loc.clone().add(rng.nextDouble(-1.5, 1.5), rng.nextDouble(0.5, 2.5), rng.nextDouble(-1.5, 1.5));
        Firework fw = (Firework) at.getWorld().spawnEntity(at, EntityType.FIREWORK_ROCKET);
        FireworkMeta meta = fw.getFireworkMeta();
        meta.addEffect(FireworkEffect.builder()
                .with(FireworkEffect.Type.BALL_LARGE)
                .withColor(Color.fromRGB(rng.nextInt(256), rng.nextInt(256), rng.nextInt(256)))
                .withFade(Color.WHITE)
                .flicker(true)
                .build());
        fw.setFireworkMeta(meta);
        fw.getPersistentDataContainer().set(new NamespacedKey(this, "sf_gacha_firework"), PersistentDataType.BYTE, (byte) 1);
        fw.detonate();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onGachaFireworkDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Firework fw && fw.getPersistentDataContainer()
                .has(new NamespacedKey(this, "sf_gacha_firework"), PersistentDataType.BYTE)) {
            event.setCancelled(true);
        }
    }

    private ItemStack createSureEnhanceTicket(int amount) {
        return createScroll("sure_enhance", ChatColor.GOLD + "강화 확정권", "인벤토리에서 집어 장비 위에 클릭하면 100% +1성", amount);
    }

    private ItemStack createSureTranscendTicket(int amount) {
        return createScroll("sure_transcend", ChatColor.AQUA + "초월 확정권", "인벤토리에서 집어 10성 장비 위에 클릭하면 100% 초월", amount);
    }

    private void giveOrDrop(Player player, ItemStack item) {
        player.getInventory().addItem(item).values()
                .forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
    }

    @EventHandler
    public void onSureTicketUse(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        ItemStack ticket = event.getCursor();
        if (ticket == null || !ticket.hasItemMeta()) return;
        String type = ticket.getItemMeta().getPersistentDataContainer().get(scrollTypeKey, PersistentDataType.STRING);
        boolean enhance = "sure_enhance".equals(type);
        if (!enhance && !"sure_transcend".equals(type)) return;
        if (!(event.getClickedInventory() instanceof PlayerInventory) || !event.isLeftClick()) return;
        ItemStack target = event.getCurrentItem();
        if (target == null || !isTargetEquipment(target.getType()) || target.getAmount() != 1) return;
        event.setCancelled(true);

        int stars = getStars(target);
        if (enhance) {
            if (stars >= MAX_STARSSS) {
                player.sendMessage(ChatColor.RED + "이미 10성입니다.");
                return;
            }
            setStarsAndStats(target, stars + 1);
        } else {
            if (stars < MAX_STARSSS || isTranscended(target)) {
                player.sendMessage(ChatColor.RED + "초월하지 않은 10성 장비에만 쓸 수 있습니다.");
                return;
            }
            setTranscended(target, true);
        }
        refreshLore(target);
        event.setCurrentItem(target);
        ticket.setAmount(ticket.getAmount() - 1);
        player.setItemOnCursor(ticket);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.2f);
        player.sendMessage(ChatColor.GREEN + (enhance ? "[확정권] " + (stars + 1) + "성 강화 성공!" : "[확정권] 초월 성공!"));
        Bukkit.getScheduler().runTask(this, () -> syncAllPlayerStates(player));
    }

    private void onWaveClear(Player owner, int stage) {
        waveActive = false;
        owner.getWorld().playSound(owner.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        Bukkit.broadcastMessage(ChatColor.GOLD + "★ [웨이브 클리어] " + owner.getName() + "님이 제 " + stage + " 단계를 정복했습니다!");

        owner.getInventory().addItem(createStardust(stage * 3));

        int enhanceTickets = 1 + (stage - 1) / 3;              // 1~3단계 1장 … 10단계 4장
        int transcendTickets = stage >= 10 ? 2 : (stage >= 8 ? 1 : 0);
        giveOrDrop(owner, createSureEnhanceTicket(enhanceTickets));
        if (transcendTickets > 0) giveOrDrop(owner, createSureTranscendTicket(transcendTickets));
        owner.sendMessage(ChatColor.GOLD + "[웨이브 보상] 강화 확정권 " + enhanceTickets + "장"
                + (transcendTickets > 0 ? ", 초월 확정권 " + transcendTickets + "장" : "") + " 지급!");

        ItemStack offered = altarOfferings.remove(owner.getUniqueId());
        if (offered == null || !offered.hasItemMeta()) return;
        NamespacedKey altarKey = new NamespacedKey(this, "sf_altar_id");
        String altarId = offered.getItemMeta().getPersistentDataContainer().get(altarKey, PersistentDataType.STRING);
        if (altarId == null) return;

        PlayerInventory inv = owner.getInventory();
        for (int slot = 0; slot < inv.getSize(); slot++) {
            ItemStack item = inv.getItem(slot);
            if (item == null || !item.hasItemMeta()
                    || !altarId.equals(item.getItemMeta().getPersistentDataContainer().get(altarKey, PersistentDataType.STRING))) continue;

            int cur = getStars(item);
            int next = stage >= 6 ? MAX_STARSSS : Math.min(MAX_STARSSS, cur + (stage >= 4 ? 2 : 1));
            setStarsAndStats(item, next);
            if (stage >= 9) setTranscended(item, true);
            refreshLore(item);
            inv.setItem(slot, item);
            syncAllPlayerStates(owner);
            owner.sendMessage(ChatColor.GREEN + "[제단 보상] 등록 장비가 " + next + "성" + (stage >= 9 ? " + 초월" : "") + "이 되었습니다!");
            return;
        }
        owner.sendMessage(ChatColor.RED + "[제단] 등록한 장비가 인벤토리에 없어 강화 보상을 받지 못했습니다.");
    }

    @EventHandler
    public void onWaveMobDeath(EntityDeathEvent e) {
        if (activeWaveMobs.remove(e.getEntity().getUniqueId())) {
            e.getDrops().add(createStardust(1));
        }
    }

    // ==================== 통합 전투 / 피해 / 내구도 이벤트 ====================

    @EventHandler(priority = EventPriority.HIGH)
    public void onWeaponSpecialHit(EntityDamageByEntityEvent event) {
        if (event.isCancelled()) return;
        long now = System.currentTimeMillis();

        if (event.getEntity() instanceof Player defender) {
            UUID defId = defender.getUniqueId();
            if (armorDefDebuffUntilMs.getOrDefault(defId, 0L) > now) {
                event.setDamage(event.getDamage() * 1.35);
            }
            if (!isNullTotemActive(defender.getLocation(), WAVE_NULL_RADIUS)) {
                Set<String> defTotems = getHeldTotems(defender);
                if (defTotems.contains("armor1")) event.setDamage(event.getDamage() * 0.85);
                if (defTotems.contains("mirror") && !mirrorGuard.contains(defId) && event.getDamager() instanceof LivingEntity atk) {
                    mirrorGuard.add(defId);
                    try { atk.damage(event.getDamage() * 0.45, defender); } finally { mirrorGuard.remove(defId); }
                }
            }
            if (defender.isBlocking() && !reflectingShieldDamage.contains(defId) && getEquippedTenStarShield(defender) != null) {
                Entity src = (event.getDamager() instanceof Projectile pr && pr.getShooter() instanceof Entity se) ? se : event.getDamager();
                if (src instanceof LivingEntity living && !living.equals(defender)) {
                    double reflected = event.getDamage() * TEN_STAR_SHIELD_REFLECT_RATIO;
                    if (reflected > 0.0) {
                        reflectingShieldDamage.add(defId);
                        try {
                            living.damage(reflected, defender);
                            Bukkit.getScheduler().runTask(this, () -> clearShieldCooldownIfMax(defender));
                        } finally {
                            reflectingShieldDamage.remove(defId);
                        }
                    }
                }
            }
        }

        Player player = null;
        if (event.getDamager() instanceof Player p) player = p;
        else if (event.getDamager() instanceof Projectile pr && pr.getShooter() instanceof Player p) player = p;
        if (player == null) return;

        UUID atkId = player.getUniqueId();
        if (guillotinePenaltyUntilMs.getOrDefault(atkId, 0L) > now) {
            event.setDamage(event.getDamage() * 0.5);
        }

        if (!isNullTotemActive(player.getLocation(), WAVE_NULL_RADIUS) && event.getEntity() instanceof LivingEntity target) {
            Set<String> atkTotems = getHeldTotems(player);
            if (atkTotems.contains("weapon1")) event.setDamage(event.getDamage() * 1.15);
            if (event.getDamager() instanceof Projectile && atkTotems.contains("range1")) event.setDamage(event.getDamage() * 1.20);

            double maxHp = getMaxHealthSafeEntity(target);
            if (atkTotems.contains("execution") && target.getHealth() / maxHp < 0.25) {
                event.setDamage(event.getDamage() * 1.5);
            }
            if (atkTotems.contains("guillotine") && !guillotineGuard.contains(atkId)) {
                guillotineGuard.add(atkId);
                try {
                    if (target.getHealth() < GUILLOTINE_HP_THRESHOLD) {
                        target.setHealth(0.0);
                        guillotinePenaltyUntilMs.put(atkId, now + 8_000L);
                        armorDefDebuffUntilMs.put(atkId, now + 8_000L);
                        player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 160, 1, false, false, true));
                        player.sendMessage(ChatColor.DARK_RED + "[단두대] 처형 성공! 8초간 패널티 적용.");
                    } else {
                        armorDefDebuffUntilMs.put(atkId, now + 5_000L);
                        player.sendMessage(ChatColor.RED + "[단두대] 처형 실패! 5초간 방어력 감소.");
                    }
                } finally {
                    guillotineGuard.remove(atkId);
                }
            }
        }

        ItemStack weapon = player.getInventory().getItemInMainHand();
        int stars = getStars(weapon);
        boolean awakenedWeapon = isAwakened(weapon);
        if (awakenedWeapon && event.getEntity() instanceof LivingEntity) {
            event.setDamage(event.getDamage() * getAwakenDamageMultiplier(weapon));
        }
        if (weapon.getType().name().endsWith("_SWORD") && stars >= MAX_STARSSS && event.getFinalDamage() > 0.0) {
            double maxHp = getMaxHealthSafe(player);
            if (!lifestealGuard.contains(atkId) && player.getHealth() < maxHp) {
                lifestealGuard.add(atkId);
                try {
                    double baseRatio = isTranscended(weapon) ? SWORD_TRANSCEND_LIFESTEAL_RATIO : SWORD_LIFESTEAL_RATIO;
                    double ratio = baseRatio + (awakenedWeapon ? 0.10 : 0.0);
                    player.setHealth(Math.min(maxHp, player.getHealth() + event.getFinalDamage() * ratio));
                } finally {
                    lifestealGuard.remove(atkId);
                }
            }
            if ((isTranscended(weapon) || awakenedWeapon) && canUseSwordWave(player)) {
                player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.2f, 0.75f);
                player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, player.getEyeLocation().add(player.getLocation().getDirection().multiply(2.0)), awakenedWeapon ? 6 : 3);
                if (awakenedWeapon && event.getEntity() instanceof LivingEntity target) {
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, 1, false, false, true));
                }
            }
        } else if (weapon.getType().name().endsWith("_AXE") && stars >= MAX_STARSSS && awakenedWeapon && event.getEntity() instanceof LivingEntity target) {
            target.setFireTicks(Math.max(target.getFireTicks(), 80));
            target.getWorld().spawnParticle(Particle.FLAME, target.getLocation().add(0, 1, 0), 10, 0.3, 0.3, 0.3, 0.05);
        } else if (weapon.getType() == Material.TRIDENT && stars >= MAX_STARSSS && awakenedWeapon && event.getEntity() instanceof LivingEntity target) {
            target.getWorld().strikeLightningEffect(target.getLocation());
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 1, false, false, true));
        } else if (isPlainSpear(weapon.getType()) && stars >= MAX_STARSSS) {
            Location c = event.getEntity().getLocation().add(0, 1, 0);
            c.getWorld().spawnParticle(Particle.SONIC_BOOM, c, awakenedWeapon ? 4 : 2);
            double sonicDmg = SPEAR_SONIC_DAMAGE * (awakenedWeapon ? 1.25 : 1.0);
            double sonicRad = SPEAR_SONIC_RADIUS + (awakenedWeapon ? 1.5 : 0.0);
            // 음파 피해가 이 이벤트를 다시 부르므로, 안쪽 호출에서는 음파를 또 터뜨리지 않음
            if (chainDamageGuard.add(atkId)) {
                try {
                    for (Entity e : c.getWorld().getNearbyEntities(c, sonicRad, sonicRad, sonicRad)) {
                        if (e instanceof LivingEntity le && !le.getUniqueId().equals(atkId)) le.damage(sonicDmg, player);
                    }
                } finally {
                    chainDamageGuard.remove(atkId);
                }
            }
        }
    }

    private void openAltarGUI(Player p) {
        Inventory gui = Bukkit.createInventory(null, 27, ChatColor.DARK_PURPLE + "고대 신전 제단 - 단계 선택");
        ItemStack offered = altarOfferings.get(p.getUniqueId());

        ItemStack info = new ItemStack(offered != null ? offered.getType() : Material.BARRIER);
        ItemMeta im = info.getItemMeta();
        if (im != null) {
            im.setDisplayName(offered != null ? ChatColor.GOLD + "등록된 장비: " + getItemDisplayName(offered) : ChatColor.RED + "등록된 장비 없음 (손에 들고 우클릭)");
            im.setLore(Arrays.asList(
                    ChatColor.GRAY + "1~5단계: 스타포스 +1~2 상승 & 재료",
                    ChatColor.AQUA + "6~8단계: 등록 장비 10강(10성) 달성!",
                    ChatColor.LIGHT_PURPLE + "9~10단계: 등록 장비 10강 + 초월 완성!"
            ));
            info.setItemMeta(im);
        }
        gui.setItem(4, info);

        for (int stage = 1; stage <= 10; stage++) {
            Material icon = (stage <= 5) ? Material.IRON_SWORD : (stage <= 8 ? Material.DIAMOND_SWORD : Material.NETHERITE_SWORD);
            ChatColor color = (stage <= 5) ? ChatColor.GREEN : (stage <= 8 ? ChatColor.AQUA : ChatColor.LIGHT_PURPLE);
            ItemStack btn = new ItemStack(icon);
            ItemMeta bm = btn.getItemMeta();
            if (bm != null) {
                bm.setDisplayName(color + "제 " + stage + " 단계 웨이브");
                List<String> lore = new ArrayList<>();
                lore.add(ChatColor.GRAY + "난이도: " + (stage <= 3 ? "초반" : (stage <= 6 ? "중반" : "고난도")));
                if (stage <= 5) lore.add(ChatColor.YELLOW + "보상: 스타더스트 + 강화 단계 상승");
                else if (stage <= 8) lore.add(ChatColor.AQUA + "보상: 등록 장비 10성(10강) 확정!");
                else lore.add(ChatColor.LIGHT_PURPLE + "보상: 등록 장비 10성 + 초월 확정!");
                bm.setLore(lore);
                btn.setItemMeta(bm);
            }
            gui.setItem(8 + stage, btn);
        }

        p.openInventory(gui);
    }

    private void openEnchantGui(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, ENCHANT_GUI_TITLE);
        inv.setItem(13, makeGuiItem(Material.ENCHANTING_TABLE, ChatColor.LIGHT_PURPLE + "옵션 재설정", List.of(ChatColor.GRAY + "무작위 인챈트 줄 수를 재설정합니다.")));
        p.openInventory(inv);
    }

    private void openEnchantGui(Player player, ItemStack handItem) {
        Inventory gui = Bukkit.createInventory(null, 27, ENCHANT_GUI_TITLE);
        fillBorder(gui, Material.PURPLE_STAINED_GLASS_PANE);

        int lines = getEnchantLines(handItem);
        gui.setItem(13, handItem.clone());

        ItemStack infoBtn = new ItemStack(Material.ENCHANTING_TABLE);
        ItemMeta infoMeta = infoBtn.getItemMeta();
        if (infoMeta != null) {
            infoMeta.setDisplayName(ChatColor.LIGHT_PURPLE + "마법부여 실행 (주문서 1장 소모)");
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.WHITE + "현재 인챈트 줄 수: " + ChatColor.YELLOW + lines + "줄 " + ChatColor.GRAY + "(최대 " + MAX_ENCHANT_LINES + "줄)");
            if (lines < MAX_ENCHANT_LINES) {
                lore.add(ChatColor.GREEN + "줄 확장 확률: " + (int) (LINE_EXPAND_CHANCE * 100) + "%");
            } else {
                lore.add(ChatColor.GOLD + "이미 최대 줄 수에 도달했습니다!");
            }
            lore.add(ChatColor.GRAY + "※ 줄 수는 절대 줄어들지 않습니다.");
            lore.add("");
            lore.add(ChatColor.AQUA + "클릭하여 인챈트를 재설정합니다.");
            infoMeta.setLore(lore);
            infoBtn.setItemMeta(infoMeta);
        }
        gui.setItem(22, infoBtn);

        player.openInventory(gui);
    }

    // ==================== GUI (강화 / 마법부여 / 용광로 / 초월) ====================

    private void openEnhanceGui(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, ENHANCE_GUI_TITLE);
        ItemStack btn = makeGuiItem(Material.ANVIL, ChatColor.GOLD + "강화 실행", List.of(ChatColor.GRAY + "손에 든 장비를 스타포스 강화합니다."));
        inv.setItem(13, btn);
        p.openInventory(inv);
    }

    private void openEnhanceGui(Player player, ItemStack handItem) {
        Inventory gui = Bukkit.createInventory(null, 27, ENHANCE_GUI_TITLE);
        fillBorder(gui, Material.GRAY_STAINED_GLASS_PANE);

        int stars = getStars(handItem);
        gui.setItem(13, handItem.clone());

        ItemStack btn = new ItemStack(Material.ANVIL);
        ItemMeta meta = btn.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GOLD + "스타포스 강화 실행 (주문서 1장 소모)");
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.YELLOW + "현재 성급: " + "★".repeat(stars) + "☆".repeat(MAX_STARSSS - stars) + " (" + stars + "/" + MAX_STARSSS + ")");
            if (stars >= MAX_STARSSS) {
                lore.add(ChatColor.GOLD + "이미 최대 성급입니다!");
            } else {
                double[] rate = getRateForItem(handItem.getType(), stars);
                double success = rate[0] * 100;
                double destroy = rate[1] * 100;
                double fail = Math.max(0, 100.0 - success - destroy);
                if (isSpear(handItem.getType())) {
                    lore.add(ChatColor.LIGHT_PURPLE + "※ 창 계열 강화 확률 패널티 적용");
                }
                lore.add(ChatColor.GREEN + String.format("성공 확률: %.1f%%", success));
                lore.add(ChatColor.RED + String.format("실패(1성 하락) 확률: %.1f%%", fail));
                lore.add(ChatColor.DARK_RED + String.format("파괴 확률: %.1f%%", destroy));
                lore.add("");
                lore.add(ChatColor.GOLD + "강화 안정제가 있으면 실패 시 자동 사용 (별 유지·파괴 방지)");
                lore.add(ChatColor.AQUA + "클릭하여 강화를 시도합니다.");
            }
            meta.setLore(lore);
            btn.setItemMeta(meta);
        }
        gui.setItem(22, btn);

        player.openInventory(gui);
    }

    private void openFurnaceGui(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, FURNACE_GUI_TITLE);
        inv.setItem(11, makeGuiItem(Material.GLOWSTONE_DUST, ChatColor.YELLOW + "스타더스트 분해", List.of(ChatColor.GRAY + "손의 장비를 분해해 스타더스트를 얻습니다.")));
        inv.setItem(15, makeGuiItem(Material.NETHERITE_INGOT, ChatColor.AQUA + "초월석 제작", List.of(ChatColor.GRAY + "스타더스트로 초월 시도를 준비합니다.")));
        p.openInventory(inv);
    }

    private void openFurnaceRecycleGui(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, FURNACE_GUI_TITLE);
        fillBorder(gui, Material.BLACK_STAINED_GLASS_PANE);

        ItemStack decomposeBtn = new ItemStack(Material.IRON_PICKAXE);
        ItemMeta dMeta = decomposeBtn.getItemMeta();
        if (dMeta != null) {
            dMeta.setDisplayName(ChatColor.GOLD + "손에 든 장비 분해 (별가루 지급)");
            dMeta.setLore(List.of(
                    ChatColor.GRAY + "초월 장비는 분해 불가",
                    ChatColor.GRAY + "0~2★/잔재: 1 · 3~5★: 2 · 6~7★: 4 · 8~9★: 5 · 10★: 10"
            ));
            decomposeBtn.setItemMeta(dMeta);
        }
        gui.setItem(11, decomposeBtn);

        ItemStack synthBtn = new ItemStack(Material.QUARTZ);
        ItemMeta sMeta = synthBtn.getItemMeta();
        if (sMeta != null) {
            sMeta.setDisplayName(ChatColor.AQUA + "합치기 (별가루 9개 또는 잔재 9개 → 안정제 1개)");
            synthBtn.setItemMeta(sMeta);
        }
        gui.setItem(15, synthBtn);
        player.openInventory(gui);

    }

    private void openGachaGUI(Player p) {
        Inventory gui = Bukkit.createInventory(null, 27, ChatColor.LIGHT_PURPLE + "토템·장비 뽑기 상인");
        gui.setItem(4, createGuiItem(Material.BOOK, ChatColor.GOLD + "뽑기 확률 안내",
                ChatColor.GREEN + "레어 (60%): 철 도구·방어구 / 하위 토템",
                ChatColor.GOLD + "에픽 (27%): 금 방어구 / 중위 토템",
                ChatColor.AQUA + "신화 (10%): 다이아몬드 장비 / 상위 토템",
                ChatColor.LIGHT_PURPLE + "레전더리 (3%): 네더라이트 장비 / 최종 토템"));

        gui.setItem(11, createGuiItem(Material.TOTEM_OF_UNDYING, ChatColor.YELLOW + "1회 뽑기",
                ChatColor.GRAY + "스타더스트 5개 소모", ChatColor.GREEN + "클릭하여 1회 뽑기!"));
        gui.setItem(15, createGuiItem(Material.NETHERITE_SWORD, ChatColor.LIGHT_PURPLE + "10연차 뽑기",
                ChatColor.GRAY + "스타더스트 45개 소모 (할인)", ChatColor.GREEN + "클릭하여 10회 연속 뽑기!"));
        p.openInventory(gui);
    }

    private void openShopGUI(Player p) {
        Inventory gui = Bukkit.createInventory(null, 27, ChatColor.GOLD + "SF 스타포스 상점");
        gui.setItem(11, createGuiItem(Material.GLOWSTONE_DUST, ChatColor.AQUA + "스타더스트 x5",
                ChatColor.GRAY + "에메랄드 1개와 교환 (클릭)", ChatColor.YELLOW + "비용: 에메랄드 1개"));
        gui.setItem(15, createGuiItem(Material.NETHER_STAR, ChatColor.LIGHT_PURPLE + "뽑기 상인 안내",
                ChatColor.GRAY + "옆에 있는 가챠 상인을 우클릭하면", ChatColor.WHITE + "토템·장비 뽑기 GUI가 열립니다!"));
        p.openInventory(gui);
    }

    // ==================== SHOP ====================

    private void openShopGui(Player player) {
        Inventory inv = Bukkit.createInventory(null, 9, ChatColor.GREEN + "스타포스 상점");
        inv.setItem(0, createStardust(1));
        inv.setItem(1, createCustomItem(Material.WHITE_WOOL, "CLOUD", "§f§l근두운", "안전구역/이동용"));
        inv.setItem(2, createCustomItem(Material.CLOCK, "TIME_CLOCK", "§e§l타임스톱 시계", "시간 정지"));
        inv.setItem(3, createCustomItem(Material.FIRE_CHARGE, "GRENADE", "§6§l수류탄", "폭발 투척"));
        player.openInventory(inv);
    }

    // ==================== TOTEMS (22 TYPES) & GACHA MERCHANT ====================

    private void openTotemGui(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_PURPLE + "토템 보관함 (22종)");
        for (int i = 0; i < TOTEM_IDS.size() && i < 27; i++) {
            String id = TOTEM_IDS.get(i);
            inv.setItem(i, createTotemItem(id));
        }
        player.openInventory(inv);
    }

    private void openTranscendGui(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, TRANSCEND_GUI_TITLE);
        inv.setItem(13, makeGuiItem(Material.ECHO_SHARD, ChatColor.DARK_AQUA + "초월 시도 (5%)", List.of(ChatColor.GRAY + "10성 장비에 초월을 시도합니다.")));
        p.openInventory(inv);
    }

    private void openTranscendGui(Player player, ItemStack handItem) {
        Inventory gui = Bukkit.createInventory(null, 27, TRANSCEND_GUI_TITLE);
        fillBorder(gui, Material.CYAN_STAINED_GLASS_PANE);

        gui.setItem(13, handItem.clone());

        ItemStack btn = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = btn.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.AQUA + "초월석 강화 실행 (초월석 1개 소모)");
            List<String> lore = new ArrayList<>();
            if (isTranscended(handItem)) {
                lore.add(ChatColor.LIGHT_PURPLE + "이미 초월된 장비입니다!");
            } else {
                lore.add(ChatColor.GREEN + String.format("성공 확률: %.1f%%", TRANSCEND_SUCCESS_RATE * 100.0));
                lore.add(ChatColor.GRAY + "실패 시 장비가 파괴되지 않고 유지됩니다.");
                lore.add(ChatColor.YELLOW + "초월 효과: " + getTranscendDescription(handItem.getType()));
                lore.add("");
                lore.add(ChatColor.AQUA + "클릭하여 초월석 강화를 시도합니다.");
            }
            meta.setLore(lore);
            btn.setItemMeta(meta);
        }
        gui.setItem(22, btn);

        player.openInventory(gui);
    }

    private int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return def; }
    }

    // ==================== GACHA SYSTEM ====================
    private void performGacha(Player p, int count) {
        Random rand = new Random();
        for (int i = 0; i < count; i++) {
            Rarity rarity = rollRarity(rand);
            boolean giveTotem = rand.nextBoolean();

            if (giveTotem) {
                List<TotemType> pool = new ArrayList<>();
                for (TotemType t : TotemType.values()) {
                    if (t.rarity == rarity) pool.add(t);
                }
                TotemType picked = pool.get(rand.nextInt(pool.size()));
                p.getInventory().addItem(createTotem(picked));
                p.sendMessage(ChatColor.YELLOW + "[뽑기] " + rarity.color + "[" + rarity.label + "] "
                        + ChatColor.WHITE + picked.displayName + " (" + picked.description + ")");
            } else {
                ItemStack gear = createRarityGear(rarity, rand);
                ItemMeta gearMeta = gear.getItemMeta();
                if (gearMeta != null) {
                    gearMeta.getPersistentDataContainer().set(gachaItemKey, PersistentDataType.BYTE, (byte) 1);
                    gear.setItemMeta(gearMeta);
                }
                p.getInventory().addItem(gear);
                p.sendMessage(ChatColor.YELLOW + "[뽑기] " + rarity.color + "[" + rarity.label + "] "
                        + ChatColor.WHITE + getItemDisplayName(gear));
            }

            if (rarity == Rarity.LEGENDARY) {
                Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "★ [레전더리!] " + p.getName() + "님이 최종 등급을 뽑았습니다!");
                p.getWorld().playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
            } else if (rarity == Rarity.MYTHIC) {
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);
            }
        }
    }

    private void recallAxeThrow(UUID playerId, boolean returnToInventory) {
        ActiveAxeThrow active = activeAxeThrows.remove(playerId);
        if (active == null) return;
        active.task().cancel();
        if (!active.display().isDead()) active.display().remove();
        if (!returnToInventory) return;

        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline() || player.isDead()) return;

        PlayerInventory inv = player.getInventory();
        ItemStack existing = inv.getItem(active.slot());
        if (existing == null || existing.getType().isAir()) {
            inv.setItem(active.slot(), active.snapshot());
        } else {
            HashMap<Integer, ItemStack> overflow = inv.addItem(active.snapshot());
            for (ItemStack drop : overflow.values()) {
                if (drop != null && !drop.getType().isAir()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }
        }
        player.updateInventory();
    }

    private void recallVerticalAxe(UUID playerId, boolean returnItem) {
        recallVerticalAxeAnimated(playerId, returnItem, returnItem);
    }

    private void recallVerticalAxeAnimated(UUID playerId, boolean returnItem, boolean animate) {
        verticalAxeEmbedded.remove(playerId);
        verticalAxeEmbedTimeMs.remove(playerId);
        verticalAxeLocations.remove(playerId);
        ActiveVerticalAxe active = activeVerticalAxes.remove(playerId);
        if (active == null) return;
        active.task().cancel();

        ItemDisplay display = active.display();
        Player owner = Bukkit.getPlayer(playerId);

        if (!animate || !returnItem || owner == null || !owner.isOnline() || !display.isValid()
                || !owner.getWorld().equals(display.getWorld())) {
            if (display.isValid()) display.remove();
            if (returnItem && owner != null && owner.isOnline()) {
                giveVerticalAxeItem(owner, active);
            }
            return;
        }

        if (!verticalAxeRecalling.add(playerId)) {
            if (display.isValid()) display.remove();
            giveVerticalAxeItem(owner, active);
            return;
        }

        float zBiasRad = (float) Math.toRadians(-45.0);
        AtomicReference<BukkitTask> ref = new AtomicReference<>();
        BukkitTask retTask = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            int tick = 0;

            @Override
            public void run() {
                tick++;
                Player p = Bukkit.getPlayer(playerId);
                BukkitTask self = ref.get();
                if (p == null || !p.isOnline() || !display.isValid() || tick > 60) {
                    verticalAxeRecalling.remove(playerId);
                    if (display.isValid()) display.remove();
                    if (p != null && p.isOnline()) giveVerticalAxeItem(p, active);
                    if (self != null) self.cancel();
                    return;
                }

                Location target = p.getEyeLocation().clone().add(0, -0.2, 0);
                Location cur = display.getLocation();
                Vector toOwner = target.toVector().subtract(cur.toVector());
                double dist = toOwner.length();

                if (dist <= 2.1) {
                    verticalAxeRecalling.remove(playerId);
                    if (display.isValid()) display.remove();
                    p.playSound(p.getLocation(), Sound.ITEM_TRIDENT_RETURN, 1.0f, 1.15f);
                    p.getWorld().strikeLightningEffect(p.getLocation());
                    p.setFireTicks(0);
                    giveVerticalAxeItem(p, active);
                    if (self != null) self.cancel();
                    return;
                }

                Location next = cur.clone().add(toOwner.normalize().multiply(2.85));
                float spinX = tick * (AXE_SPIN_STEP * 1.5f);
                Quaternionf gravityWheelRot = new Quaternionf()
                        .rotationY((float) (Math.PI / 2.0))
                        .rotateX(spinX)
                        .rotateZ(zBiasRad);
                display.teleport(next);
                display.setTransformation(new Transformation(
                        new Vector3f(0f, -0.35f, 0f),
                        gravityWheelRot,
                        new Vector3f(2.5f, 2.5f, 2.5f),
                        new Quaternionf()
                ));

                if (isTranscended(active.item())) {
                    p.getWorld().spawnParticle(Particle.FLAME, next, 4, 0.25, 0.25, 0.25, 0.02);
                }
            }
        }, 1L, 1L);
        ref.set(retTask);
    }

    private void recallYonduArrow(UUID playerId, boolean returnBow) {
        ActiveYonduArrow active = activeYonduArrows.remove(playerId);
        if (active == null) return;
        try { active.task().cancel(); } catch (Throwable ignored) {}
        if (active.display().isValid()) active.display().remove();

        Player player = Bukkit.getPlayer(playerId);
        if (returnBow && player != null && player.isOnline()) {
            player.playSound(player.getLocation(), YONDU_SOUND_KEY, 1.1f, 1.25f);
            ItemStack cur = player.getInventory().getItem(active.slot());
            if (cur == null || cur.getType().isAir()) {
                if (active.bow().getType() != Material.SPECTRAL_ARROW || !isConsumableEmpowered(active.bow())) {
                    player.getInventory().setItem(active.slot(), active.bow());
                }
            }
            player.updateInventory();
            player.sendMessage(ChatColor.AQUA + "[유도 화살] 회수되었습니다!");
        }
    }

    private void refreshLore(ItemStack item) {
        setStarsAndStats(item, getStars(item));
    }

    private void registerCommand(String name) {
        PluginCommand cmd = getCommand(name);
        if (cmd != null) {
            cmd.setExecutor(this);
        }
    }

    private void removeOurModifier(ItemMeta meta, Attribute attribute, NamespacedKey key) {
        if (attribute == null) return;
        Collection<AttributeModifier> existing = meta.getAttributeModifiers(attribute);
        if (existing == null || existing.isEmpty()) return;
        for (AttributeModifier modifier : new ArrayList<>(existing)) {
            if (modifier.getKey().equals(key)) {
                meta.removeAttributeModifier(attribute, modifier);
            }
        }
    }

    private int removeStarforceTraders(Player player, double radius, boolean allWorlds) {
        int count = 0;
        double radiusSq = radius * radius;
        List<World> worlds = allWorlds ? Bukkit.getWorlds() : List.of(player.getWorld());
        for (World world : worlds) {
            for (Villager villager : world.getEntitiesByClass(Villager.class)) {
                Byte tag = villager.getPersistentDataContainer().get(traderNpcKey, PersistentDataType.BYTE);
                if (tag == null || tag != (byte) 1) continue;
                if (!allWorlds && villager.getLocation().distanceSquared(player.getLocation()) > radiusSq) continue;
                villager.remove();
                count++;
            }
        }
        return count;
    }

    private int repairAllInventoryItems(Player player) {
        int repairedCount = 0;
        PlayerInventory inv = player.getInventory();

        ItemStack[] storage = inv.getContents();
        for (int i = 0; i < storage.length; i++) {
            ItemStack item = storage[i];
            if (item == null || item.getType().isAir()) continue;
            ItemMeta meta = item.getItemMeta();
            if (meta instanceof Damageable dmg && dmg.getDamage() > 0) {
                dmg.setDamage(0);
                item.setItemMeta(dmg);
                repairedCount++;
            }
        }

        ItemStack[] armor = inv.getArmorContents();
        boolean armorChanged = false;
        for (int i = 0; i < armor.length; i++) {
            ItemStack item = armor[i];
            if (item == null || item.getType().isAir()) continue;
            ItemMeta meta = item.getItemMeta();
            if (meta instanceof Damageable dmg && dmg.getDamage() > 0) {
                dmg.setDamage(0);
                item.setItemMeta(dmg);
                armorChanged = true;
                repairedCount++;
            }
        }
        if (armorChanged) {
            inv.setArmorContents(armor);
        }

        ItemStack off = inv.getItemInOffHand();
        if (!off.getType().isAir() && off.getItemMeta() instanceof Damageable dmg && dmg.getDamage() > 0) {
            dmg.setDamage(0);
            off.setItemMeta(dmg);
            repairedCount++;
        }

        player.updateInventory();
        return repairedCount;
    }

    private Rarity rollRarity(Random rand) {
        double roll = rand.nextDouble() * 100.0;
        double acc = 0.0;
        for (Rarity r : Rarity.values()) {
            acc += r.weight;
            if (roll < acc) return r;
        }
        return Rarity.RARE;
    }

    private void sendHelp(Player p) {
        p.sendMessage(ChatColor.GOLD + "=== StarforcePlugin 전체 명령어 ===");
        p.sendMessage(ChatColor.YELLOW + "/sf shop " + ChatColor.WHITE + "- 상점 주민 + 옆에 뽑기 주민 소환");
        p.sendMessage(ChatColor.YELLOW + "/sf temple " + ChatColor.WHITE + "- 고대 신전 및 제단 생성");
        p.sendMessage(ChatColor.YELLOW + "/sf wave start [1~10] " + ChatColor.WHITE + "- 웨이브 시작 (stop/status)");
        p.sendMessage(ChatColor.YELLOW + "/sf gacha [1~10] " + ChatColor.WHITE + "- 등급별 토템·장비 뽑기 (레어60%/에픽27%/신화10%/레전더리3%)");
        p.sendMessage(ChatColor.YELLOW + "/sf totem <이름|list> " + ChatColor.WHITE + "- 22티어 토템 지급 및 목록 확인");
        p.sendMessage(ChatColor.YELLOW + "/sf stardust [수량] " + ChatColor.WHITE + "- 스타더스트 지급");
    }

    private void sendTotemList(Player p) {
        p.sendMessage(ChatColor.GOLD + "=== 22종 토템 등급별 목록 ===");
        for (Rarity r : Rarity.values()) {
            StringBuilder sb = new StringBuilder();
            for (TotemType t : TotemType.values()) {
                if (t.rarity == r) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(t.name());
                }
            }
            p.sendMessage(r.color + "[" + r.label + " " + (int) r.weight + "%] " + ChatColor.WHITE + sb);
        }
    }

    private void setConsumableEmpowered(ItemStack item, boolean enabled) {
        if (item == null) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        if (enabled) {
            meta.getPersistentDataContainer().set(consumableEmpoweredKey, PersistentDataType.BYTE, (byte) 1);
            List<String> lore = meta.hasLore() ? new ArrayList<>(Objects.requireNonNull(meta.getLore())) : new ArrayList<>();
            String tagLine = ChatColor.LIGHT_PURPLE + "[마법서 각성] 강화/소모 능력 부여됨";
            if (!lore.contains(tagLine)) {
                lore.add(tagLine);
            }
            meta.setLore(lore);
        } else {
            meta.getPersistentDataContainer().remove(consumableEmpoweredKey);
        }
        if (item.getType() == Material.NETHER_STAR) {
            meta.setMaxStackSize(64);
        }
        item.setItemMeta(meta);
    }

    private void setStarsAndStats(ItemStack item, int stars) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        meta.getPersistentDataContainer().set(starKey, PersistentDataType.INTEGER, stars);
        boolean transcended = isTranscended(item);

        List<String> lore = meta.hasLore() ? new ArrayList<>(Objects.requireNonNull(meta.getLore())) : new ArrayList<>();
        lore.removeIf(line -> line.startsWith(ChatColor.GOLD + "스타포스:")
                || line.startsWith(ChatColor.AQUA + "특수 효과:")
                || line.startsWith(ChatColor.AQUA + "10강 효과:")
                || line.startsWith(ChatColor.AQUA + "분광화살")
                || line.startsWith(ChatColor.LIGHT_PURPLE + "초월:")
                || line.startsWith(ChatColor.LIGHT_PURPLE + "초월 효과:")
                || line.contains("호밍")
                || line.contains("광기")
                || line.contains("24°"));

        lore.add(0, ChatColor.GOLD + "스타포스: " + "★".repeat(stars) + "☆".repeat(MAX_STARSSS - stars));

        Material type = item.getType();
        String name = type.name();

        List<String> tenStarLines = new ArrayList<>();
        List<String> transcendLines = new ArrayList<>();

        if (type == Material.COBWEB) {
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 스윙 사거리·당김·새총 강화");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: 근접/충격파 밸런스");
        } else if (isFurnaceType(type)) {
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 상시 무한 화염저항 · 성급속도");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: " + getTranscendDescription(type));
        } else if (name.endsWith("_SWORD")) {
            addBonus(meta, "attack_speed", stars * 0.24, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            addBonus(meta, "attack_damage", stars * 2.2 + (transcended ? 10.0 : 0.0), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 흡혈");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: 초승달 검기");
        } else if (name.endsWith("_AXE")) {
            addBonus(meta, "attack_damage", stars * 2.2 + (transcended ? 10.0 : 0.0), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            addBonus(meta, "mining_efficiency", stars * 1.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            addBonus(meta, "entity_interaction_range", stars * 0.65 + (transcended ? 4.5 : 0.0), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 작열 투척 · 궤적 돌진 · 메가 점프 · 업화 강타");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: 투척 시 번개 낙뢰 추가 · 폭발 범위/피해 강화");
        } else if (name.equals("MACE")) {
            addBonus(meta, "attack_damage", stars * 2.2 + (transcended ? 10.0 : 0.0), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            addBonus(meta, "attack_speed", stars * 0.12, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 철퇴 스타포스 강화 보너스 극대화");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: " + getTranscendDescription(type));
        } else if (isSpear(type)) {
            addBonus(meta, "attack_damage", stars * 2.2 + (transcended ? 10.0 : 0.0), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            addBonus(meta, "attack_speed", stars * 0.20, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            if (type == Material.TRIDENT && stars > 0) {
                meta.removeEnchant(Enchantment.RIPTIDE);
                meta.addEnchant(Enchantment.LOYALTY, Math.min(3, Math.max(1, (stars + 2) / 3)), true);
            }
            if (type == Material.TRIDENT && stars >= MAX_STARSSS) {
                tenStarLines.add(ChatColor.AQUA + "10강 효과: 번개 · 감전 · 급류 대시 (자동 충성)");
            } else if (stars >= MAX_STARSSS) {
                tenStarLines.add(ChatColor.AQUA + "10강 효과: 초음파");
            }
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: " + getTranscendDescription(type));
        } else if (type == Material.BOW) {
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 상시 무한 신속·저속낙하 · 5x5 격자 폭발 화살");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 활강 · 광역 격자 폭발 화살 (발광 화살 차단)");
        } else if (type == Material.SPECTRAL_ARROW) {
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: 유도 화살 (활 발사 차단)");
        } else if (type == Material.SHIELD) {
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 쿨타임 제거 · 80% 반사 · 수리");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: " + getTranscendDescription(type));
        } else if (type == Material.TOTEM_OF_UNDYING) {
            if (stars >= MAX_STARSSS) {
                int charges = meta.getPersistentDataContainer().getOrDefault(totemChargesKey, PersistentDataType.INTEGER, 0);
                tenStarLines.add(ChatColor.AQUA + "10강 효과: 사망 시 채팅 [수락(-10LV)/거절] 추가 부활 (스택 " + charges + ")");
            }
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: " + getTranscendDescription(type));
        } else if (type == Material.ENDER_PEARL) {
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 방어막(음파 무효화·이동 시 튕김/감속, 좌클릭 해제)");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: " + getTranscendDescription(type));
        } else if (type == Material.NETHER_STAR) {
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 우클릭 시 지정 위치 메테오 낙하 (쿨타임 1분)");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: 메테오 낙하 위력 강화");
        } else if (name.endsWith("_PICKAXE")) {
            addBonus(meta, "mining_efficiency", stars * 2.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            addBonus(meta, "attack_damage", stars * 2.2 + (transcended ? 10.0 : 0.0), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 3x3 범위 채굴 (웅크리면 1칸)");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: " + getTranscendDescription(type));
        } else if (name.endsWith("_HELMET")) {
            addBonus(meta, "armor", stars * 2.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.HEAD, stars);
            addBonus(meta, "armor_toughness", stars * 1.2, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.HEAD, stars);
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 항시 각성 시야 · 심해 호흡 · 만복 · 정화");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: " + getTranscendDescription(type));
        } else if (name.endsWith("_CHESTPLATE")) {
            addBonus(meta, "armor", stars * 2.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.CHEST, stars);
            addBonus(meta, "max_health", stars * 4.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.CHEST, stars);
            addBonus(meta, "armor_toughness", stars * 1.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.CHEST, stars);
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 체력 자동 회복 강화");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: 최대 체력 100 (하트 50개)");
        } else if (name.endsWith("_LEGGINGS")) {
            addBonus(meta, "armor", stars * 2.2 + (transcended ? 6.0 : 0.0), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.LEGS, stars);
            addBonus(meta, "knockback_resistance", Math.min(0.9, stars * 0.12 + (transcended ? 0.35 : 0.0)), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.LEGS, stars);
            addBonus(meta, "jump_strength", stars * 0.05, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.LEGS, stars);
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 공중 도약");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: 공중 도약 강화 · 방어/넉백 추가 상승");
        } else if (name.endsWith("_BOOTS")) {
            addBonus(meta, "armor", stars * 1.8, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.FEET, stars);
            addBonus(meta, "movement_speed", stars * 0.07 + (transcended ? 0.18 : 0.0), AttributeModifier.Operation.ADD_SCALAR, EquipmentSlotGroup.FEET, stars);
            addBonus(meta, "safe_fall_distance", stars * 1.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.FEET, stars);
            if (stars >= MAX_STARSSS) tenStarLines.add(ChatColor.AQUA + "10강 효과: 낙하 면역 · Shift 내리찍기 · 5칸 번개 충격파");
            if (transcended) transcendLines.add(ChatColor.LIGHT_PURPLE + "초월 효과: 초월 질주 · 광역 번개 충격파 강화");
        }

        int insertIdx = 1;
        for (String line : tenStarLines) lore.add(insertIdx++, line);
        if (transcended) {
            if (!transcendLines.isEmpty()) {
                lore.add(insertIdx++, transcendLines.get(0));
            } else {
                lore.add(insertIdx++, ChatColor.LIGHT_PURPLE + "초월 효과: 각성");
            }
        }

        if (type == Material.NETHER_STAR) {
            meta.setMaxStackSize(64);
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
    }

    private void setTotemCharges(ItemStack item, int charges) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(totemChargesKey, PersistentDataType.INTEGER, Math.max(0, charges));
        item.setItemMeta(meta);
    }

    private void setTranscendSignature(ItemStack item, String signature) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(transcendSigKey, PersistentDataType.STRING, signature);
        item.setItemMeta(meta);
    }

    private void setTranscended(ItemStack item, boolean value) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(transcendKey, PersistentDataType.BYTE, (byte) (value ? 1 : 0));
        item.setItemMeta(meta);
    }

    private void spawnBowPattern(Player player, ItemStack bow, Arrow originalArrow, Vector baseDir, double speed, double totalArrowDamage) {
        int stars = getStars(bow);
        boolean transcendedBow = isTranscended(bow);
        originalArrow.setDamage(totalArrowDamage);
        originalArrow.setVelocity(baseDir.clone().multiply(speed));

        if (stars >= MAX_STARSSS || transcendedBow) {
            originalArrow.getPersistentDataContainer().set(explosiveArrowKey, PersistentDataType.BYTE, (byte) 1);
            originalArrow.setFireTicks(Math.max(originalArrow.getFireTicks(), BOW_BURN_TICKS));

            Vector forward = baseDir.clone().normalize();
            Vector worldUp = Math.abs(forward.getY()) > 0.99 ? new Vector(0, 0, 1) : new Vector(0, 1, 0);
            Vector right = forward.clone().crossProduct(worldUp).normalize();
            Vector up = right.clone().crossProduct(forward).normalize();

            int[] rowCounts = {1, 3, 5, 3, 1};
            double stepRad = transcendedBow ? Math.toRadians(5.2) : Math.toRadians(4.2);
            for (int rIdx = 0; rIdx < rowCounts.length; rIdx++) {
                int cols = rowCounts[rIdx];
                double yOffset = (rIdx - 2) * stepRad;
                for (int cIdx = 0; cIdx < cols; cIdx++) {
                    double xOffset = (cIdx - (cols - 1) / 2.0) * stepRad;
                    if (rIdx == 2 && cIdx == 2) continue;

                    Vector dir = forward.clone()
                            .add(right.clone().multiply(Math.tan(xOffset)))
                            .add(up.clone().multiply(Math.tan(yOffset)))
                            .normalize()
                            .multiply(speed);

                    Arrow extra = player.launchProjectile(Arrow.class, dir);
                    extra.setDamage(totalArrowDamage);
                    extra.setCritical(originalArrow.isCritical());
                    extra.setFireTicks(Math.max(originalArrow.getFireTicks(), BOW_BURN_TICKS));
                    extra.setPickupStatus(AbstractArrow.PickupStatus.CREATIVE_ONLY);
                    extra.getPersistentDataContainer().set(explosiveArrowKey, PersistentDataType.BYTE, (byte) 1);
                }
            }
        }
    }

    private void spawnCrescentFan(Player player, double yawOffsetDeg) {
        Location origin = player.getEyeLocation().clone().add(0, -0.25, 0);
        Vector forward = player.getLocation().getDirection().normalize();
        Vector up = new Vector(0, 1, 0);

        for (int i = 0; i < CRESCENT_WAVE_FAN_COUNT; i++) {
            double ratio = ((double) i / (CRESCENT_WAVE_FAN_COUNT - 1)) - 0.5;
            double angleDeg = ratio * CRESCENT_WAVE_SPREAD_DEG + yawOffsetDeg;
            Vector dir = forward.clone().rotateAroundAxis(up, Math.toRadians(angleDeg)).normalize();
            spawnSingleCrescentWave(player, origin.clone(), dir, i);
        }
    }

    private void spawnGachaMerchant(Player player) {
        Villager merchant = (Villager) player.getWorld().spawnEntity(player.getLocation(), EntityType.VILLAGER);
        merchant.setCustomName("§d§l가챠 상인");
        merchant.setCustomNameVisible(true);
        merchant.setAI(false);
        merchant.setInvulnerable(true);
        player.sendMessage(ChatColor.LIGHT_PURPLE + "가챠 상인이 소환되었습니다. (우클릭 시 토템 가챠)");
    }

    private void spawnRoleMob(World w, Location loc, MobRole role, int stage) {
        EntityType type = pickWaveType(role, stage);
        LivingEntity mob = (LivingEntity) w.spawnEntity(loc, type);

        // 크기를 제각각으로
        Attribute scaleAttr = attr("scale");
        if (scaleAttr != null && mob.getAttribute(scaleAttr) != null) {
            ThreadLocalRandom rng = ThreadLocalRandom.current();
            double size = role == MobRole.BOSS ? 2.0 : role == MobRole.TANK ? rng.nextDouble(1.2, 1.6) : rng.nextDouble(0.7, 1.35);
            mob.getAttribute(scaleAttr).setBaseValue(size);
        }

        mob.setCustomName(role.color + "[" + role.label + " Lv." + stage + "]");
        mob.setCustomNameVisible(true);
        double hp = (role == MobRole.BOSS ? 300 : (role == MobRole.TANK ? 80 : 40)) + stage * (role == MobRole.BOSS ? 60 : 15);
        hp = Math.min(1000.0, hp * WAVE_DIFFICULTY); // 서버 최대 체력 한도를 넘지 않게
        Attribute maxHpAttr = attr("max_health");
        if (maxHpAttr != null && mob.getAttribute(maxHpAttr) != null) {
            mob.getAttribute(maxHpAttr).setBaseValue(hp);
            mob.setHealth(Math.min(hp, mob.getAttribute(maxHpAttr).getValue()));
        }
        // 힘·저항 효과: 단계가 높을수록 더 아프고 더 단단함
        mob.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, PotionEffect.INFINITE_DURATION, Math.min(4, 1 + stage / 3)));
        mob.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, PotionEffect.INFINITE_DURATION, Math.min(2, stage / 4)));

        switch (type) {
            case ZOMBIE, HUSK, SKELETON, STRAY, BOGGED, WITHER_SKELETON -> equipWaveMob(mob, role, stage);
            default -> { } // 거미·약탈자 등은 기본 무기 사용
        }
        mob.setRemoveWhenFarAway(false);
        Attribute speedAttr = attr("movement_speed");
        if (speedAttr != null && mob.getAttribute(speedAttr) != null && (role == MobRole.RUSHER || role == MobRole.BOSS)) {
            mob.getAttribute(speedAttr).setBaseValue(mob.getAttribute(speedAttr).getBaseValue() * 1.25);
        }

        mob.getPersistentDataContainer().set(KEY_WAVE_MOB, PersistentDataType.BYTE, (byte) 1);
        mob.getPersistentDataContainer().set(KEY_MOB_ROLE, PersistentDataType.STRING, role.name());
        activeWaveMobs.add(mob.getUniqueId());
    }

    // ==================== SHOP & GACHA NPCs ====================
    private void spawnShopNPCs(Location loc) {
        World w = loc.getWorld();
        if (w == null) return;

        // 1) 기존 SF 상점 주민
        Villager shopNpc = (Villager) w.spawnEntity(loc, EntityType.VILLAGER);
        shopNpc.setCustomName(ChatColor.GOLD + "[SF 상점] 스타포스 상인");
        shopNpc.setCustomNameVisible(true);
        shopNpc.setAI(false);
        shopNpc.setInvulnerable(true);
        shopNpc.setProfession(Villager.Profession.WEAPONSMITH);
        shopNpc.getPersistentDataContainer().set(KEY_NPC_TYPE, PersistentDataType.STRING, "SHOP");

        // 2) 옆에 배치되는 뽑기 전용 주민 (오른쪽으로 2블록)
        Location gachaLoc = loc.clone().add(2.0, 0, 0);
        Villager gachaNpc = (Villager) w.spawnEntity(gachaLoc, EntityType.VILLAGER);
        gachaNpc.setCustomName(ChatColor.LIGHT_PURPLE + "[뽑기] 토템·장비 가챠 상인");
        gachaNpc.setCustomNameVisible(true);
        gachaNpc.setAI(false);
        gachaNpc.setInvulnerable(true);
        gachaNpc.setProfession(Villager.Profession.CLERIC);
        gachaNpc.getPersistentDataContainer().set(KEY_NPC_TYPE, PersistentDataType.STRING, "GACHA");

        w.spawnParticle(Particle.HAPPY_VILLAGER, loc.clone().add(1, 1.5, 0), 25, 1.5, 0.5, 0.5);
        w.playSound(loc, Sound.ENTITY_VILLAGER_YES, 1.0f, 1.0f);
    }

    private void spawnSingleCrescentWave(Player player, Location start, Vector dir, int index) {
        final UUID playerId = player.getUniqueId();
        final Set<UUID> hitEntities = new HashSet<>();
        final double arcTilt = (index - (CRESCENT_WAVE_FAN_COUNT - 1) / 2.0) * 0.08;
        final AtomicReference<BukkitTask> taskRef = new AtomicReference<>();

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            int step = 0;
            Location cur = start.clone();

            @Override
            public void run() {
                Player owner = Bukkit.getPlayer(playerId);
                BukkitTask self = taskRef.get();
                if (owner == null || !owner.isOnline() || owner.isDead() || !owner.getWorld().equals(cur.getWorld())) {
                    if (self != null) self.cancel();
                    return;
                }
                step++;
                if (step * 1.85 > 38.0) {
                    if (self != null) self.cancel();
                    return;
                }
                cur.add(dir.clone().multiply(1.85));
                if (cur.getBlock().getType().isOccluding()) {
                    if (self != null) self.cancel();
                    return;
                }

                Vector side = dir.clone().crossProduct(new Vector(0, 1, 0));
                if (side.lengthSquared() < 1e-4) side = new Vector(1, 0, 0);
                side.normalize();

                for (int p = -2; p <= 2; p++) {
                    double norm = p / 2.0;
                    double crescentArch = (1.0 - norm * norm) * 0.35;
                    Location pLoc = cur.clone().add(side.clone().multiply(p * 0.38)).add(0, crescentArch + arcTilt, 0);
                    owner.getWorld().spawnParticle(Particle.SWEEP_ATTACK, pLoc, 1, 0, 0, 0, 0);
                    owner.getWorld().spawnParticle(Particle.END_ROD, pLoc, 1, 0, 0, 0, 0);
                }

                for (Entity e : owner.getWorld().getNearbyEntities(cur, 1.85, 1.65, 1.85)) {
                    if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(playerId)) continue;
                    if (!hitEntities.add(target.getUniqueId())) continue;
                    target.damage(CRESCENT_WAVE_DAMAGE, owner);
                    target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1.0, 0), 10, 0.3, 0.3, 0.3, 0.1);
                    lifestealGuard.add(playerId);
                    try {
                        double nextHp = Math.min(getMaxHealthSafe(owner), owner.getHealth() + CRESCENT_WAVE_DAMAGE * CRESCENT_WAVE_LIFESTEAL_RATIO);
                        owner.setHealth(nextHp);
                    } finally {
                        lifestealGuard.remove(playerId);
                    }
                }
            }
        }, 1L, 1L);

        taskRef.set(task);
    }

    private void spawnStarforceTrader(Location loc) {
        World world = loc.getWorld();
        if (world == null) return;
        Villager villager = (Villager) world.spawnEntity(loc, EntityType.VILLAGER);
        villager.setAI(false);
        villager.setInvulnerable(true);
        villager.setPersistent(true);
        villager.setCustomName(ChatColor.GOLD + "스타포스 대장장이");
        villager.setCustomNameVisible(true);
        villager.getPersistentDataContainer().set(traderNpcKey, PersistentDataType.BYTE, (byte) 1);

        List<MerchantRecipe> recipes = new ArrayList<>();
        recipes.add(createRecipe(createNimbusCloudItem(1), new ItemStack(Material.DIAMOND, 64)));
        recipes.add(createRecipe(createWebShooterItem(1), new ItemStack(Material.DIAMOND, 4)));
        recipes.add(createRecipe(createChorusFruitItem(1), new ItemStack(Material.DIAMOND, 1)));
        recipes.add(createRecipe(createNamedMagicItem(Material.SPECTRAL_ARROW, ChatColor.AQUA + "유도 화살", "전용 유도 화살 (활 발사 불가)", 1, "spectral_arrow"), new ItemStack(Material.DIAMOND, 1)));
        recipes.add(createRecipe(createNamedMagicItem(Material.ENDER_PEARL, ChatColor.DARK_PURPLE + "엔더 진주", "마법서로 각성 가능한 마법 아이템", 1, "ender_pearl"), new ItemStack(Material.DIAMOND, 1)));
        recipes.add(createRecipe(createNamedMagicItem(Material.NETHER_STAR, ChatColor.GOLD + "네더의 별", "마법서로 각성 가능한 마법 아이템", 1, "nether_star"), new ItemStack(Material.DIAMOND, 1)));
        recipes.add(createRecipe(createScroll("enchant", ChatColor.LIGHT_PURPLE + "마법부여 주문서", "마법부여대를 우클릭해 옵션 재설정", 1), new ItemStack(Material.DIAMOND, 1)));
        recipes.add(createRecipe(createScroll("enchant", ChatColor.LIGHT_PURPLE + "마법부여 주문서", "마법부여대를 우클릭해 옵션 재설정", 1), new ItemStack(Material.IRON_INGOT, 16)));
        recipes.add(createRecipe(createScroll("enhance", ChatColor.GOLD + "강화 주문서", "인챈트된 장비로 모루를 우클릭해 스타포스 강화", 1), new ItemStack(Material.DIAMOND, 5)));
        recipes.add(createRecipe(createScroll("enhance", ChatColor.GOLD + "강화 주문서", "인챈트된 장비로 모루를 우클릭해 스타포스 강화", 1), new ItemStack(Material.EMERALD, 16)));
        recipes.add(createRecipe(createTimeStopItem(1), new ItemStack(Material.DIAMOND, 32)));
        recipes.add(createRecipe(createThrowableItem("smoke", ChatColor.GRAY + "연막탄", "투척 시 주변에 짙은 연막과 실명 효과를 부여합니다.", 1), new ItemStack(Material.DIAMOND, 2)));
        recipes.add(createRecipe(createThrowableItem("grenade", ChatColor.RED + "수류탄", "투척 시 강한 폭발과 범위 피해를 입힙니다.", 1), new ItemStack(Material.DIAMOND, 4)));
        recipes.add(createRecipe(createSafeguard(1), new ItemStack(Material.DIAMOND, 10)));
        recipes.add(createRecipe(createStardust(1), new ItemStack(Material.DIAMOND, 2)));
        recipes.add(createRecipe(createEchoShard(1), new ItemStack(Material.DIAMOND, 32)));
        recipes.add(createRecipe(createEchoShard(1), new ItemStack(Material.NETHERITE_INGOT, 8)));
        villager.setRecipes(recipes);
    }

    private void spawnWaveMobs(Location center, int stage) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        int totalCount = 10 + stage * 6;
        List<MobRole> queue = new ArrayList<>();
        for (int i = 0; i < totalCount; i++) {
            if (i % 10 == 0 && stage >= 3) queue.add(MobRole.MEDIC);
            else if (i % 5 == 0) queue.add(MobRole.TANK);
            else if (i % 4 == 0) queue.add(MobRole.RANGER);
            else queue.add(MobRole.RUSHER);
        }
        Collections.shuffle(queue);
        int bosses = stage >= 3 ? 1 + stage / 5 : 0;
        for (int i = 0; i < bosses; i++) queue.add(MobRole.BOSS); // 보스는 마지막에 등장

        waveSpawnsLeft = queue.size();
        int serial = ++waveSerial;
        new BukkitRunnable() {
            int index = 0;
            int delay = 20;

            @Override
            public void run() {
                if (!waveActive || serial != waveSerial) {
                    cancel();
                    return;
                }
                if (--delay > 0) return;
                int batch = 1 + rng.nextInt(3); // 한 번에 1~3마리
                for (int i = 0; i < batch && index < queue.size(); i++) {
                    spawnRoleMob(center.getWorld(), randomWaveSpawn(center), queue.get(index++), stage);
                    waveSpawnsLeft--;
                }
                delay = rng.nextInt(5, 31); // 0.25~1.5초 간격
                if (index >= queue.size()) cancel();
            }
        }.runTaskTimer(this, 1L, 1L);
    }

    private Location randomWaveSpawn(Location center) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = rng.nextDouble(Math.PI * 2);
            double radius = rng.nextDouble(5.0, WAVE_BARRIER_RADIUS - 2.0);
            Location loc = center.clone().add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
            for (int dy = 0; dy <= 5; dy++) {
                Block feet = loc.clone().add(0, dy, 0).getBlock();
                if (feet.isPassable() && feet.getRelative(BlockFace.UP).isPassable()
                        && !feet.getRelative(BlockFace.DOWN).isPassable()) {
                    return feet.getLocation().add(0.5, 0, 0.5);
                }
            }
        }
        return center.clone().add(0, 1, 0);
    }

    private void tickWaveBarrier(Player owner, Location center) {
        World world = center.getWorld();
        for (int i = 0; i < 72; i++) {
            double angle = Math.PI * 2 * i / 72;
            Location point = center.clone().add(Math.cos(angle) * WAVE_BARRIER_RADIUS, 0, Math.sin(angle) * WAVE_BARRIER_RADIUS);
            for (int y = 0; y <= 4; y += 2) {
                world.spawnParticle(Particle.SOUL_FIRE_FLAME, point.clone().add(0, y + 0.5, 0), 1, 0, 0, 0, 0);
            }
        }
        keepInside(owner, center);
        for (UUID id : activeWaveMobs) {
            if (Bukkit.getEntity(id) instanceof LivingEntity mob) {
                keepInside(mob, center);
                if (mob instanceof Mob m && m.getTarget() != owner) m.setTarget(owner);
            }
        }
    }

    private void keepInside(Entity entity, Location center) {
        if (!entity.getWorld().equals(center.getWorld())) return;
        Location at = entity.getLocation();
        double dx = at.getX() - center.getX();
        double dz = at.getZ() - center.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist <= WAVE_BARRIER_RADIUS) return;
        double scale = (WAVE_BARRIER_RADIUS - 1.5) / dist;
        at.setX(center.getX() + dx * scale);
        at.setZ(center.getZ() + dz * scale);
        // 벽 속에 끼지 않게, 막혀 있으면 중심으로
        entity.teleport(at.getBlock().isPassable() ? at : center.clone().add(0, 1, 0));
    }

    private EntityType pickWaveType(MobRole role, int stage) {
        List<EntityType> pool = new ArrayList<>();
        switch (role) {
            case RUSHER -> {
                pool.addAll(List.of(EntityType.ZOMBIE, EntityType.HUSK, EntityType.SPIDER));
                if (stage >= 3) pool.addAll(List.of(EntityType.CAVE_SPIDER, EntityType.VINDICATOR));
            }
            case TANK -> {
                pool.addAll(List.of(EntityType.ZOMBIE, EntityType.HUSK));
                if (stage >= 3) pool.add(EntityType.VINDICATOR);
                if (stage >= 6) pool.add(EntityType.RAVAGER);
            }
            case RANGER -> {
                pool.addAll(List.of(EntityType.SKELETON, EntityType.STRAY, EntityType.PILLAGER));
                if (stage >= 3) pool.add(EntityType.BOGGED);
                if (stage >= 5) pool.add(EntityType.BLAZE);
            }
            case MEDIC -> pool.add(EntityType.WITCH);
            case BOSS -> {
                pool.add(EntityType.WITHER_SKELETON);
                if (stage >= 5) pool.add(EntityType.RAVAGER);
            }
        }
        return pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
    }

    private void equipWaveMob(LivingEntity mob, MobRole role, int stage) {
        EntityEquipment eq = mob.getEquipment();
        if (eq == null) return;
        String tier = stage <= 2 ? "IRON" : stage <= 6 ? "DIAMOND" : "NETHERITE";

        // 투구가 있어야 낮에 햇빛에 타지 않음
        eq.setHelmet(new ItemStack(Material.valueOf(tier + "_HELMET")));
        if (stage >= 3 || role == MobRole.TANK || role == MobRole.BOSS) {
            eq.setChestplate(new ItemStack(Material.valueOf(tier + "_CHESTPLATE")));
        }
        if (stage >= 5) {
            eq.setLeggings(new ItemStack(Material.valueOf(tier + "_LEGGINGS")));
            eq.setBoots(new ItemStack(Material.valueOf(tier + "_BOOTS")));
        }

        ItemStack weapon = null;
        if (role == MobRole.RUSHER) weapon = new ItemStack(Material.valueOf(tier + "_SWORD"));
        else if (role == MobRole.TANK || role == MobRole.BOSS) weapon = new ItemStack(Material.valueOf(tier + "_AXE"));
        else if (role == MobRole.RANGER) weapon = new ItemStack(Material.BOW);

        if (weapon != null) {
            ItemMeta meta = weapon.getItemMeta();
            if (meta != null) {
                Enchantment ench = Registry.ENCHANTMENT.get(NamespacedKey.minecraft(role == MobRole.RANGER ? "power" : "sharpness"));
                if (ench != null) meta.addEnchant(ench, Math.max(1, stage / 2), true);
                weapon.setItemMeta(meta);
            }
            eq.setItemInMainHand(weapon);
        }

        // 몹 장비는 드롭되지 않게
        eq.setHelmetDropChance(0f);
        eq.setChestplateDropChance(0f);
        eq.setLeggingsDropChance(0f);
        eq.setBootsDropChance(0f);
        eq.setItemInMainHandDropChance(0f);
    }

    private LivingEntity spawnWaveRoleMob(World world, Location loc, String role, double hpScale, double dmgScale) {
        LivingEntity mob = switch (role) {
            case "BOSS" -> world.spawn(loc, WitherSkeleton.class, b -> b.setCustomName(ChatColor.DARK_RED + "[보스] 파멸의 집행자"));
            case "TANK" -> world.spawn(loc, Zombie.class, z -> z.setCustomName(ChatColor.DARK_GRAY + "[웨이브 탱커]"));
            case "RANGER" -> world.spawn(loc, Skeleton.class, s -> s.setCustomName(ChatColor.YELLOW + "[웨이브 저격수]"));
            case "MEDIC" -> world.spawn(loc, Witch.class, w -> w.setCustomName(ChatColor.LIGHT_PURPLE + "[웨이브 사제]"));
            default -> world.spawn(loc, Husk.class, h -> {
                h.setBaby();
                h.setCustomName(ChatColor.RED + "[웨이브 돌격병]");
            });
        };
        mob.setCustomNameVisible(true);
        mob.setRemoveWhenFarAway(false);
        mob.getPersistentDataContainer().set(waveMobKey, PersistentDataType.BYTE, (byte) 1);
        mob.getPersistentDataContainer().set(waveRoleKey, PersistentDataType.STRING, role);

        Attribute hpAttr = attr("max_health");
        if (hpAttr != null && mob.getAttribute(hpAttr) != null) {
            double maxHp = ("BOSS".equals(role) ? 180.0 : 42.0) * hpScale;
            Objects.requireNonNull(mob.getAttribute(hpAttr)).setBaseValue(maxHp);
            mob.setHealth(maxHp);
        }
        Attribute dmgAttr = attr("attack_damage");
        if (dmgAttr != null && mob.getAttribute(dmgAttr) != null) {
            Objects.requireNonNull(mob.getAttribute(dmgAttr)).setBaseValue(("BOSS".equals(role) ? 16.0 : 8.0) * dmgScale);
        }
        EntityEquipment eq = mob.getEquipment();
        if (eq != null && ("TANK".equals(role) || "BOSS".equals(role))) {
            eq.setHelmet(new ItemStack(waveNumber >= 4 ? Material.NETHERITE_HELMET : Material.DIAMOND_HELMET));
            eq.setChestplate(new ItemStack(waveNumber >= 5 ? Material.NETHERITE_CHESTPLATE : Material.DIAMOND_CHESTPLATE));
        }
        return mob;
    }

    private void startPassiveTotemTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    Set<String> active = collectTotems(p);
                    if (active.contains("VITALITY")) p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 0, true, false));
                    if (active.contains("SWIFTNESS")) p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 1, true, false));
                    if (active.contains("IRONCLAD")) p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 0, true, false));
                    if (active.contains("PYRO")) p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 60, 0, true, false));
                    if (active.contains("SOLAR")) p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 60, 0, true, false));
                    if (active.contains("LUNAR")) p.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 240, 0, true, false));
                    if (active.contains("ASCENDANT")) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 60, 1, true, false));
                        p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 1, true, false));
                    }
                }
            }
        }.runTaskTimer(this, 20L, 40L);
    }

    // ==================== RAID (ALTAR & WAVES) ====================

    private void startRaid(Player player, Location center) {
        RaidSession existing = activeRaids.remove(player.getUniqueId());
        if (existing != null) existing.cleanup();

        Block altar = center.getBlock();
        altar.setType(Material.LODESTONE);

        RaidSession session = new RaidSession(player.getUniqueId(), center);
        activeRaids.put(player.getUniqueId(), session);

        player.sendMessage(ChatColor.GOLD + "고대 신전 제단이 활성화되었습니다! 3웨이브 레이드가 시작됩니다.");
        session.runWave(1);
    }

    private void startTimeStopTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                long now = System.currentTimeMillis();
                timeStopUntil.entrySet().removeIf(e -> e.getValue() < now);
                for (Map.Entry<UUID, Long> entry : timeStopUntil.entrySet()) {
                    Player caster = Bukkit.getPlayer(entry.getKey());
                    if (caster == null || !caster.isOnline()) continue;
                    for (Entity e : caster.getNearbyEntities(12, 12, 12)) {
                        if (e instanceof LivingEntity le && !e.getUniqueId().equals(caster.getUniqueId())) {
                            le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 25, 255, true, false));
                            le.setVelocity(new Vector(0, 0, 0));
                        }
                    }
                }
            }
        }.runTaskTimer(this, 10L, 10L);
    }

    private void startTotemPassiveLoop() {
        totemPassiveTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            long now = System.currentTimeMillis();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.isDead() || isNullTotemActive(p.getLocation(), WAVE_NULL_RADIUS)) continue;

                Set<String> totems = getHeldTotems(p);
                if (totems.contains("wind")) p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 0, true, false, false));
                if (totems.contains("leap")) p.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 40, 0, true, false, false));
                if (totems.contains("haste")) p.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 40, 0, true, false, false));
                if (totems.contains("aqua")) p.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, 40, 0, true, false, false));
                if (totems.contains("lantern")) p.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 260, 0, true, false, false));
                if (totems.contains("abundance")) p.setFoodLevel(Math.min(20, p.getFoodLevel() + 1));
                if (totems.contains("ward")) p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 40, 0, true, false, false));
                if (totems.contains("recovery")) p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 40, 0, true, false, false));

                if (totems.contains("purification")) {
                    for (PotionEffectType bad : HELMET_BAD_EFFECTS) {
                        if (bad != null) p.removePotionEffect(bad);
                    }
                }
                if (totems.contains("absorption") && p.getAbsorptionAmount() < 6.0) {
                    p.setAbsorptionAmount(Math.min(6.0, p.getAbsorptionAmount() + 1.0));
                }
                if (totems.contains("attraction")) {
                    for (Entity e : p.getWorld().getNearbyEntities(p.getLocation(), 8.0, 4.0, 8.0)) {
                        if (e instanceof LivingEntity le && !le.getUniqueId().equals(p.getUniqueId())) {
                            Vector pull = p.getLocation().toVector().subtract(le.getLocation().toVector()).setY(0.1);
                            if (pull.lengthSquared() > 1e-4) le.setVelocity(le.getVelocity().add(pull.normalize().multiply(0.22)));
                        }
                    }
                }
                if (totems.contains("blindness")) {
                    for (Entity e : p.getWorld().getNearbyEntities(p.getLocation(), 10.0, 6.0, 10.0)) {
                        if (e instanceof LivingEntity le && !le.getUniqueId().equals(p.getUniqueId())) {
                            le.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 200, 0, false, false, false));
                        }
                    }
                }
                if (totems.contains("bankruptcy") && now % 10_000L < 1100L && p.getLevel() > 0) {
                    p.setLevel(p.getLevel() - 1);
                    p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, 1, false, false, false));
                }
            }
        }, 20L, 20L);
    }

    // ==================== WAVE SYSTEM (1~10+) ====================
    public void startWave(Player owner, Location center, int stage) {
        if (waveActive) {
            owner.sendMessage(ChatColor.RED + "이미 웨이브가 진행 중입니다.");
            return;
        }
        if (shopSafeZoneListener.isInShopSafeZone(center)) {
            owner.sendMessage(ChatColor.RED + "상점 안전구역에서는 웨이브를 시작할 수 없습니다.");
            return;
        }
        waveActive = true;
        currentWaveStage = stage;
        waveOwnerId = owner.getUniqueId();
        activeWaveMobs.clear();

        Bukkit.broadcastMessage(ChatColor.DARK_RED + "⚔ [고대 웨이브] 제 " + stage + " 단계 시작! (" + owner.getName() + ")");
        spawnWaveMobs(center, stage);

        waveTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!waveActive) {
                    cancel();
                    return;
                }
                if (!owner.isOnline() || owner.isDead() || !owner.getWorld().equals(center.getWorld())
                        || owner.getLocation().distanceSquared(center) > 64 * 64) {
                    stopWave(true);
                    Bukkit.broadcastMessage(ChatColor.RED + "[웨이브 실패] " + owner.getName() + "님이 쓰러지거나 전장을 벗어났습니다.");
                    cancel();
                    return;
                }
                tickWaveBarrier(owner, center);
                for (UUID id : new HashSet<>(activeWaveMobs)) {
                    Entity ent = Bukkit.getEntity(id);
                    if (!(ent instanceof LivingEntity) || ent.isDead()) {
                        activeWaveMobs.remove(id);
                        continue;
                    }
                    LivingEntity mob = (LivingEntity) ent;
                    String role = mob.getPersistentDataContainer().getOrDefault(KEY_MOB_ROLE, PersistentDataType.STRING, "");
                    if (role.equals(MobRole.MEDIC.name()) && Math.random() < 0.06) {
                        for (Entity near : mob.getNearbyEntities(6, 4, 6)) {
                            if (near instanceof LivingEntity && near.getPersistentDataContainer().has(KEY_WAVE_MOB, PersistentDataType.BYTE)) {
                                LivingEntity ally = (LivingEntity) near;
                                Attribute maxHpAttr5956 = attr("max_health");
                double max = (maxHpAttr5956 != null && ally.getAttribute(maxHpAttr5956) != null)
                        ? ally.getAttribute(maxHpAttr5956).getValue()
                        : 20.0;
                                ally.setHealth(Math.min(max, ally.getHealth() + 4.0));
                                ally.getWorld().spawnParticle(Particle.HEART, ally.getLocation().add(0, 1.5, 0), 3);
                            }
                        }
                    }
                }
                if (waveSpawnsLeft <= 0 && activeWaveMobs.isEmpty()) {
                    onWaveClear(owner, stage);
                    cancel();
                }
            }
        };
        waveTask.runTaskTimer(this, 10L, 10L);
    }

    private void startWaveRaid(Location origin, int wave) {
        stopWaveRaid(true);
        waveRunning = true;
        waveNumber = Math.max(1, wave);
        waveCenter = origin.clone();

        World world = waveCenter.getWorld();
        if (world == null) return;

        int count = Math.min(48, 12 + waveNumber * 4);
        double hpScale = 1.0 + (waveNumber - 1) * 0.7;
        double dmgScale = 1.0 + (waveNumber - 1) * 0.4;
        Random rng = ThreadLocalRandom.current();

        for (int i = 0; i < count; i++) {
            double ang = rng.nextDouble() * Math.PI * 2;
            double dist = 9 + rng.nextDouble() * 11;
            Location loc = waveCenter.clone().add(Math.cos(ang) * dist, 0, Math.sin(ang) * dist);
            loc.setY(world.getHighestBlockYAt(loc) + 1.0);
            if (shopSafeZoneListener != null && shopSafeZoneListener.isInShopSafeZone(loc)) continue;

            String role = (i % 7 == 0 && waveNumber >= 2) ? "MEDIC" : (i % 5 == 0 ? "TANK" : (i % 3 == 0 ? "RANGER" : "RUSHER"));
            LivingEntity mob = spawnWaveRoleMob(world, loc, role, hpScale, dmgScale);
            if (mob != null) waveMobs.add(mob.getUniqueId());
        }

        if (waveNumber % 3 == 0 && (shopSafeZoneListener == null || !shopSafeZoneListener.isInShopSafeZone(waveCenter))) {
            LivingEntity boss = spawnWaveRoleMob(world, waveCenter.clone().add(0, 1, 0), "BOSS", hpScale * 3.2, dmgScale * 1.9);
            if (boss != null) waveMobs.add(boss.getUniqueId());
        }

        Bukkit.broadcastMessage(ChatColor.DARK_RED + "[WAVE " + waveNumber + "] " + ChatColor.RED + "초고난도 레이드 개시 (" + waveMobs.size() + "마리)");

        waveAiTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (!waveRunning) return;
            long now = System.currentTimeMillis();
            for (UUID id : waveMobs) {
                Entity e = Bukkit.getEntity(id);
                if (!(e instanceof LivingEntity mob) || !mob.isValid() || mob.isDead()) continue;
                if (isNullTotemActive(mob.getLocation(), WAVE_NULL_RADIUS)) continue;

                String role = mob.getPersistentDataContainer().get(waveRoleKey, PersistentDataType.STRING);
                if ("RUSHER".equals(role) && now - waveSkillCooldownMs.getOrDefault(id, 0L) > 4500L) {
                    waveSkillCooldownMs.put(id, now);
                    mob.setVelocity(mob.getLocation().getDirection().normalize().multiply(1.3).setY(0.4));
                } else if ("BOSS".equals(role) && now - waveSkillCooldownMs.getOrDefault(id, 0L) > 6000L) {
                    waveSkillCooldownMs.put(id, now);
                    mob.getWorld().spawnParticle(Particle.EXPLOSION, mob.getLocation(), 2);
                    for (Entity near : mob.getWorld().getNearbyEntities(mob.getLocation(), 6.0, 4.0, 6.0)) {
                        if (near instanceof Player p && !isNullTotemActive(p.getLocation(), WAVE_NULL_RADIUS)) {
                            p.damage(7.0 + waveNumber * 1.4, mob);
                        }
                    }
                } else if ("MEDIC".equals(role) && now - waveSkillCooldownMs.getOrDefault(id, 0L) > 5000L) {
                    waveSkillCooldownMs.put(id, now);
                    Attribute hpAttr = attr("max_health");
                    for (UUID allyId : waveMobs) {
                        Entity ae = Bukkit.getEntity(allyId);
                        if (ae instanceof LivingEntity ally && ally.isValid() && !ally.isDead() && ally.getLocation().distanceSquared(mob.getLocation()) <= 100.0) {
                            double maxHp = (hpAttr != null && ally.getAttribute(hpAttr) != null)
                                    ? Objects.requireNonNull(ally.getAttribute(hpAttr)).getValue() : 20.0;
                            ally.setHealth(Math.min(maxHp, ally.getHealth() + 6.0 + waveNumber));
                        }
                    }
                }
            }
        }, 20L, 20L);

        waveWatchTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (!waveRunning) return;
            if (getRemainingWaveMobs() == 0) {
                int next = waveNumber + 1;
                Location nextLoc = waveCenter.clone();
                stopWaveRaid(true);
                Bukkit.broadcastMessage(ChatColor.GREEN + "[WAVE " + (next - 1) + "] 클리어! 5초 뒤 다음 웨이브 시작.");
                Bukkit.getScheduler().runTaskLater(this, () -> startWaveRaid(nextLoc, next), 100L);
            }
        }, 60L, 60L);
    }

    private void stopAxeArriveWatcher(UUID playerId) {
        BukkitTask t = axeArriveWatchTasks.remove(playerId);
        if (t != null) t.cancel();
        axeDashPendingRecall.remove(playerId);
    }

    private void stopAxeMegaJumpStorm(UUID id, boolean slamOnLand) {
        BukkitTask t = axeMegaJumpStormTasks.remove(id);
        if (t != null) t.cancel();
        axeMegaJumpAirborne.remove(id);

        Player p = Bukkit.getPlayer(id);
        if (p != null && p.isOnline() && slamOnLand) {
            Location c = p.getLocation();
            triggerAxeSlam(p, c);
            for (int i = 0; i < 8; i++) {
                double ang = (2.0 * Math.PI * i) / 8.0;
                p.getWorld().strikeLightningEffect(c.clone().add(Math.cos(ang) * 6.0, 0, Math.sin(ang) * 6.0));
            }
        }
    }

    private void stopNimbusCloud(UUID id) {
        nimbusActivePlayers.remove(id);
        BukkitTask task = nimbusTasks.remove(id);
        if (task != null) task.cancel();
        Float prevSpeed = nimbusPreviousFlySpeed.remove(id);
        Player p = Bukkit.getPlayer(id);
        if (p != null && p.isOnline()) {
            p.setFlySpeed(prevSpeed != null ? Math.max(-1.0f, Math.min(1.0f, prevSpeed)) : 0.1f);
            if (p.getGameMode() != GameMode.CREATIVE && p.getGameMode() != GameMode.SPECTATOR) {
                p.setFlying(false);
                syncJumpFlightPermission(p);
            }
        }
    }

    private void stopTimeStop(UUID id) {
        timeStopCenters.remove(id);
        BukkitTask t = activeTimeStopTasks.remove(id);
        if (t != null) t.cancel();
    }

    private void stopTimeStop(UUID casterId, boolean playEndEffect) {
        BukkitTask task = activeTimeStopTasks.remove(casterId);
        if (task != null) task.cancel();
        Set<UUID> frozen = timeStopFrozenMobs.remove(casterId);
        if (frozen != null) {
            for (UUID mobId : frozen) {
                if (Bukkit.getEntity(mobId) instanceof Mob mob) mob.setAI(true);
            }
        }
        Location center = timeStopCenters.remove(casterId);
        Player caster = Bukkit.getPlayer(casterId);
        if (playEndEffect && caster != null && caster.isOnline() && center != null && center.getWorld() != null) {
            center.getWorld().playSound(center, Sound.BLOCK_BEACON_DEACTIVATE, 1.6f, 0.9f);
            center.getWorld().spawnParticle(Particle.PORTAL, center.clone().add(0, 1.0, 0), 50, 2.0, 1.0, 2.0, 0.15);
            caster.sendMessage(ChatColor.GRAY + "[타임스톱] 시간이 다시 흐릅니다.");
        }
    }

    public void stopWave(boolean clearEntities) {
        waveActive = false;
        if (waveTask != null) waveTask.cancel();
        if (clearEntities) {
            for (UUID id : activeWaveMobs) {
                Entity ent = Bukkit.getEntity(id);
                if (ent != null) ent.remove();
            }
        }
        activeWaveMobs.clear();
    }

    private void stopWaveRaid(boolean silent) {
        waveRunning = false;
        if (waveAiTask != null) { waveAiTask.cancel(); waveAiTask = null; }
        if (waveWatchTask != null) { waveWatchTask.cancel(); waveWatchTask = null; }
        for (UUID id : waveMobs) {
            Entity e = Bukkit.getEntity(id);
            if (e != null && e.isValid()) e.remove();
        }
        waveMobs.clear();
        waveSkillCooldownMs.clear();
        if (!silent) Bukkit.broadcastMessage(ChatColor.GRAY + "[WAVE] 레이드가 종료되었습니다.");
    }

    private void syncChestplateMaxHealth(Player player) {
        Attribute maxHpAttr = attr("max_health");
        if (maxHpAttr == null) return;
        AttributeInstance inst = player.getAttribute(maxHpAttr);
        if (inst == null) return;
        ItemStack chest = player.getInventory().getChestplate();
        if (chest != null && chest.getType().name().endsWith("_CHESTPLATE") && isTranscended(chest)) {
            if (inst.getBaseValue() < CHESTPLATE_TRANSCEND_MAX_HP) {
                inst.setBaseValue(CHESTPLATE_TRANSCEND_MAX_HP);
            }
        } else if (inst.getBaseValue() == CHESTPLATE_TRANSCEND_MAX_HP) {
            inst.setBaseValue(20.0);
            if (player.getHealth() > 20.0) player.setHealth(20.0);
        }
    }

    private void syncFurnaceAndBowInfiniteEffects(Player player) {
        UUID id = player.getUniqueId();
        boolean hasFurnace = hasTenStarFurnace(player);
        boolean hasBow = hasTenStarBow(player);

        if (hasFurnace) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, PotionEffect.INFINITE_DURATION, 0, false, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, PotionEffect.INFINITE_DURATION, 1, false, false, false));
        }
        if (hasBow) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, 1, false, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, PotionEffect.INFINITE_DURATION, 0, false, false, false));
        }

        if (hasFurnace || hasBow) {
            furnaceBowEffectsApplied.add(id);
        } else if (furnaceBowEffectsApplied.remove(id)) {
            player.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);
            player.removePotionEffect(PotionEffectType.HASTE);
            player.removePotionEffect(PotionEffectType.SPEED);
            player.removePotionEffect(PotionEffectType.SLOW_FALLING);
        }
    }

    private void syncHelmetNightVision(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        int helmetStars = (helmet != null && helmet.getType().name().endsWith("_HELMET")) ? getStars(helmet) : 0;
        if (helmetStars >= MAX_STARSSS) {
            for (PotionEffectType bad : HELMET_BAD_EFFECTS) {
                if (bad != null && player.hasPotionEffect(bad)) player.removePotionEffect(bad);
            }
            player.setRemainingAir(player.getMaximumAir());
            player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, PotionEffect.INFINITE_DURATION, 0, false, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
            helmetEffectsApplied.add(player.getUniqueId());
        } else if (helmetEffectsApplied.remove(player.getUniqueId())) {
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
            player.removePotionEffect(PotionEffectType.WATER_BREATHING);
            player.removePotionEffect(PotionEffectType.SATURATION);
        }
    }

    private void syncJumpFlightPermission(Player player) {
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }
        boolean hasLegs = hasMaxStarLeggings(player);
        boolean hasNimbus = nimbusActivePlayers.contains(player.getUniqueId());
        boolean allow = hasLegs || hasNimbus;
        if (!hasNimbus && player.isFlying()) {
            player.setFlying(false);
        }
        if (player.getAllowFlight() != allow) {
            player.setAllowFlight(allow);
        }
    }

    private void throwBomb(Player player, ItemStack item, String type) {
        if (!isConsumableEmpowered(item)) {
            player.sendMessage(ChatColor.RED + "[투척] 각성 마법서로 각성된 상태에서만 사용할 수 있습니다.");
            return;
        }
        if (item.getAmount() <= 1) player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        else item.setAmount(item.getAmount() - 1);
        player.updateInventory();

        Snowball proj = player.launchProjectile(Snowball.class, player.getEyeLocation().getDirection().multiply(1.85));
        proj.getPersistentDataContainer().set(throwableTypeKey, PersistentDataType.STRING, type);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_SNOWBALL_THROW, 1.0f, 0.85f);
    }

    private void tickEnderShield() {
        for (UUID ownerId : new ArrayList<>(enderPearlShieldActive)) {
            Player owner = Bukkit.getPlayer(ownerId);
            if (owner == null || !owner.isOnline() || owner.isDead()) continue;
            Location center = owner.getLocation().add(0, 1.0, 0);
            World world = owner.getWorld();
            world.spawnParticle(Particle.PORTAL, center, 8, 1.1, 0.6, 1.1, 0.02);

            for (Entity entity : world.getNearbyEntities(center, ENDER_PEARL_SHIELD_RADIUS, ENDER_PEARL_SHIELD_RADIUS, ENDER_PEARL_SHIELD_RADIUS)) {
                if (entity.getUniqueId().equals(ownerId) || entity instanceof ItemDisplay) continue;
                Vector push = entity.getLocation().toVector().subtract(center.toVector());
                if (push.lengthSquared() < 1e-4) push = owner.getLocation().getDirection().multiply(-1);
                if (entity instanceof Projectile proj) {
                    if (owner.equals(proj.getShooter())) continue;
                    proj.setVelocity(push.normalize().multiply(1.85));
                } else {
                    entity.setVelocity(push.normalize().setY(0.35).multiply(1.5));
                }
            }
        }
    }

    private void tickPlayerEquipmentEffects() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.isDead()) continue;
            syncHelmetNightVision(player);
            syncChestplateMaxHealth(player);
            syncFurnaceAndBowInfiniteEffects(player);
            syncJumpFlightPermission(player);
            clearShieldCooldownIfMax(player);

            ItemStack chest = player.getInventory().getChestplate();
            if (chest != null && chest.getType().name().endsWith("_CHESTPLATE")) {
                int stars = getStars(chest);
                if (stars > 0) {
                    double maxHp = getMaxHealthSafe(player);
                    if (player.getHealth() < maxHp) {
                        player.setHealth(Math.min(maxHp, player.getHealth() + stars * 0.25));
                    }
                }
            }
        }
    }

    // ==================== 주기적 효과 태스크 ====================

    private void tickTridents() {
        for (World world : Bukkit.getWorlds()) {
            for (Trident trident : world.getEntitiesByClass(Trident.class)) {
                if (trident.isDead() || trident.isOnGround() || trident.getVelocity().lengthSquared() < 0.04) continue;
                Location loc = trident.getLocation();
                world.spawnParticle(Particle.ELECTRIC_SPARK, loc, 5, 0.25, 0.25, 0.25, 0.03);
                Player shooter = (trident.getShooter() instanceof Player p) ? p : null;
                Set<UUID> hitSet = tridentFlightHitEntities.computeIfAbsent(trident.getUniqueId(), k -> ConcurrentHashMap.newKeySet());

                for (Entity entity : world.getNearbyEntities(loc, TRIDENT_FLIGHT_RADIUS, TRIDENT_FLIGHT_RADIUS, TRIDENT_FLIGHT_RADIUS)) {
                    if (!(entity instanceof LivingEntity target)) continue;
                    if (shooter != null && target.getUniqueId().equals(shooter.getUniqueId())) continue;
                    if (!hitSet.add(target.getUniqueId())) continue;
                    if (shooter != null) target.damage(TRIDENT_FLIGHT_DAMAGE, shooter);
                    else target.damage(TRIDENT_FLIGHT_DAMAGE);
                    world.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.3f, 1.6f);
                }
            }
        }
        tridentFlightHitEntities.keySet().removeIf(uuid -> Bukkit.getEntity(uuid) == null);
    }

    private void tickWebActionBar(Player player) {
        UUID id = player.getUniqueId();
        ItemStack main = player.getInventory().getItemInMainHand();
        if (!isWebShooterEnhanced(main)) return;

        boolean attached = activeWebSwings.containsKey(id);
        String text = attached ? "줄 걸림" : "줄 안 걸림";
        NamedTextColor color = attached ? NamedTextColor.GREEN : NamedTextColor.GRAY;
        player.sendActionBar(Component.text(text, color));
    }

    private void tickWebSwings() {
        for (Map.Entry<UUID, ActiveWebSwing> entry : new ArrayList<>(activeWebSwings.entrySet())) {
            UUID id = entry.getKey();
            ActiveWebSwing swing = entry.getValue();
            Player player = Bukkit.getPlayer(id);
            if (player == null || !player.isOnline() || player.isDead() || swing.ticksLeft() <= 0) {
                activeWebSwings.remove(id);
                continue;
            }
            if (!player.getWorld().equals(swing.anchor().getWorld())) {
                activeWebSwings.remove(id);
                continue;
            }

            Location playerAnchor = player.getLocation().add(0, 1.1, 0);
            Vector toAnchor = swing.anchor().toVector().subtract(playerAnchor.toVector());
            double dist = toAnchor.length();

            World world = player.getWorld();
            int points = Math.min(8, Math.max(3, (int) (dist * 0.35)));
            for (int i = 0; i <= points; i++) {
                double t = (double) i / points;
                Location pLoc = playerAnchor.clone().add(toAnchor.clone().multiply(t));
                world.spawnParticle(Particle.WHITE_ASH, pLoc, 1, 0.0, 0.0, 0.0, 0.0);
            }

            boolean isTenStar = swing.stars() >= MAX_STARSSS;
            int maxDuration = isTenStar ? 240 : 160;
            int elapsedTicks = maxDuration - swing.ticksLeft();
            boolean dangling = elapsedTicks >= 200;

            Vector vel = player.getVelocity();
            Vector dirToAnchor = dist > 1e-4 ? toAnchor.clone().normalize() : new Vector(0, 1, 0);

            if (dangling) {
                vel.multiply(0.85);
                if (dist > swing.ropeLength()) {
                    vel.add(dirToAnchor.clone().multiply((dist - swing.ropeLength()) * 0.08));
                }
                if (vel.getY() < -0.1) {
                    vel.setY(vel.getY() * 0.5);
                }
            } else if (player.isSneaking()) {
                double pullPower = isTenStar ? 1.55 : 1.15;
                Vector pull = dirToAnchor.clone().multiply(pullPower);
                vel = vel.multiply(0.58).add(pull.multiply(0.30));
                if (dist < 2.8) {
                    activeWebSwings.remove(id);
                    player.setVelocity(vel.multiply(0.8).add(new Vector(0, isTenStar ? 0.45 : 0.30, 0)));
                    if (swing.transcended()) {
                        triggerWebShockwave(player, player.getLocation(), 4.5, 13.0);
                    }
                    continue;
                }
            } else {
                Vector lookFlat = player.getLocation().getDirection().setY(0);
                if (lookFlat.lengthSquared() > 1e-4) {
                    double swingBoost = isTenStar ? 0.115 : 0.072;
                    vel.add(lookFlat.normalize().multiply(swingBoost));
                }
                if (dist > swing.ropeLength()) {
                    double radialVel = vel.dot(dirToAnchor);
                    if (radialVel < 0) {
                        vel.subtract(dirToAnchor.clone().multiply(radialVel * (isTenStar ? 1.08 : 1.02)));
                    }
                    Vector correction = dirToAnchor.clone().multiply((dist - swing.ropeLength()) * (isTenStar ? 0.22 : 0.18));
                    vel.add(correction);
                }
            }

            if (vel.getY() < -0.18) {
                vel.setY(vel.getY() * 0.65);
            }

            player.setVelocity(vel);
            player.setFallDistance(0f);

            double shrink = player.isSneaking() ? (isTenStar ? 0.60 : 0.40) : 0.0;
            activeWebSwings.put(id, new ActiveWebSwing(
                    swing.anchor(),
                    Math.max(2.5, swing.ropeLength() - shrink),
                    swing.ticksLeft() - 1,
                    player.isSneaking(),
                    swing.stars(),
                    swing.transcended()
            ));
        }
    }

    private void toggleNimbus(Player p) {
        UUID id = p.getUniqueId();
        if (nimbusActivePlayers.remove(id)) {
            BukkitTask t = nimbusTasks.remove(id);
            if (t != null) t.cancel();
            Float prev = nimbusPreviousFlySpeed.remove(id);
            if (prev != null) p.setFlySpeed(Math.max(-1.0f, Math.min(1.0f, prev)));
            if (p.getGameMode() != GameMode.CREATIVE && p.getGameMode() != GameMode.SPECTATOR) {
                p.setFlying(false);
                p.setAllowFlight(false);
            }
            p.sendMessage(ChatColor.GRAY + "[근두운] 탑승 해제.");
        } else {
            nimbusActivePlayers.add(id);
            nimbusPreviousFlySpeed.put(id, p.getFlySpeed());
            p.setAllowFlight(true);
            p.setFlying(true);
            p.setFlySpeed(0.18f);
            nimbusFallImmune.add(id);
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, () -> {
                if (!p.isOnline() || !nimbusActivePlayers.contains(id)) return;
                p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation().add(0, -0.2, 0), 8, 0.5, 0.1, 0.5, 0.01);
            }, 2L, 2L);
            nimbusTasks.put(id, task);
            p.sendMessage(ChatColor.WHITE + "[근두운] 탑승 완료!");
        }
    }

    private void toggleNimbusCloud(Player player) {
        UUID id = player.getUniqueId();
        if (nimbusActivePlayers.contains(id)) {
            stopNimbusCloud(id);
            nimbusFallImmune.add(id);
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 0.9f, 0.85f);
            player.sendMessage(ChatColor.GRAY + "[근두운] 구름을 회수했습니다. (착지 낙하 면역)");
            return;
        }

        nimbusPreviousFlySpeed.putIfAbsent(id, player.getFlySpeed());
        ItemStack held = player.getInventory().getItemInMainHand();
        boolean empowered = isNimbusCloudItem(held) && isConsumableEmpowered(held);
        if (empowered) {
            empoweredNimbusPlayers.add(id);
        } else {
            empoweredNimbusPlayers.remove(id);
        }

        float targetSpeed = getNimbusFlySpeed(player, id, empowered);
        nimbusActivePlayers.add(id);
        nimbusFallImmune.add(id);
        player.setAllowFlight(true);
        player.setFlySpeed(targetSpeed);
        player.setFlying(true);
        player.setFallDistance(0f);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1.0f, 1.25f);
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 24, 0.65, 0.25, 0.65, 0.06);
        player.sendMessage(ChatColor.AQUA + (empowered
                ? "[근두운] 각성 구름에 탑승했습니다! (2배 속도)"
                : "[근두운] 구름에 탑승했습니다! (기본 저속 · 마법서로 2배 가속)"));

        BukkitTask old = nimbusTasks.remove(id);
        if (old != null) old.cancel();

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, () -> {
            Player p = Bukkit.getPlayer(id);
            if (p == null || !p.isOnline() || p.isDead() || !nimbusActivePlayers.contains(id)) {
                stopNimbusCloud(id);
                return;
            }
            boolean isEmp = empoweredNimbusPlayers.contains(id);
            p.setAllowFlight(true);
            p.setFlySpeed(getNimbusFlySpeed(p, id, isEmp));
            p.setFallDistance(0f);
            Location under = p.getLocation().clone().add(0, -0.15, 0);
            World w = p.getWorld();
            w.spawnParticle(Particle.CLOUD, under, 12, 0.65, 0.08, 0.65, 0.03);
            w.spawnParticle(Particle.END_ROD, under, 3, 0.35, 0.05, 0.35, 0.01);
        }, 2L, 2L);
        nimbusTasks.put(id, task);
    }

    private void toggleOrShootWeb(Player player, ItemStack item) {
        UUID id = player.getUniqueId();
        ActiveWebSwing existing = activeWebSwings.remove(id);
        if (existing != null) {
            double slingPower = existing.stars() >= MAX_STARSSS ? 1.45 : 1.05;
            Vector boost = player.getLocation().getDirection().normalize().multiply(slingPower);
            boost.setY(Math.max(existing.stars() >= MAX_STARSSS ? 0.80 : 0.55, boost.getY() + 0.32));
            player.setVelocity(player.getVelocity().multiply(0.45).add(boost));
            webFallImmune.add(id);

            if (existing.transcended()) {
                triggerWebShockwave(player, player.getLocation(), 5.0, 12.0);
            }
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1.1f, 1.35f);
            tickWebActionBar(player);
            return;
        }

        if (!isWebShooterEnhanced(item)) {
            player.sendMessage(ChatColor.YELLOW + "[웹슈터] 강화(1★ 이상 또는 초월)된 웹슈터만 사용할 수 있습니다.");
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastWebShotMs.getOrDefault(id, 0L) < WEB_COOLDOWN_MS) return;
        lastWebShotMs.put(id, now);

        int stars = getStars(item);
        boolean transcended = isTranscended(item);
        double maxRange = getWebMaxRange(stars, transcended);

        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        RayTraceResult hit = player.getWorld().rayTraceBlocks(eye, dir, maxRange);
        if (hit == null) {
            player.sendMessage(ChatColor.GRAY + "[웹슈터] 닿을 수 있는 블록이 없습니다.");
            return;
        }

        Location anchor = hit.getHitPosition().toLocation(player.getWorld());
        double dist = Math.max(3.0, anchor.distance(player.getLocation()));
        double ropeRatio = stars >= MAX_STARSSS ? 0.72 : 0.85;
        int duration = stars >= MAX_STARSSS ? 240 : 160;

        activeWebSwings.put(id, new ActiveWebSwing(anchor, dist * ropeRatio, duration, false, stars, transcended));
        webFallImmune.add(id);

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1.0f, 1.6f);
        player.getWorld().spawnParticle(Particle.CLOUD, anchor, 12, 0.25, 0.25, 0.25, 0.03);
        tickWebActionBar(player);
    }

    private void triggerAxeImpactExplosion(Player owner, Location loc) {
        World world = loc.getWorld();
        if (world == null) return;
        world.createExplosion(loc, 1.35f, false, true, owner);
        world.spawnParticle(Particle.EXPLOSION_EMITTER, loc, 2, 0.4, 0.4, 0.4, 0.05);
        world.spawnParticle(Particle.FLAME, loc, 45, 2.2, 0.8, 2.2, 0.12);
        world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.1f, 0.9f);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Block fireSpot = loc.clone().add(dx, 0, dz).getBlock();
                if (fireSpot.getType().isAir() && !fireSpot.getRelative(BlockFace.DOWN).getType().isAir()) {
                    fireSpot.setType(Material.FIRE);
                    Bukkit.getScheduler().runTaskLater(this, () -> {
                        if (fireSpot.getType() == Material.FIRE) fireSpot.setType(Material.AIR);
                    }, 80L);
                }
            }
        }

        for (Entity e : world.getNearbyEntities(loc, AXE_IMPACT_RADIUS, AXE_IMPACT_RADIUS, AXE_IMPACT_RADIUS)) {
            if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(owner.getUniqueId())) continue;
            target.setFireTicks(100);
            target.damage(AXE_IMPACT_DAMAGE, owner);
        }
    }

    private void triggerAxeSlam(Player player, Location center) {
        World world = center.getWorld();
        if (world == null) return;
        ItemStack hand = player.getInventory().getItemInMainHand();
        int stars = getStars(hand);
        boolean transcendedAxe = hand.getType().name().endsWith("_AXE") && isTranscended(hand);
        double damage = transcendedAxe ? AXE_SLAM_DAMAGE * 1.35 : Math.max(AXE_SLAM_DAMAGE, stars * 5.0);
        double radius = transcendedAxe ? AXE_SLAM_RADIUS + 1.5 : AXE_SLAM_RADIUS;

        world.spawnParticle(Particle.EXPLOSION_EMITTER, center, 2, 0.35, 0.35, 0.35, 0.04);
        world.spawnParticle(Particle.FLAME, center.clone().add(0, 0.5, 0), 240, AXE_FLAME_RADIUS, 1.8, AXE_FLAME_RADIUS, 0.16);
        world.spawnParticle(Particle.LARGE_SMOKE, center.clone().add(0, 0.5, 0), 60, AXE_FLAME_RADIUS * 0.65, 0.9, AXE_FLAME_RADIUS * 0.65, 0.05);
        world.spawnParticle(Particle.SOUL_FIRE_FLAME, center.clone().add(0, 0.4, 0), 40, 1.8, 0.5, 1.8, 0.08);
        world.spawnParticle(Particle.LAVA, center.clone().add(0, 0.3, 0), 28, 1.6, 0.3, 1.6, 0.06);
        world.spawnParticle(Particle.BLOCK, center, 45, 1.9, 0.3, 1.9, 0.16, Material.STONE.createBlockData());

        int points = 28;
        for (int i = 0; i < points; i++) {
            double angle = (2.0 * Math.PI * i) / points;
            for (double r : new double[]{radius * 0.5, radius}) {
                Location ringLoc = center.clone().add(Math.cos(angle) * r, 0.25, Math.sin(angle) * r);
                world.spawnParticle(Particle.FLAME, ringLoc, 3, 0.1, 0.15, 0.1, 0.03);
                if (transcendedAxe) {
                    world.spawnParticle(Particle.SOUL_FIRE_FLAME, ringLoc, 2, 0.08, 0.12, 0.08, 0.02);
                }
            }
        }

        world.strikeLightningEffect(center);
        for (int i = 0; i < 6; i++) {
            double ang = (2.0 * Math.PI * i) / 6.0;
            world.strikeLightningEffect(center.clone().add(Math.cos(ang) * 3.0, 0, Math.sin(ang) * 3.0));
        }
        player.setFireTicks(0);

        int fireRadius = transcendedAxe ? 8 : 6;
        List<Block> placedFires = new ArrayList<>();
        for (int dx = -fireRadius; dx <= fireRadius; dx++) {
            for (int dz = -fireRadius; dz <= fireRadius; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq < 9 || distSq > fireRadius * fireRadius) continue;
                Block spot = center.clone().add(dx, 0, dz).getBlock();
                if (spot.getType().isAir() && !spot.getRelative(BlockFace.DOWN).getType().isAir()) {
                    spot.setType(Material.FIRE);
                    placedFires.add(spot);
                }
            }
        }
        Bukkit.getScheduler().runTaskLater(this, () -> {
            for (Block b : placedFires) {
                if (b.getType() == Material.FIRE) b.setType(Material.AIR);
            }
        }, 120L);
        player.setFireTicks(0);
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 140, 0, false, false, false));

        world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.25f, 0.8f);
        world.playSound(center, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.2f, 0.7f);
        world.playSound(center, Sound.BLOCK_ANVIL_LAND, 0.9f, 0.85f);

        for (Entity e : world.getNearbyEntities(center, radius, 3.5, radius)) {
            if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(player.getUniqueId())) continue;
            target.setFireTicks(transcendedAxe ? 140 : 100);
            target.damage(damage, player);
            if (transcendedAxe) {
                world.strikeLightningEffect(target.getLocation());
            }
            Vector push = target.getLocation().toVector().subtract(center.toVector()).setY(0.55);
            if (push.lengthSquared() > 1e-4) {
                target.setVelocity(push.normalize().multiply(1.35));
            }
        }
    }

    private void triggerBootsSlam(Player player, Location center) {
        long now = System.currentTimeMillis();
        long last = lastBootsSlamTimeMs.getOrDefault(player.getUniqueId(), 0L);
        if (now - last < BOOTS_SLAM_COOLDOWN_MS) return;
        lastBootsSlamTimeMs.put(player.getUniqueId(), now);

        World world = center.getWorld();
        if (world == null) return;

        ItemStack boots = player.getInventory().getBoots();
        boolean transcendedBoots = boots != null && boots.getType().name().endsWith("_BOOTS") && isTranscended(boots);
        double slamRadius = transcendedBoots ? BOOTS_SLAM_RADIUS + 2.5 : BOOTS_SLAM_RADIUS;
        double slamDamage = transcendedBoots ? BOOTS_SLAM_DAMAGE * 1.4 : BOOTS_SLAM_DAMAGE;

        Block below = center.clone().subtract(0, 0.5, 0).getBlock();
        Material crackMat = below.getType().isAir() ? Material.STONE : below.getType();
        world.spawnParticle(Particle.BLOCK, center, 45, 1.6, 0.2, 1.6, 0.15, crackMat.createBlockData());
        world.spawnParticle(Particle.CLOUD, center, 20, 1.4, 0.15, 1.4, 0.08);
        world.strikeLightningEffect(center);
        world.playSound(center, Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1.1f, 0.7f);
        world.playSound(center, Sound.BLOCK_ANVIL_LAND, 0.6f, 0.6f);

        double rSq = slamRadius * slamRadius;
        for (Entity e : world.getNearbyEntities(center, slamRadius, slamRadius, slamRadius)) {
            if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(player.getUniqueId())) continue;
            if (target.getLocation().distanceSquared(center) > rSq) continue;

            world.strikeLightningEffect(target.getLocation());
            target.damage(slamDamage, player);
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 36, 2, false, false, true));
            Vector push = target.getLocation().toVector().subtract(center.toVector()).setY(0.45);
            if (push.lengthSquared() > 0.001) {
                target.setVelocity(push.normalize().multiply(1.15));
            }
        }
    }

    private void triggerSpearGroundSlam(Player player, boolean transcended) {
        UUID playerId = player.getUniqueId();
        World world = player.getWorld();
        axeWarpFallImmune.add(playerId);

        Location center = player.getLocation().clone();
        while (center.getY() > world.getMinHeight() + 1 && center.clone().subtract(0, 0.5, 0).getBlock().isPassable()) {
            center.subtract(0, 0.5, 0);
        }
        center.setYaw(player.getLocation().getYaw());
        center.setPitch(player.getLocation().getPitch());
        player.teleport(center);
        player.setFallDistance(0f);

        double radius = transcended ? SPEAR_GROUND_SLAM_RADIUS + 2.0 : SPEAR_GROUND_SLAM_RADIUS;
        double damage = transcended ? SPEAR_GROUND_SLAM_DAMAGE * 1.3 : SPEAR_GROUND_SLAM_DAMAGE;

        world.playSound(center, Sound.ENTITY_WARDEN_SONIC_BOOM, 1.15f, 1.15f);
        world.playSound(center, Sound.BLOCK_ANVIL_LAND, 0.85f, 0.9f);

        int points = 28;
        for (int i = 0; i < points; i++) {
            double ang = (2.0 * Math.PI * i) / points;
            for (double r : new double[]{radius * 0.45, radius * 0.8, radius}) {
                Location ring = center.clone().add(Math.cos(ang) * r, 0.25, Math.sin(ang) * r);
                world.spawnParticle(Particle.SONIC_BOOM, ring, 1, 0, 0, 0, 0);
                world.spawnParticle(Particle.SOUL_FIRE_FLAME, ring, 2, 0.08, 0.12, 0.08, 0.02);
            }
        }

        double rSq = radius * radius;
        for (Entity e : world.getNearbyEntities(center, radius, 4.0, radius)) {
            if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(playerId)) continue;
            if (target.getLocation().distanceSquared(center) > rSq) continue;
            target.damage(damage, player);
            target.setVelocity(target.getVelocity().setY(transcended ? 1.05 : 0.85));
            world.spawnParticle(Particle.ELECTRIC_SPARK, target.getLocation().add(0, 1.0, 0), 8, 0.3, 0.3, 0.3, 0.05);
        }
    }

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
        world.playSound(start, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.25f, 0.85f);
        world.playSound(start, Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1.15f, 1.1f);

        Set<UUID> hit = new HashSet<>();
        Location lastSafe = start.clone();
        int steps = (int) Math.ceil(range * 2);
        for (int i = 1; i <= steps; i++) {
            Location probe = start.clone().add(dir.clone().multiply(i * 0.5));
            Block feet = probe.getBlock();
            Block head = probe.clone().add(0, 1, 0).getBlock();
            if (!feet.isPassable() || !head.isPassable()) {
                break;
            }
            lastSafe = probe;
            Location particleLoc = probe.clone().add(0, 1.0, 0);
            world.spawnParticle(Particle.SWEEP_ATTACK, particleLoc, 1, 0.1, 0.1, 0.1, 0);
            world.spawnParticle(Particle.ELECTRIC_SPARK, particleLoc, 3, 0.25, 0.25, 0.25, 0.04);
            if (transcended) {
                world.spawnParticle(Particle.SOUL_FIRE_FLAME, particleLoc, 2, 0.15, 0.15, 0.15, 0.02);
            }

            for (Entity e : world.getNearbyEntities(particleLoc, 1.9, 1.8, 1.9)) {
                if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(playerId)) continue;
                if (!hit.add(target.getUniqueId())) continue;
                target.damage(damage, player);
                Vector push = dir.clone().multiply(1.35).setY(0.35);
                target.setVelocity(push);
                world.spawnParticle(Particle.CRIT, target.getLocation().add(0, 1.0, 0), 8, 0.3, 0.3, 0.3, 0.1);
            }
        }

        lastSafe.setYaw(player.getLocation().getYaw());
        lastSafe.setPitch(player.getLocation().getPitch());
        player.teleport(lastSafe);
        player.setVelocity(dir.clone().multiply(0.45));
        player.setFallDistance(0f);
    }

    private void triggerTridentLightningArea(Player attacker, Location center) {
        if (attacker != null && spearEffectGuard.contains(attacker.getUniqueId())) return;
        if (attacker != null) spearEffectGuard.add(attacker.getUniqueId());

        try {
            World world = center.getWorld();
            if (world == null) return;

            world.strikeLightningEffect(center);
            world.spawnParticle(Particle.ELECTRIC_SPARK, center.clone().add(0, 1, 0), 36, 1.8, 1.0, 1.8, 0.18);
            world.playSound(center, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1.0f, 1.05f);

            double radiusSq = TRIDENT_LIGHTNING_RADIUS * TRIDENT_LIGHTNING_RADIUS;
            for (Entity entity : world.getNearbyEntities(center, TRIDENT_LIGHTNING_RADIUS, TRIDENT_LIGHTNING_RADIUS, TRIDENT_LIGHTNING_RADIUS)) {
                if (!(entity instanceof LivingEntity target)) continue;
                if (attacker != null && target.getUniqueId().equals(attacker.getUniqueId())) continue;
                if (target.getLocation().distanceSquared(center) > radiusSq) continue;

                if (attacker != null) {
                    target.damage(TRIDENT_LIGHTNING_DAMAGE, attacker);
                } else {
                    target.damage(TRIDENT_LIGHTNING_DAMAGE);
                }
            }
        } finally {
            if (attacker != null) spearEffectGuard.remove(attacker.getUniqueId());
        }
    }

    private void triggerWardenSonicBoom(Player attacker, Location rawCenter) {
        if (attacker != null && spearEffectGuard.contains(attacker.getUniqueId())) return;
        if (attacker != null) spearEffectGuard.add(attacker.getUniqueId());

        try {
            Location center = rawCenter.clone();
            Location origin = (attacker != null) ? attacker.getEyeLocation() : center.clone().add(0, 1, 0);
            Vector delta = center.toVector().subtract(origin.toVector());
            double dist = delta.length();
            if (dist > 0.001) {
                Vector step = delta.normalize();
                int steps = Math.min(28, (int) Math.ceil(dist * 2));
                for (int i = 1; i <= steps; i++) {
                    Location pLoc = origin.clone().add(step.clone().multiply(i * 0.5));
                    center.getWorld().spawnParticle(Particle.SONIC_BOOM, pLoc, 1, 0, 0, 0, 0);
                }
            }
            center.getWorld().spawnParticle(Particle.SONIC_BOOM, center.clone().add(0, 1, 0), 3, 0.8, 0.6, 0.8, 0);
            center.getWorld().playSound(center, Sound.ENTITY_WARDEN_SONIC_BOOM, 1.0f, 1.0f);

            double radiusSq = SPEAR_SONIC_RADIUS * SPEAR_SONIC_RADIUS;
            for (Entity entity : center.getWorld().getNearbyEntities(center, SPEAR_SONIC_RADIUS, SPEAR_SONIC_RADIUS, SPEAR_SONIC_RADIUS)) {
                if (!(entity instanceof LivingEntity target)) continue;
                if (attacker != null && target.getUniqueId().equals(attacker.getUniqueId())) continue;
                if (target.getLocation().distanceSquared(center) > radiusSq) continue;

                if (attacker != null) {
                    target.damage(SPEAR_SONIC_DAMAGE, attacker);
                    Vector push = target.getLocation().toVector().subtract(attacker.getLocation().toVector()).setY(0.35);
                    if (push.lengthSquared() > 0.001) {
                        target.setVelocity(push.normalize().multiply(0.95));
                    }
                } else {
                    target.damage(SPEAR_SONIC_DAMAGE);
                }
            }
        } finally {
            if (attacker != null) spearEffectGuard.remove(attacker.getUniqueId());
        }
    }

    private void triggerWebShockwave(Player owner, Location center, double radius, double damage) {
        UUID ownerId = owner.getUniqueId();
        if (!webShockwaveGuard.add(ownerId)) return;
        try {
            World world = center.getWorld();
            if (world == null) return;
            world.spawnParticle(Particle.SWEEP_ATTACK, center.clone().add(0, 0.8, 0), 6, 1.5, 0.4, 1.5, 0.05);
            world.playSound(center, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.1f, 0.9f);
            for (Entity e : world.getNearbyEntities(center, radius, radius, radius)) {
                if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(ownerId)) continue;
                target.damage(damage, owner);
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 50, 2, false, false, true));
            }
        } finally {
            webShockwaveGuard.remove(ownerId);
        }
    }

    private void tryAxeMegaJump(Player player) {
        UUID id = player.getUniqueId();
        if (axeMegaJumpShiftLock.contains(id) || axeMegaJumpAirborne.contains(id)) return;

        ItemStack hand = player.getInventory().getItemInMainHand();
        if (!hand.getType().name().endsWith("_AXE") || getStars(hand) < MAX_STARSSS) return;

        long now = System.currentTimeMillis();
        long lastSneak = lastAxeSneakTimeMs.getOrDefault(id, 0L);
        if (!player.isSneaking() && (now - lastSneak) > AXE_SNEAK_WINDOW_MS) return;

        long lastJump = lastAxeMegaJumpTimeMs.getOrDefault(id, 0L);
        if (now - lastJump < AXE_MEGA_JUMP_COOLDOWN_MS) return;
        lastAxeMegaJumpTimeMs.put(id, now);
        lastAxeSneakTimeMs.remove(id);

        axeMegaJumpShiftLock.add(id);
        axeMegaJumpAirborne.add(id);
        pendingAxeGroundSlam.remove(id);
        pendingBootsGroundSlam.remove(id);
        axeWarpFallImmune.add(id);
        bootAlwaysSlamFallImmune.add(id);

        Vector forward = player.getLocation().getDirection().setY(0);
        if (forward.lengthSquared() < 1e-4) forward = new Vector(0, 0, 1);
        double powerY = isTranscended(hand) ? 3.55 : 3.25;
        player.setVelocity(forward.normalize().multiply(1.15).setY(powerY));
        player.setFallDistance(0f);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1.15f, 0.9f);

        BukkitTask old = axeMegaJumpStormTasks.remove(id);
        if (old != null) old.cancel();

        final long expireAt = now + 4500L;
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, () -> {
            Player p = Bukkit.getPlayer(id);
            if (p == null || !p.isOnline() || p.isDead() || System.currentTimeMillis() > expireAt) {
                stopAxeMegaJumpStorm(id, false);
                return;
            }
            Location loc = p.getLocation();
            World w = p.getWorld();
            w.strikeLightningEffect(loc);
            for (int i = 0; i < 3; i++) {
                double ang = ThreadLocalRandom.current().nextDouble(0, Math.PI * 2);
                double r = ThreadLocalRandom.current().nextDouble(2.0, 8.0);
                w.strikeLightningEffect(loc.clone().add(Math.cos(ang) * r, 0, Math.sin(ang) * r));
            }
            w.spawnParticle(Particle.FLAME, loc, 60, 2.5, 1.4, 2.5, 0.2);
            if (p.isOnGround() && p.getVelocity().getY() <= 0.05) {
                stopAxeMegaJumpStorm(id, true);
            }
        }, 2L, 3L);
        axeMegaJumpStormTasks.put(id, task);
    }

    private void tryDropMagicBookFromStone(Block block) {
        if (block == null || !isStoneType(block.getType())) return;
        if (ThreadLocalRandom.current().nextDouble() < 0.00001) {
            World world = block.getWorld();
            world.dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), createMagicBookItem(1));
            world.playSound(block.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.4f);
        }
    }

    private void tryTridentEquipBolt(Player player, ItemStack item) {
        if (player == null || item == null || item.getType() != Material.TRIDENT) return;
        if (getStars(item) < MAX_STARSSS) return;
        long now = System.currentTimeMillis();
        long last = lastTridentEquipBoltMs.getOrDefault(player.getUniqueId(), 0L);
        if (now - last < 600L) return;
        lastTridentEquipBoltMs.put(player.getUniqueId(), now);
        triggerTridentLightningArea(player, player.getLocation());
    }

    private void updateLoreTag(ItemMeta meta, String tag) {
        List<String> lore = meta.getLore() == null ? new ArrayList<>() : new ArrayList<>(meta.getLore());
        String prefix = tag.substring(0, Math.min(4, tag.length()));
        lore.removeIf(line -> line.startsWith(prefix));
        lore.add(tag);
        meta.setLore(lore);
    }

    // ==================== INNER TYPES ====================
    private record ActiveAxeThrow(ItemDisplay display, BukkitTask task, ItemStack snapshot, int slot) {}

    private record ActiveVerticalAxe(ItemStack item, int slot, ItemDisplay display, BukkitTask task) {}

    private record ActiveWebSwing(
            Location anchor,
            double ropeLength,
            int ticksLeft,
            boolean pulling,
            int stars,
            boolean transcended
    ) {}

    private record ActiveYonduArrow(ItemStack bow, int slot, ItemDisplay display, BukkitTask task) {}

    public enum MobRole {
        RUSHER("돌격병", ChatColor.RED),
        TANK("탱커", ChatColor.BLUE),
        RANGER("저격수", ChatColor.GREEN),
        MEDIC("사제", ChatColor.LIGHT_PURPLE),
        BOSS("고대 보스", ChatColor.DARK_RED);

        public final String label;
        public final ChatColor color;

        MobRole(String label, ChatColor color) {
            this.label = label;
            this.color = color;
        }
    }

    private class RaidSession {
        private final UUID owner;
        private final Location center;
        private final List<LivingEntity> spawned = new ArrayList<>();
        private int wave = 0;

        RaidSession(UUID owner, Location center) {
            this.owner = owner;
            this.center = center;
        }

        void runWave(int w) {
            this.wave = w;
            Player ownerPlayer = Bukkit.getPlayer(owner);
            if (ownerPlayer == null || !ownerPlayer.isOnline()) {
                cleanup();
                return;
            }
            if (w > 3) {
                ownerPlayer.sendMessage(ChatColor.LIGHT_PURPLE + "레이드 클리어! 별가루와 토템 보상이 지급됩니다.");
                ownerPlayer.getInventory().addItem(createStardust(6), createTotemItem(TOTEM_IDS.get(random.nextInt(TOTEM_IDS.size()))));
                activeRaids.remove(owner);
                return;
            }

            ownerPlayer.sendMessage(ChatColor.RED + "웨이브 " + w + "/3 시작!");
            int count = 3 + w * 2;
            for (int i = 0; i < count; i++) {
                Location spawnLoc = center.clone().add(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
                EntityType type = (w == 3 && i == 0) ? EntityType.RAVAGER : EntityType.VINDICATOR;
                LivingEntity mob = (LivingEntity) center.getWorld().spawnEntity(spawnLoc, type);
                mob.setCustomName("§c레이드 수호자 [W" + w + "]");
                mob.setCustomNameVisible(true);
                spawned.add(mob);
            }

            new BukkitRunnable() {
                @Override
                public void run() {
                    spawned.removeIf(e -> e.isDead() || !e.isValid());
                    if (!activeRaids.containsKey(owner)) {
                        cancel();
                        return;
                    }
                    if (spawned.isEmpty()) {
                        cancel();
                        runWave(wave + 1);
                    }
                }
            }.runTaskTimer(StarforcePlugin.this, 60L, 40L);
        }

        void cleanup() {
            for (LivingEntity e : spawned) {
                if (e.isValid()) e.remove();
            }
            spawned.clear();
        }
    }

    // ==================== DIAMOND GACHA & WILD RESTRICTIONS ====================
    private boolean isGachaItem(ItemStack item) {
        return item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(gachaItemKey, PersistentDataType.BYTE);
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

    private ItemStack rollDiamondGachaItem(int roll) {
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

    private void openDiamondGachaGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, GUI_GACHA);
        inv.setItem(13, makeGuiItem(Material.DIAMOND, ChatColor.AQUA + "가챠 1회 뽑기",
                List.of(ChatColor.YELLOW + "비용: 다이아몬드 1개", ChatColor.GRAY + "클릭하면 가챠 상자 지급")));
        player.openInventory(inv);
    }

    private void openScrollShopGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, GUI_SCROLL_SHOP);
        ItemStack enchant = createScroll("enchant", ChatColor.LIGHT_PURPLE + "마법부여 주문서", "마법부여대에서 옵션 재설정", 1);
        inv.setItem(9, priced(enchant.clone(), "철 4개"));
        inv.setItem(10, priced(enchant.clone(), "에메랄드 1개"));
        ItemStack enhance = createScroll("enhance", ChatColor.GOLD + "강화 주문서", "모루에서 스타포스 강화", 1);
        inv.setItem(12, priced(enhance.clone(), "철 16개"));
        inv.setItem(13, priced(enhance.clone(), "금 4개"));
        inv.setItem(14, priced(enhance.clone(), "다이아 1개"));
        inv.setItem(16, priced(createEchoShard(1), "다이아 16개"));
        player.openInventory(inv);
    }

    private ItemStack priced(ItemStack item, String price) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
            lore.add(ChatColor.YELLOW + "가격: " + price);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private int countPlain(Player player, Material type) {
        int total = 0;
        for (ItemStack it : player.getInventory().getStorageContents()) {
            if (it != null && it.getType() == type) total += it.getAmount();
        }
        return total;
    }

    private void buyFromShop(Player player, int slot) {
        ItemStack product;
        Map<Material, Integer> cost = new LinkedHashMap<>();
        switch (slot) {
            case 9, 10 -> {
                product = createScroll("enchant", ChatColor.LIGHT_PURPLE + "마법부여 주문서", "마법부여대에서 옵션 재설정", 1);
                if (slot == 9) cost.put(Material.IRON_INGOT, 4);
                else cost.put(Material.EMERALD, 1);
            }
            case 12, 13, 14 -> {
                product = createScroll("enhance", ChatColor.GOLD + "강화 주문서", "모루에서 스타포스 강화", 1);
                if (slot == 12) cost.put(Material.IRON_INGOT, 16);
                else if (slot == 13) cost.put(Material.GOLD_INGOT, 4);
                else cost.put(Material.DIAMOND, 1);
            }
            case 16 -> {
                product = createEchoShard(1);
                cost.put(Material.DIAMOND, 16);
            }
            default -> { return; }
        }
        for (Map.Entry<Material, Integer> e : cost.entrySet()) {
            if (countPlain(player, e.getKey()) < e.getValue()) {
                player.sendMessage(ChatColor.RED + "[상점] 재료가 부족합니다.");
                return;
            }
        }
        cost.forEach((type, amount) -> player.getInventory().removeItem(new ItemStack(type, amount)));
        giveOrDrop(player, product);
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1f, 1f);
        player.sendMessage(ChatColor.GREEN + "[상점] 구매 완료!");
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
        Vector forward = base.getDirection().setY(0);
        if (forward.lengthSquared() < 1e-4) forward = new Vector(0, 0, 1);
        forward.normalize();
        // NPC가 바라보는 방향의 좌우로 배치 (카운터 뒤, 상점 안)
        Vector side = new Vector(-forward.getZ(), 0, forward.getX()).multiply(1.5);
        Villager gachaNpc = (Villager) w.spawnEntity(base.clone().add(side), EntityType.VILLAGER);
        setupRoleVillager(gachaNpc, ChatColor.LIGHT_PURPLE + "가챠 상인", "gacha");
        Villager scrollNpc = (Villager) w.spawnEntity(base.clone().subtract(side), EntityType.VILLAGER);
        setupRoleVillager(scrollNpc, ChatColor.AQUA + "강화·주문서 상인", "scroll");
    }

    private void setupRoleVillager(Villager v, String name, String role) {
        v.setCustomName(name);
        v.setCustomNameVisible(true);
        v.setAI(false);
        v.setInvulnerable(true);
        v.setSilent(true);
        v.setPersistent(true);
        v.getPersistentDataContainer().set(KEY_NPC_ROLE, PersistentDataType.STRING, role);
    }

    @EventHandler
    public void onRoleNpcInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!(event.getRightClicked() instanceof Villager v)) return;
        String role = v.getPersistentDataContainer().get(KEY_NPC_ROLE, PersistentDataType.STRING);
        if (role == null) return;
        event.setCancelled(true);
        if ("gacha".equals(role)) openDiamondGachaGUI(event.getPlayer());
        else if ("scroll".equals(role)) openScrollShopGUI(event.getPlayer());
    }

    private int removeShopRoleNpcs(Player player, double radius, boolean all) {
        int count = 0;
        for (World world : all ? Bukkit.getWorlds() : List.of(player.getWorld())) {
            for (Villager v : world.getEntitiesByClass(Villager.class)) {
                if (v.getPersistentDataContainer().has(KEY_NPC_ROLE, PersistentDataType.STRING)
                        && (all || v.getLocation().distanceSquared(player.getLocation()) <= radius * radius)) {
                    v.remove();
                    count++;
                }
            }
        }
        return count;
    }

    @EventHandler
    public void onDiamondShopClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();
        if (!title.equals(GUI_GACHA) && !title.equals(GUI_SCROLL_SHOP)) return;
        event.setCancelled(true);
        int slot = event.getRawSlot();

        if (title.equals(GUI_GACHA)) {
            if (slot != 13) return;
            if (!consumeDiamond(player, 1)) {
                player.sendMessage(ChatColor.RED + "[가챠] 다이아몬드 1개가 필요합니다.");
                return;
            }
            giveOrDrop(player, createGachaBox(1));
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.3f);
            player.sendMessage(ChatColor.GOLD + "[가챠] 상자를 받았습니다! 땅에 설치해서 열어보세요.");
            return;
        }

        buyFromShop(player, slot);
    }

    private void handleTempleCommand(Player player, String[] args) {
        if (args.length >= 2 && args[1].equalsIgnoreCase("tp")) {
            if (templeCenter == null) {
                player.sendMessage(ChatColor.RED + "먼저 /sf temple build 로 신전을 지어주세요.");
                return;
            }
            player.teleport(templeCenter.clone().add(2.5, 0, 0.5));
            return;
        }
        if (args.length < 2 || !args[1].equalsIgnoreCase("build")) {
            player.sendMessage(ChatColor.YELLOW + "사용법: /sf temple <build|tp>");
            return;
        }
        templeCenter = player.getLocation().getBlock().getLocation();
        buildTemple(templeCenter);
        player.teleport(templeCenter.clone().add(2.5, 0, 0.5));
        player.sendMessage(ChatColor.GOLD + "고대 신전이 생성되었습니다.");
    }

    // ==================== RARITY & GACHA POOLS ====================
    // 레전더리 = 네더라이트 (최종), 신화 = 다이아몬드, 에픽 = 금 방어구, 레어 = 철 도구/방어구
    public enum Rarity {
        RARE("레어", ChatColor.GREEN, 60.0),
        EPIC("에픽", ChatColor.GOLD, 27.0),
        MYTHIC("신화", ChatColor.AQUA, 10.0),
        LEGENDARY("레전더리", ChatColor.LIGHT_PURPLE, 3.0);

        public final String label;
        public final ChatColor color;
        public final double weight;

        Rarity(String label, ChatColor color, double weight) {
            this.label = label;
            this.color = color;
            this.weight = weight;
        }
    }

    public static class StarforceShopSafeZoneListener implements Listener {

        public static final double SAFE_ZONE_RADIUS = 25.0;
        private static final double SAFE_ZONE_RADIUS_SQ = SAFE_ZONE_RADIUS * SAFE_ZONE_RADIUS;

        private final JavaPlugin plugin;
        private final NamespacedKey traderNpcKey;

        public StarforceShopSafeZoneListener(JavaPlugin plugin, NamespacedKey traderNpcKey) {
            this.plugin = plugin;
            this.traderNpcKey = traderNpcKey;
            startEntityRepelTask();
        }

        public static Location getFrontLocation(Player player, double distance) {
            Location eye = player.getLocation().clone();
            Vector forward = eye.getDirection().setY(0);
            if (forward.lengthSquared() < 1e-4) {
                forward = new Vector(0, 0, 1);
            }
            forward.normalize();

            Location spawnLoc = eye.add(forward.multiply(distance));
            spawnLoc.setY(player.getLocation().getY());
            spawnLoc.setYaw(player.getLocation().getYaw() + 180.0f);
            spawnLoc.setPitch(0.0f);
            return spawnLoc;
        }

        public boolean isInShopSafeZone(Location loc) {
            if (loc == null || loc.getWorld() == null) return false;
            World world = loc.getWorld();
            Collection<Entity> nearby = world.getNearbyEntities(loc, SAFE_ZONE_RADIUS, SAFE_ZONE_RADIUS, SAFE_ZONE_RADIUS);
            for (Entity entity : nearby) {
                if (isStarforceTrader(entity)) {
                    if (entity.getLocation().distanceSquared(loc) <= SAFE_ZONE_RADIUS_SQ) {
                        return true;
                    }
                }
            }
            return false;
        }

        public boolean isStarforceTrader(Entity entity) {
            if (!(entity instanceof Villager villager)) return false;
            Byte tag = villager.getPersistentDataContainer().get(traderNpcKey, PersistentDataType.BYTE);
            if (tag != null && tag == (byte) 1) return true;
            return villager.getPersistentDataContainer().has(new NamespacedKey(plugin, "sf_npc_role"), PersistentDataType.STRING);
        }

        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
        public void onCombatInSafeZone(EntityDamageByEntityEvent event) {
            Entity victim = event.getEntity();
            Entity damager = event.getDamager();
            if (damager instanceof Projectile proj && proj.getShooter() instanceof Entity shooter) {
                damager = shooter;
            }

            if (isInShopSafeZone(victim.getLocation()) || (damager != null && isInShopSafeZone(damager.getLocation()))) {
                event.setCancelled(true);
                if (damager instanceof Player player) {
                    player.sendMessage(ChatColor.RED + "[안전구역] 스타포스 상점 반경 25블록 이내에서는 전투할 수 없습니다.");
                }
            }
        }

        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
        public void onDamageInSafeZone(EntityDamageEvent event) {
            Entity entity = event.getEntity();
            if (isStarforceTrader(entity)) {
                event.setCancelled(true);
                return;
            }
            if (entity instanceof Player && isInShopSafeZone(entity.getLocation())) {
                EntityDamageEvent.DamageCause cause = event.getCause();
                if (cause == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
                        || cause == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION
                        || cause == EntityDamageEvent.DamageCause.FIRE
                        || cause == EntityDamageEvent.DamageCause.FIRE_TICK
                        || cause == EntityDamageEvent.DamageCause.LIGHTNING
                        || cause == EntityDamageEvent.DamageCause.SONIC_BOOM) {
                    event.setCancelled(true);
                }
            }
        }

        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
        public void onCreatureSpawnInSafeZone(CreatureSpawnEvent event) {
            LivingEntity entity = event.getEntity();
            if (entity instanceof Player) return;
            if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.CUSTOM) return;

            if (isInShopSafeZone(event.getLocation())) {
                event.setCancelled(true);
            }
        }

        private void startEntityRepelTask() {
            Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                for (World world : Bukkit.getWorlds()) {
                    for (Villager villager : world.getEntitiesByClass(Villager.class)) {
                        if (!isStarforceTrader(villager)) continue;
                        Location center = villager.getLocation();

                        for (Entity entity : world.getNearbyEntities(center, SAFE_ZONE_RADIUS, SAFE_ZONE_RADIUS, SAFE_ZONE_RADIUS)) {
                            if (entity instanceof Player) continue;
                            if (isStarforceTrader(entity)) continue;
                            if (!(entity instanceof LivingEntity)) continue;

                            Location eLoc = entity.getLocation();
                            double distSq = eLoc.distanceSquared(center);
                            if (distSq > SAFE_ZONE_RADIUS_SQ) continue;

                            Vector away = eLoc.toVector().subtract(center.toVector());
                            away.setY(0.15);
                            if (away.lengthSquared() < 1e-4) {
                                away = new Vector(1, 0.15, 0);
                            }
                            entity.setVelocity(away.normalize().multiply(0.85));
                        }
                    }
                }
            }, 10L, 10L);
        }
    }

    // 22-Tier Totem Registry (with Rarity Mapping)
    public enum TotemType {
        // RARE (8종)
        NULL("무효의 토템", "피해 1회 무효화", Rarity.RARE),
        MIRROR("거울의 토템", "피격 시 피해 25% 반사", Rarity.RARE),
        VAMPIRE("흡혈의 토템", "피해량의 15% 회복", Rarity.RARE),
        FROST("서리의 토템", "타격 시 대상 둔화 부여", Rarity.RARE),
        SWIFT("신속의 토템", "이동 속도 상시 증가", Rarity.RARE),
        IRONCLAD("철벽의 토템", "방어력 +6 효과", Rarity.RARE),
        LUNAR("달의 토템", "밤 시간 체력 재생 강화", Rarity.RARE),
        VENOM("맹독의 토템", "타격 시 중독 부여", Rarity.RARE),

        // EPIC (7종)
        AEGIS("이지스의 토템", "받는 피해 30% 감소", Rarity.EPIC),
        THUNDER("천둥의 토템", "타격 시 15% 확률 번개 소환", Rarity.EPIC),
        BERSERK("광전사의 토템", "체력 40% 이하일 때 공격력 40% 증가", Rarity.EPIC),
        VOID("공허의 토템", "방어 무시 추가 피해", Rarity.EPIC),
        SOLAR("태양의 토템", "낮 시간 공격력 20% 증가", Rarity.EPIC),
        CHRONO("시간의 토템", "피격 시 10% 확률 쿨타임/무적 연장", Rarity.EPIC),
        TITAN("거인의 토템", "최대 체력 +10 증가", Rarity.EPIC),

        // MYTHIC (4종 - 다이아몬드 장비와 동일 티어)
        GUILLOTINE("단두대의 토템", "체력 25% 이하 적 즉사 확률", Rarity.MYTHIC),
        EXECUTIONER("처형자의 토템", "보스/웨이브 몹 대상 피해 +25%", Rarity.MYTHIC),
        GUARDIAN("수호자의 토템", "치명상 방어 및 흡수 보호막", Rarity.MYTHIC),
        STORM("폭풍의 토템", "주변 적 넉백 및 번개 연쇄", Rarity.MYTHIC),

        // LEGENDARY (3종 - 네더라이트 장비와 동일 최종 티어)
        PHOENIX("불사조의 토템", "사망 시 체력 50% 부활 및 화염 면역", Rarity.LEGENDARY),
        ECLIPSE("일식의 토템", "치명타 확률/피해 대폭 증가", Rarity.LEGENDARY),
        STARLIGHT("별빛의 토템", "모든 능력치 상승 (최종 레전더리)", Rarity.LEGENDARY);

        public final String displayName;
        public final String description;
        public final Rarity rarity;

        TotemType(String displayName, String description, Rarity rarity) {
            this.displayName = displayName;
            this.description = description;
            this.rarity = rarity;
        }
    }

    // ==================== AWAKENING SYSTEM ====================
    private boolean isAwakened(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta() || awakenKey == null) return false;
        Byte val = item.getItemMeta().getPersistentDataContainer().get(awakenKey, PersistentDataType.BYTE);
        return val != null && val == (byte) 1;
    }

    private void setAwakened(ItemStack item, boolean awakened) {
        if (item == null || item.getType().isAir() || awakenKey == null) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        org.bukkit.persistence.PersistentDataContainer pdc = meta.getPersistentDataContainer();
        if (awakened) {
            pdc.set(awakenKey, PersistentDataType.BYTE, (byte) 1);
        } else {
            pdc.remove(awakenKey);
        }
        List<String> lore = meta.hasLore() ? new ArrayList<>(Objects.requireNonNull(meta.getLore())) : new ArrayList<>();
        lore.removeIf(line -> ChatColor.stripColor(line).startsWith("각성:"));
        if (awakened) {
            int idx = Math.min(1, lore.size());
            lore.add(idx, ChatColor.LIGHT_PURPLE + "각성: " + ChatColor.WHITE + "완료");
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
    }

    private double getAwakenDamageMultiplier(ItemStack weapon) {
        return isAwakened(weapon) ? 1.25 : 1.0;
    }

    private long getAwakenCooldownMs(ItemStack weapon, long baseMs) {
        return isAwakened(weapon) ? Math.round(baseMs * 0.8) : baseMs;
    }

    private boolean attemptAwaken(Player player, ItemStack target) {
        if (target == null || target.getType().isAir() || !isTargetEquipment(target.getType())) {
            player.sendMessage(ChatColor.RED + "손에 각성할 장비를 들어주세요.");
            return false;
        }
        if (getStars(target) < MAX_STARSSS) {
            player.sendMessage(ChatColor.RED + "각성은 " + MAX_STARSSS + "★ 장비만 가능합니다.");
            return false;
        }
        if (isAwakened(target)) {
            player.sendMessage(ChatColor.YELLOW + "이미 각성된 장비입니다.");
            return false;
        }
        if (!consumeScroll(player, "echo") || !consumeStardust(player, 10)) {
            player.sendMessage(ChatColor.RED + "각성에 초월석 1개와 별가루 10개가 필요합니다.");
            return false;
        }
        setAwakened(target, true);
        player.updateInventory();
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.2f);
        player.sendMessage(ChatColor.LIGHT_PURPLE + "장비가 각성했습니다! (무기/장비 각성 효과 적용)");
        return true;
    }
}
