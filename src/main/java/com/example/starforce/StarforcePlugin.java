package com.example.starforce;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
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
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.Trident;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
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
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.FluidCollisionMode;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;

public class StarforcePlugin extends JavaPlugin implements CommandExecutor, TabCompleter, Listener {

    private static final int MAX_STARSSS = 10;
    private static final int MAX_ENCHANT_LINES = 5;
    private static final double LINE_EXPAND_CHANCE = 0.25;
    private static final boolean INCLUDE_CURSED_ENCHANTS = false;
    private static final double SWORD_LIFESTEAL_RATIO = 0.20;
    private static final double SWORD_TRANSCEND_LIFESTEAL_RATIO = 0.30;
    private static final double TRANSCEND_SUCCESS_RATE = 0.05;
    private static final double CHESTPLATE_TRANSCEND_MAX_HP = 100.0;
    private static final double SPEAR_SONIC_RADIUS = 7.0;
    private static final double SPEAR_SONIC_DAMAGE = 40.0;
    private static final double TRIDENT_LIGHTNING_DAMAGE = 18.0;
    private static final double TRIDENT_LIGHTNING_RADIUS = 7.5;
    private static final double TRIDENT_FLIGHT_RADIUS = 1.6;
    private static final double TRIDENT_FLIGHT_DAMAGE = 9.0;
    private static final double SPEAR_SUCCESS_MULTIPLIER = 0.65;
    private static final long SPEAR_RIGHT_CLICK_COOLDOWN_MS = 750L;
    private static final long SPEAR_LANCE_COOLDOWN_MS = 1800L;
    private static final double SPEAR_LANCE_RANGE = 26.0;
    private static final double SPEAR_LANCE_DAMAGE = 34.0;
    private static final long SPEAR_GROUND_SLAM_COOLDOWN_MS = 2200L;
    private static final double SPEAR_GROUND_SLAM_RADIUS = 8.0;
    private static final double SPEAR_GROUND_SLAM_DAMAGE = 32.0;
    private static final long TRIDENT_RIGHT_CLICK_COOLDOWN_MS = 750L;
    private static final long TRIDENT_RIPTIDE_DASH_COOLDOWN_MS = 900L;
    private static final long AXE_BOOMERANG_COOLDOWN_MS = 1300L;
    private static final double AXE_BOOMERANG_RANGE = 75.0;
    private static final double AXE_BOOMERANG_HIT_DAMAGE = 24.0;
    private static final double AXE_IMPACT_RADIUS = 10.5;
    private static final double AXE_IMPACT_DAMAGE = 36.0;
    private static final float AXE_SPIN_STEP = 0.45f;
    private static final double AXE_ARRIVE_RADIUS_SQ = 2.8 * 2.8;
    private static final double AXE_SLAM_RADIUS = 12.5;
    private static final double AXE_FLAME_RADIUS = 9.5;
    private static final double AXE_SLAM_DAMAGE = 48.0;
    private static final int AXE_EMBEDDED_RECALL_TICKS = 48;
    private static final long AXE_MEGA_JUMP_COOLDOWN_MS = 850L;
    private static final long AXE_SNEAK_WINDOW_MS = 450L;
    private static final double BOOTS_SLAM_MIN_FALL = 5.0;
    private static final double BOOTS_SLAM_RADIUS = 5.0;
    private static final double BOOTS_SLAM_DAMAGE = 26.0;
    private static final long BOOTS_SLAM_COOLDOWN_MS = 600L;
    private static final double BOW_DAMAGE_PER_STAR = 1.4;
    private static final double BOW_MIN_BASE_DAMAGE = 6.0;
    private static final float BOW_EXPLOSION_POWER = 2.6f;
    private static final double BOW_EXPLOSION_RADIUS = 11.5;
    private static final int BOW_EXTRA_ARROW_COUNT = 12;
    private static final int BOW_BURN_TICKS = 120;
    private static final double BOW_EXPLOSION_EXTRA_DAMAGE = 11.0;
    private static final long BOW_DRAW_COOLDOWN_MS = 1000L;
    private static final int YONDU_MAX_TICKS = 1200;
    private static final String YONDU_SOUND_KEY = "starforce:yondu_whistle";
    private static final double NETHER_STAR_DAMAGE = 60.0;
    private static final double NETHER_STAR_TRANSCEND_DAMAGE = 120.0;
    private static final int CRESCENT_WAVE_FAN_COUNT = 5;
    private static final int CRESCENT_WAVE_BURSTS = 2;
    private static final long CRESCENT_WAVE_BURST_DELAY_TICKS = 2L;
    private static final double CRESCENT_WAVE_SPREAD_DEG = 24.0;
    private static final double CRESCENT_WAVE_DAMAGE = 28.0;
    private static final double CRESCENT_WAVE_LIFESTEAL_RATIO = 0.30;
    private static final long SWORD_WAVE_COOLDOWN_MS = 450L;
    private static final int EXTRA_REVIVE_LEVEL_COST = 10;
    private static final long EXTRA_REVIVE_PROMPT_TIMEOUT_TICKS = 600L;
    private static final double TEN_STAR_SHIELD_REFLECT_RATIO = 0.80;
    private static final int SHIELD_REPAIR_LEVEL_COST = 1;
    private static final long SHIELD_REPAIR_PROMPT_TIMEOUT_TICKS = 600L;
    private static final long SHIELD_REPAIR_PROMPT_COOLDOWN_MS = 120_000L;
    private static final long INFINITE_JUMP_COOLDOWN_MS = 160L;
    private static final long NETHER_STAR_COOLDOWN_MS = 60_000L;
    private static final double ENDER_PEARL_SHIELD_RADIUS = 2.6;
    private static final double ENDER_PEARL_SONIC_REFLECT_DAMAGE = 12.0;
    private static final long CHORUS_SNEAK_CANCEL_MS = 10_000L;
    private static final double WEB_BASE_RANGE = 180.0;
    private static final long WEB_COOLDOWN_MS = 350L;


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
    private static final String ENCHANT_GUI_TITLE = ChatColor.DARK_PURPLE + "마법부여대 - 옵션 재설정";
    private static final String ENHANCE_GUI_TITLE = ChatColor.DARK_GRAY + "모루 - 스타포스 강화";
    private static final long TIMESTOP_COOLDOWN_MS = 300_000L; // 5분
    private static final double TIMESTOP_RADIUS = 30.0;
    private static final int TIMESTOP_DURATION_TICKS = 200; // 10초
    private static final double GRENADE_RADIUS = 6.5;
    private static final double GRENADE_DAMAGE = 42.0;
    private static final float GRENADE_EXPLOSION_POWER = 3.5f;
    private static final double TRIDENT_CHAIN_DEFAULT_RANGE = 45.0;
    private static final double TRIDENT_CHAIN_STEP = 2.5;
    private static final double TRIDENT_CHAIN_DAMAGE = 7.0;
    private static final double TRIDENT_CHAIN_FINALE_DAMAGE = 18.0;
    private static final double TRIDENT_CHAIN_HIT_RADIUS = 1.8;

    private static final List<String> GIVE_ITEMS = List.of(
            "enchant", "enhance", "echo", "book", "magicbook",
            "spectral_arrow", "ender_pearl", "nether_star", "chorus", "nimbus", "webshooter",
            "timestop", "smoke", "grenade", "stardust", "safeguard", "ruined"
    );
    private static final String FURNACE_GUI_TITLE = ChatColor.DARK_RED + "용광로 - 분해 & 합치기";
    private static final String TRANSCEND_GUI_TITLE = ChatColor.DARK_AQUA + "대장장이 작업대 - 초월석 강화";

    private NamespacedKey starKey;
    private NamespacedKey transcendKey;
    private NamespacedKey transcendSigKey;
    private NamespacedKey enchantLinesKey;
    private NamespacedKey totemChargesKey;
    private NamespacedKey scrollTypeKey;
    private NamespacedKey explosiveArrowKey;
    private NamespacedKey tridentHitKey;
    private NamespacedKey traderNpcKey;
    private StarforceShopSafeZoneListener shopSafeZoneListener;
    private NamespacedKey chorusItemKey;
    private NamespacedKey nimbusItemKey;
    private NamespacedKey magicBookKey;
    private NamespacedKey consumableEmpoweredKey;
    private NamespacedKey guideBookKey;
    private NamespacedKey specialItemKey;
    private NamespacedKey webShooterKey;
    private NamespacedKey throwableTypeKey;

    private final Map<UUID, BukkitTask> chorusStormTasks = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> chorusSneakCancelTasks = new ConcurrentHashMap<>();
    private final Set<UUID> mining3x3 = ConcurrentHashMap.newKeySet();
    private final Set<UUID> helmetEffectsApplied = ConcurrentHashMap.newKeySet();
    private final Set<UUID> furnaceBowEffectsApplied = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> lastInfiniteJumpTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastNetherStarUseTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSwordWaveTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSpearSonicTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastTridentLightningTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastTridentRiptideDashMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastTridentEquipBoltMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastAxeThrowTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastAxeSneakTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastAxeMegaJumpTimeMs = new ConcurrentHashMap<>();
    private final Set<UUID> axeMegaJumpShiftLock = ConcurrentHashMap.newKeySet();
    private final Set<UUID> axeMegaJumpAirborne = ConcurrentHashMap.newKeySet();
    private final Map<UUID, BukkitTask> axeMegaJumpStormTasks = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastBootsSlamTimeMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSpearLanceMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSpearGroundSlamMs = new ConcurrentHashMap<>();
    private final Map<UUID, Double> lastFallDistance = new ConcurrentHashMap<>();
    private final Set<UUID> spearEffectGuard = ConcurrentHashMap.newKeySet();
    private final Set<UUID> lifestealGuard = ConcurrentHashMap.newKeySet();
    private final Set<UUID> reflectingShieldDamage = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Set<UUID>> tridentFlightHitEntities = new ConcurrentHashMap<>();
    private final Map<UUID, ActiveAxeThrow> activeAxeThrows = new ConcurrentHashMap<>();
    private final Map<UUID, ActiveVerticalAxe> activeVerticalAxes = new ConcurrentHashMap<>();
    private final Map<UUID, Location> verticalAxeLocations = new ConcurrentHashMap<>();
    private final Set<UUID> axeWarpFallImmune = ConcurrentHashMap.newKeySet();
    private final Set<UUID> axeDashPendingRecall = ConcurrentHashMap.newKeySet();
    private final Map<UUID, BukkitTask> axeArriveWatchTasks = new ConcurrentHashMap<>();
    private final Set<UUID> bootAlwaysSlamFallImmune = ConcurrentHashMap.newKeySet();
    private final Set<UUID> netherStarBlastImmune = ConcurrentHashMap.newKeySet();
    private final Set<UUID> pendingAxeGroundSlam = ConcurrentHashMap.newKeySet();
    private final Set<UUID> pendingBootsGroundSlam = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Integer> lastYonduToggleTick = new ConcurrentHashMap<>();
    private final Map<UUID, ActiveYonduArrow> activeYonduArrows = new ConcurrentHashMap<>();
    private final Set<UUID> extraReviveArmed = ConcurrentHashMap.newKeySet();
    private final Map<UUID, UUID> extraRevivePromptTokens = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> extraReviveExpiryTasks = new ConcurrentHashMap<>();
    private final Set<UUID> extraReviveConfirming = ConcurrentHashMap.newKeySet();
    private final Map<UUID, UUID> shieldRepairPromptTokens = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> shieldRepairExpiryTasks = new ConcurrentHashMap<>();
    private final Set<UUID> shieldRepairConfirming = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> lastShieldRepairPromptTimeMs = new ConcurrentHashMap<>();
    private final Set<UUID> enderPearlShieldActive = ConcurrentHashMap.newKeySet();
    private final Set<UUID> nimbusActivePlayers = ConcurrentHashMap.newKeySet();
    private final Set<UUID> nimbusFallImmune = ConcurrentHashMap.newKeySet();
    private final Map<UUID, BukkitTask> nimbusTasks = new ConcurrentHashMap<>();
    private final Map<UUID, Float> nimbusPreviousFlySpeed = new ConcurrentHashMap<>();
    private final Set<UUID> empoweredNimbusPlayers = ConcurrentHashMap.newKeySet();
    private final Set<UUID> empoweredEnderShieldPlayers = ConcurrentHashMap.newKeySet();
    private final Set<UUID> verticalAxeEmbedded = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> verticalAxeEmbedTimeMs = new ConcurrentHashMap<>();
    private final Set<UUID> verticalAxeRecalling = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> lastSwordWaveMs = new ConcurrentHashMap<>();
    private final Map<UUID, ActiveWebSwing> activeWebSwings = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastWebShotMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastBowInstantFireMs = new ConcurrentHashMap<>();
    private final Set<UUID> webFallImmune = ConcurrentHashMap.newKeySet();
    private final Set<UUID> webShockwaveGuard = ConcurrentHashMap.newKeySet();
    private final Map<UUID, BukkitTask> activeTimeStopTasks = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastTimeStopUseMs = new ConcurrentHashMap<>();
    private final Map<UUID, Location> timeStopCenters = new ConcurrentHashMap<>();

    private record ActiveAxeThrow(ItemDisplay display, BukkitTask task, ItemStack snapshot, int slot) {}
    private record ActiveVerticalAxe(ItemStack item, int slot, ItemDisplay display, BukkitTask task) {}
    private record ActiveYonduArrow(ItemStack bow, int slot, ItemDisplay display, BukkitTask task) {}
    private record ActiveWebSwing(
            Location anchor,
            double ropeLength,
            int ticksLeft,
            boolean pulling,
            int stars,
            boolean transcended
    ) {}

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

    @Override
    public void onEnable() {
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
    }

    private boolean isFurnaceType(Material type) {
        return type == Material.FURNACE || type == Material.BLAST_FURNACE || type == Material.SMOKER;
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

    private boolean hasTenStarBow(Player player) {
        PlayerInventory inv = player.getInventory();
        ItemStack main = inv.getItemInMainHand();
        ItemStack off = inv.getItemInOffHand();
        return (main != null && main.getType() == Material.BOW && getStars(main) >= MAX_STARSSS)
                || (off != null && off.getType() == Material.BOW && getStars(off) >= MAX_STARSSS);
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

    private boolean isWebShooterItem(ItemStack item) {
        if (item == null || item.getType() != Material.COBWEB || !item.hasItemMeta()) return false;
        Byte tag = item.getItemMeta().getPersistentDataContainer().get(webShooterKey, PersistentDataType.BYTE);
        return tag != null && tag == (byte) 1;
    }

    private boolean isWebShooterEnhanced(ItemStack item) {
        return isWebShooterItem(item) && (getStars(item) > 0 || isTranscended(item));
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

    
    private ItemStack bowOrFallback(Player player, ItemStack handItem) {
        if (handItem != null && handItem.getType() == Material.BOW) return handItem;
        ItemStack main = player.getInventory().getItemInMainHand();
        return (main != null && main.getType() == Material.BOW) ? main : handItem;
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

    private boolean canUseHomingArrow(Player player, ItemStack bowOrArrow) {
        ItemStack bow = (bowOrArrow != null && bowOrArrow.getType() == Material.BOW)
                ? bowOrArrow
                : player.getInventory().getItemInMainHand();
        if (bow == null || bow.getType() != Material.BOW) return false;
        return getStars(bow) > 0 || isTranscended(bow);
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

    private void syncHelmetNightVision(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        int helmetStars = (helmet != null && helmet.getType().name().endsWith("_HELMET"))
                ? getStars(helmet) : 0;

        if (helmetStars >= MAX_STARSSS) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
            helmetEffectsApplied.add(player.getUniqueId());
        } else if (helmetEffectsApplied.remove(player.getUniqueId())) {
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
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

    private float getNimbusFlySpeed(Player player, UUID id, boolean empowered) {
        float baseSpeed = Math.max(0.05f, nimbusPreviousFlySpeed.getOrDefault(id, player.getFlySpeed()));
        float normalScaled = baseSpeed * 3.0f * 0.25f;
        float finalSpeed = empowered ? normalScaled * 2.0f : normalScaled;
        return Math.max(0.05f, Math.min(1.0f, finalSpeed));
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

    private int getTotemCharges(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        return item.getItemMeta().getPersistentDataContainer().getOrDefault(totemChargesKey, PersistentDataType.INTEGER, 0);
    }

    private void setTotemCharges(ItemStack item, int charges) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(totemChargesKey, PersistentDataType.INTEGER, Math.max(0, charges));
        item.setItemMeta(meta);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("플레이어만 사용할 수 있습니다.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <" + String.join("|", GIVE_ITEMS) + "> [개수] | /sf empower | /sf max | /sf setstar <0-10> | /sf transcend [설명] | /sf maxtranscend [설명] | /sf npc | /sf remove npc [반경|all] | /sf info");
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
            spawnStarforceTrader(player.getLocation());
            player.sendMessage(ChatColor.GREEN + "스타포스 대장장이 주민을 소환했습니다. (근두운 최상단 판매)");
            return true;
        }
        if (args[0].equalsIgnoreCase("shop")) {
            Location npcLoc = buildWoodenShop(player);
            spawnStarforceTrader(npcLoc);
            player.sendMessage(ChatColor.GREEN + "나무 스타포스 대장간 상점을 짓고 NPC와 작업 블록(모루·마법부여대·대장장이 작업대·용광로)을 배치했습니다! (반경 25블록 안전구역)");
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
            int removed = removeStarforceTraders(player, radius, all);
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

        player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <" + String.join("|", GIVE_ITEMS) + "> [개수] | /sf empower | /sf max | /sf setstar <0-10> | /sf transcend [설명] | /sf maxtranscend [설명] | /sf npc | /sf remove npc [반경|all] | /sf info");
        return true;
    }

    private String joinSignatureArgs(String[] args, int startIdx, String fallback) {
        if (args.length <= startIdx) return fallback;
        return String.join(" ", Arrays.copyOfRange(args, startIdx, args.length)).trim();
    }

    private String formatSignature(String playerName, String customSig) {
        return (customSig == null || customSig.isBlank()) ? playerName : customSig;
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

    private boolean hWindow(int w, int d) {
        if (Math.abs(w) == 7 && (d == -2 || d == -1 || d == 1 || d == 2)) return true;
        if (d == 5 && (Math.abs(w) == 3 || Math.abs(w) == 4)) return true;
        if (d == -5 && (Math.abs(w) == 4 || Math.abs(w) == 5)) return true;
        return false;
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

    private MerchantRecipe createRecipe(ItemStack result, ItemStack ingredient) {
        MerchantRecipe recipe = new MerchantRecipe(result, Integer.MAX_VALUE);
        recipe.setUses(0);
        recipe.setMaxUses(Integer.MAX_VALUE);
        recipe.setExperienceReward(false);
        recipe.addIngredient(ingredient);
        return recipe;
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

    private void stopAxeArriveWatcher(UUID playerId) {
        BukkitTask t = axeArriveWatchTasks.remove(playerId);
        if (t != null) t.cancel();
        axeDashPendingRecall.remove(playerId);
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

    @EventHandler(priority = EventPriority.HIGH)
    public void onWeaponSpecialHit(EntityDamageByEntityEvent event) {
        if (event.isCancelled()) return;

        if (event.getDamager() instanceof SpectralArrow && event.getEntity() instanceof LivingEntity target) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 200, 0, false, true, true));
        }

        if (event.getDamager() instanceof Trident trident) {
            Byte done = trident.getPersistentDataContainer().get(tridentHitKey, PersistentDataType.BYTE);
            if ((done == null || done != (byte) 1) && event.getEntity() instanceof LivingEntity target) {
                trident.getPersistentDataContainer().set(tridentHitKey, PersistentDataType.BYTE, (byte) 1);
                Player shooter = (trident.getShooter() instanceof Player p) ? p : null;
                triggerTridentLightningArea(shooter, target.getLocation());
            }
            return;
        }

        if (event.getEntity() instanceof Player defender && defender.isBlocking()) {
            UUID defId = defender.getUniqueId();
            if (!reflectingShieldDamage.contains(defId) && getEquippedTenStarShield(defender) != null) {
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

        if (!(event.getDamager() instanceof Player player)) return;

        ItemStack weapon = player.getInventory().getItemInMainHand();
        Material type = weapon.getType();
        String name = type.name();
        int stars = getStars(weapon);

        if (type == Material.COBWEB && event.getEntity() instanceof LivingEntity target) {
            double baseDmg = getWebMeleeDamage(weapon);
            event.setDamage(Math.max(event.getDamage(), baseDmg));
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, stars >= MAX_STARSSS ? 2 : 1, false, false, true));
            if (isTranscended(weapon)) {
                triggerWebShockwave(player, target.getLocation(), 3.5, 8.0);
            }
            return;
        }

        if (type == Material.TRIDENT && stars >= MAX_STARSSS) {
            if (event.getEntity() instanceof LivingEntity target) {
                triggerTridentLightningArea(player, target.getLocation());
            }
            return;
        }

        if (stars < MAX_STARSSS) return;

        if (name.endsWith("_SWORD")) {
            double finalDamage = event.getFinalDamage();
            if (finalDamage > 0.0) {
                Attribute maxHpAttr = attr("max_health");
                double maxHp = (maxHpAttr != null && player.getAttribute(maxHpAttr) != null)
                        ? Objects.requireNonNull(player.getAttribute(maxHpAttr)).getValue()
                        : 20.0;

                double ratio = isTranscended(weapon) ? SWORD_TRANSCEND_LIFESTEAL_RATIO : SWORD_LIFESTEAL_RATIO;
                if (!lifestealGuard.contains(player.getUniqueId()) && player.getHealth() < maxHp) {
                    lifestealGuard.add(player.getUniqueId());
                    try {
                        double heal = finalDamage * ratio;
                        player.setHealth(Math.min(maxHp, player.getHealth() + heal));
                        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.5, 0), 2, 0.3, 0.2, 0.3, 0.01);
                    } finally {
                        lifestealGuard.remove(player.getUniqueId());
                    }
                }
                if (isTranscended(weapon) && canUseSwordWave(player)) {
                    launchTranscendCrescentBarrage(player);
                }
            }
            return;
        }

        if (isPlainSpear(type)) {
            triggerWardenSonicBoom(player, event.getEntity().getLocation());
        }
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

    private boolean isPlainSpear(Material type) {
        String name = type.name();
        return name.endsWith("_SPEAR") || name.equals("SPEAR");
    }

    private boolean isSpear(Material type) {
        return type == Material.TRIDENT || isPlainSpear(type);
    }

    private boolean hasMaxStarLeggings(Player player) {
        ItemStack leggings = player.getInventory().getLeggings();
        return leggings != null
                && leggings.getType().name().endsWith("_LEGGINGS")
                && getStars(leggings) >= MAX_STARSSS;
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

    @EventHandler(ignoreCancelled = true)
    public void onShieldDamage(PlayerItemDamageEvent event) {
        if (event.getItem().getType() != Material.SHIELD) return;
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
                lore.add(ChatColor.AQUA + "클릭하여 강화를 시도합니다.");
            }
            meta.setLore(lore);
            btn.setItemMeta(meta);
        }
        gui.setItem(22, btn);

        player.openInventory(gui);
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

    private int getStars(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        return item.getItemMeta().getPersistentDataContainer().getOrDefault(starKey, PersistentDataType.INTEGER, 0);
    }

    private boolean isTranscended(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Byte val = item.getItemMeta().getPersistentDataContainer().get(transcendKey, PersistentDataType.BYTE);
        return val != null && val == (byte) 1;
    }

    private void setTranscended(ItemStack item, boolean value) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(transcendKey, PersistentDataType.BYTE, (byte) (value ? 1 : 0));
        item.setItemMeta(meta);
    }

    private String getTranscendSignature(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(transcendSigKey, PersistentDataType.STRING);
    }

    private void setTranscendSignature(ItemStack item, String signature) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(transcendSigKey, PersistentDataType.STRING, signature);
        item.setItemMeta(meta);
    }

    private ItemStack getEquippedTenStarShield(Player player) {
        PlayerInventory inv = player.getInventory();
        ItemStack main = inv.getItemInMainHand();
        if (main.getType() == Material.SHIELD && getStars(main) >= MAX_STARSSS) return main;
        ItemStack off = inv.getItemInOffHand();
        if (off.getType() == Material.SHIELD && getStars(off) >= MAX_STARSSS) return off;
        return null;
    }

    private void clearShieldCooldownIfMax(Player player) {
        if (getEquippedTenStarShield(player) != null) {
            try {
                player.setCooldown(Material.SHIELD, 0);
            } catch (Throwable ignored) {}
        }
    }

    private int getEnchantLines(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 1;
        ItemMeta meta = item.getItemMeta();
        int savedLines = meta.getPersistentDataContainer().getOrDefault(enchantLinesKey, PersistentDataType.INTEGER, 1);
        int currentEnchants = meta.getEnchants().size();
        return Math.min(MAX_ENCHANT_LINES, Math.max(1, Math.max(savedLines, currentEnchants)));
    }

    
    private double getMaxHealthSafe(Player player) {
        Attribute maxHpAttr = attr("max_health");
        if (maxHpAttr == null) return 20.0;
        AttributeInstance inst = player.getAttribute(maxHpAttr);
        return inst != null ? inst.getValue() : 20.0;
    }

    private Attribute attr(String key) {
        return Registry.ATTRIBUTE.get(NamespacedKey.minecraft(key));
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

    private void addBonus(ItemMeta meta, String attrKey, double value, AttributeModifier.Operation op, EquipmentSlotGroup slot, int stars) {
        Attribute attribute = attr(attrKey);
        if (attribute == null) return;
        NamespacedKey slotKey = new NamespacedKey(this, "starforce_" + slot.toString().toLowerCase() + "_" + attrKey);
        removeOurModifier(meta, attribute, slotKey);
        if (stars > 0) {
            meta.addAttributeModifier(attribute, new AttributeModifier(slotKey, value, op, slot));
        }
    }

    private void refreshLore(ItemStack item) {
        setStarsAndStats(item, getStars(item));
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
            addBonus(meta, "attack_speed", stars * 0.20, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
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

    private List<Enchantment> getEnchantPool(ItemStack item) {
        List<Enchantment> pool = new ArrayList<>();
        for (Enchantment ench : Registry.ENCHANTMENT) {
            if (INCLUDE_CURSED_ENCHANTS || !ench.isCursed()) {
                pool.add(ench);
            }
        }
        return pool;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!command.getName().equalsIgnoreCase("sf")) return Collections.emptyList();
        if (args.length == 1) {
            return filterPrefix(List.of("give", "empower", "max", "setstar", "transcend", "maxtranscend", "npc", "shop", "remove", "info", "revive", "repairshield", "meteor", "nimbus", "cloud", "guide"), args[0]);
        }
        if (args.length == 2) {
            return switch (args[0].toLowerCase(Locale.ROOT)) {
                case "give" -> filterPrefix(GIVE_ITEMS, args[1]);
                case "setstar" -> filterPrefix(List.of("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10"), args[1]);
                case "remove" -> filterPrefix(List.of("npc"), args[1]);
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

    private List<String> filterPrefix(List<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String opt : options) {
            if (opt.toLowerCase(Locale.ROOT).startsWith(lower)) result.add(opt);
        }
        return result;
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

    private boolean isNimbusCloudItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Byte tag = item.getItemMeta().getPersistentDataContainer().get(nimbusItemKey, PersistentDataType.BYTE);
        return tag != null && tag == (byte) 1;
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

    private boolean isMagicBookItem(ItemStack item) {
        if (item == null || item.getType() != Material.ENCHANTED_BOOK || !item.hasItemMeta()) return false;
        Byte tag = item.getItemMeta().getPersistentDataContainer().get(magicBookKey, PersistentDataType.BYTE);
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

    private void tryDropMagicBookFromStone(Block block) {
        if (block == null || !isStoneType(block.getType())) return;
        if (ThreadLocalRandom.current().nextDouble() < 0.00001) {
            World world = block.getWorld();
            world.dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), createMagicBookItem(1));
            world.playSound(block.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.4f);
        }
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
                            + "§0• 검: 흡혈 20%(초월 30%) + 24° 초승달 검기\n"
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

    private boolean isChorusFruitItem(ItemStack item) {
        if (item == null || item.getType() != Material.CHORUS_FRUIT || !item.hasItemMeta()) return false;
        Byte tag = item.getItemMeta().getPersistentDataContainer().get(chorusItemKey, PersistentDataType.BYTE);
        return tag != null && tag == (byte) 1;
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

    @EventHandler
    public void onChorusConsume(PlayerItemConsumeEvent event) {
        if (isChorusFruitItem(event.getItem())) {
            event.setCancelled(true);
        }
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
                    ChatColor.GRAY + "각성 마법서로 각성해야 사용 가능",
                    ChatColor.GRAY + "1회용 · 반경 30블록 · 10초 무딜 정지",
                    ChatColor.GRAY + "시전자 외 이동/투사체/낙하/대시 차단",
                    ChatColor.DARK_GRAY + "쿨타임 5분 · 중첩 방지"
            ));
            meta.getPersistentDataContainer().set(specialItemKey, PersistentDataType.STRING, "timestop");
            item.setItemMeta(meta);
        }
        return item;
    }

    private boolean isTimeStopItem(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return false;
        String special = item.getItemMeta().getPersistentDataContainer().get(specialItemKey, PersistentDataType.STRING);
        return "timestop".equals(special);
    }

    private void activateTimeStop(Player caster, ItemStack item) {
        UUID casterId = caster.getUniqueId();
        if (!isConsumableEmpowered(item)) {
            caster.sendMessage(ChatColor.RED + "[타임스톱] 각성 마법서로 각성된 상태에서만 사용할 수 있습니다.");
            return;
        }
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

    private void stopTimeStop(UUID casterId, boolean playEndEffect) {
        BukkitTask task = activeTimeStopTasks.remove(casterId);
        if (task != null) task.cancel();
        Location center = timeStopCenters.remove(casterId);
        Player caster = Bukkit.getPlayer(casterId);
        if (playEndEffect && caster != null && caster.isOnline() && center != null && center.getWorld() != null) {
            center.getWorld().playSound(center, Sound.BLOCK_BEACON_DEACTIVATE, 1.6f, 0.9f);
            center.getWorld().spawnParticle(Particle.PORTAL, center.clone().add(0, 1.0, 0), 50, 2.0, 1.0, 2.0, 0.15);
            caster.sendMessage(ChatColor.GRAY + "[타임스톱] 시간이 다시 흐릅니다.");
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

    private String getThrowableType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(throwableTypeKey, PersistentDataType.STRING);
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

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        stopTimeStop(event.getEntity().getUniqueId(), false);
    }



    private ItemStack cloneWithAmount(ItemStack src, int amount) {
        ItemStack copy = src.clone();
        copy.setAmount(amount);
        return copy;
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
            return tag != null && tag == (byte) 1;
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
}
