package com.example.starforce;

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
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLevelChangeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class StarforcePlugin extends JavaPlugin implements CommandExecutor, Listener {

    private static final int MAX_STARS = 10;
    private static final int MAX_ENCHANT_LINES = 5;
    private static final double LINE_EXPAND_CHANCE = 0.25;
    private static final boolean INCLUDE_CURSED_ENCHANTS = false;
    private static final double SWORD_LIFESTEAL_RATIO = 0.35;

    // 창(7.0 반경 / 40 피해) & 삼지창(7.5 반경 / 30 번개 / 28 궤적 감전)
    private static final double SPEAR_SONIC_RADIUS = 7.0;
    private static final double SPEAR_SONIC_DAMAGE = 40.0;
    private static final double TRIDENT_LIGHTNING_DAMAGE = 30.0;
    private static final double TRIDENT_LIGHTNING_RADIUS = 7.5;
    private static final double TRIDENT_FLIGHT_RADIUS = 1.8;
    private static final double TRIDENT_FLIGHT_DAMAGE = 28.0;
    private static final double SPEAR_SUCCESS_MULTIPLIER = 1.0;
    private static final long SPEAR_RIGHT_CLICK_COOLDOWN_MS = 750L;
    private static final long TRIDENT_RIGHT_CLICK_COOLDOWN_MS = 750L;
    private static final double RANGED_SKILL_RAY_DISTANCE = 112.0;
    private static final double RANGED_SKILL_DEFAULT_DISTANCE = 36.0;

    // 도끼 10강 토르식 부메랑 + 화염 + 착탄 폭발 + 박힘 후 복귀
    private static final long AXE_BOOMERANG_COOLDOWN_MS = 1300L;
    private static final double AXE_BOOMERANG_RANGE = 28.0;
    private static final double AXE_BOOMERANG_HIT_DAMAGE = 38.0;
    private static final double AXE_IMPACT_RADIUS = 6.0;
    private static final double AXE_IMPACT_DAMAGE = 45.0;
    private static final float AXE_EXPLOSION_POWER = 3.6f;
    private static final int AXE_EMBED_TICKS = 5;

    // 욘두식 발광화살 10강
    private static final double YONDU_ARROW_SPEED = 1.65;
    private static final double YONDU_ARROW_DAMAGE = 14.0;
    private static final long YONDU_HIT_COOLDOWN_MS = 220L;
    private static final long YONDU_LAUNCH_COOLDOWN_MS = 450L;
    private static final int YONDU_MAX_TICKS = 220;

    // 낚싯대 10강 그래플 & 회수 소용돌이
    private static final double ROD_VORTEX_RADIUS = 5.0;
    private static final double ROD_VORTEX_DAMAGE = 18.0;

    // 신발 10강 5칸 이상 착지 충격파 (낙하 거리 비례 피해)
    private static final double BOOTS_SLAM_MIN_FALL = 5.0;
    private static final double BOOTS_SLAM_RADIUS = 5.5;
    private static final double BOOTS_SLAM_BASE_DAMAGE = 20.0;
    private static final double BOOTS_SLAM_DAMAGE_PER_BLOCK = 1.8;
    private static final double BOOTS_SLAM_MAX_DAMAGE = 80.0;
    private static final long BOOTS_SLAM_COOLDOWN_MS = 350L;

    // 활 & 폭발 밸런스 상수
    private static final double BOW_DAMAGE_PER_STAR = 3.0;
    private static final double BOW_MIN_BASE_DAMAGE = 6.0;
    private static final float BOW_EXPLOSION_POWER = 3.8f;
    private static final double BOW_EXPLOSION_RADIUS = 5.5;
    private static final double BOW_EXPLOSION_EXTRA_DAMAGE = 9.0;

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

    private NamespacedKey starKey;
    private NamespacedKey enchantLinesKey;
    private NamespacedKey totemChargesKey;
    private NamespacedKey scrollTypeKey;
    private NamespacedKey explosiveArrowKey;
    private NamespacedKey tridentHitKey;

    private final Set<UUID> leggingsDoubleJumpReady = new HashSet<>();
    private final Set<UUID> axeCreativeFlightUsers = new HashSet<>();
    private final Set<UUID> mining3x3 = new HashSet<>();
    private final Set<UUID> helmetEffectsApplied = new HashSet<>();
    private final Map<UUID, Long> lastSpearSonicTimeMs = new HashMap<>();
    private final Map<UUID, Long> lastTridentLightningTimeMs = new HashMap<>();
    private final Map<UUID, Long> lastAxeThrowTimeMs = new HashMap<>();
    private final Map<UUID, Long> lastYonduLaunchTimeMs = new HashMap<>();
    private final Map<UUID, Long> lastBootsSlamTimeMs = new HashMap<>();
    private final Map<UUID, Double> accumulatedFallDistance = new HashMap<>();
    private final Set<UUID> spearEffectGuard = new HashSet<>();
    private final Map<UUID, Set<UUID>> tridentFlightHitEntities = new HashMap<>();
    private final Map<UUID, ActiveAxeThrow> activeAxeThrows = new HashMap<>();
    private final Map<UUID, ActiveYonduArrow> activeYonduArrows = new HashMap<>();

    private record ActiveAxeThrow(ItemDisplay display, BukkitTask task, ItemStack snapshot, int slot) {}
    private record ActiveYonduArrow(ItemDisplay display, BukkitTask task, ItemStack snapshot, int slot) {}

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
        this.enchantLinesKey = new NamespacedKey(this, "enchant_lines");
        this.totemChargesKey = new NamespacedKey(this, "totem_revive_charges");
        this.scrollTypeKey = new NamespacedKey(this, "scroll_type");
        this.explosiveArrowKey = new NamespacedKey(this, "explosive_arrow");
        this.tridentHitKey = new NamespacedKey(this, "trident_lightning_done");

        Objects.requireNonNull(getCommand("sf")).setExecutor(this);
        Bukkit.getPluginManager().registerEvents(this, this);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (World world : Bukkit.getWorlds()) {
                for (Trident trident : world.getEntitiesByClass(Trident.class)) {
                    if (trident.isDead() || trident.isOnGround()) continue;
                    if (trident.getVelocity().lengthSquared() < 0.04) continue;

                    Location loc = trident.getLocation();
                    world.spawnParticle(Particle.ELECTRIC_SPARK, loc, 8, 0.28, 0.28, 0.28, 0.05);

                    Player shooter = (trident.getShooter() instanceof Player p) ? p : null;
                    Set<UUID> hitSet = tridentFlightHitEntities.computeIfAbsent(trident.getUniqueId(), k -> new HashSet<>());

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
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.isDead()) continue;
                applyConstantHelmetEffects(player);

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

                syncJumpFlightPermission(player);
            }
        }, 20L, 20L);
    }

    @Override
    public void onDisable() {
        for (UUID id : new ArrayList<>(activeAxeThrows.keySet())) {
            recallAxeThrow(id, false);
        }
        for (UUID id : new ArrayList<>(activeYonduArrows.keySet())) {
            recallYonduArrow(id, false);
        }
    }

    private void applyConstantHelmetEffects(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        int helmetStars = (helmet != null && helmet.getType().name().endsWith("_HELMET"))
                ? getStars(helmet) : 0;

        if (helmetStars >= MAX_STARS) {
            for (PotionEffectType badEffect : HELMET_BAD_EFFECTS) {
                if (badEffect != null && player.hasPotionEffect(badEffect)) {
                    player.removePotionEffect(badEffect);
                }
            }
            player.setRemainingAir(player.getMaximumAir());
            player.setFireTicks(0);
            player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, PotionEffect.INFINITE_DURATION, 0, false, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
            helmetEffectsApplied.add(player.getUniqueId());
        } else if (helmetEffectsApplied.remove(player.getUniqueId())) {
            player.removePotionEffect(PotionEffectType.WATER_BREATHING);
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
            player.removePotionEffect(PotionEffectType.SATURATION);
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        applyConstantHelmetEffects(player);
        syncJumpFlightPermission(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onTotemResurrect(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        PlayerInventory inv = player.getInventory();
        ItemStack mainHand = inv.getItemInMainHand();
        ItemStack offHand = inv.getItemInOffHand();

        boolean mainIsMaxTotem = mainHand.getType() == Material.TOTEM_OF_UNDYING && getStars(mainHand) >= MAX_STARS;
        boolean offIsMaxTotem = offHand.getType() == Material.TOTEM_OF_UNDYING && getStars(offHand) >= MAX_STARS;
        if (!mainIsMaxTotem && !offIsMaxTotem) return;

        EquipmentSlot targetSlot = offIsMaxTotem ? EquipmentSlot.OFF_HAND : EquipmentSlot.HAND;
        ItemStack totem = offIsMaxTotem ? offHand : mainHand;
        int charges = getTotemCharges(totem);
        if (charges <= 0) return;

        event.setCancelled(false);
        ItemStack snapshot = totem.clone();
        snapshot.setAmount(1);
        setTotemCharges(snapshot, charges - 1);
        refreshLore(snapshot);

        Bukkit.getScheduler().runTask(this, () -> {
            if (!player.isOnline()) return;
            if (targetSlot == EquipmentSlot.OFF_HAND) {
                inv.setItemInOffHand(snapshot);
            } else {
                inv.setItemInMainHand(snapshot);
            }
            player.sendMessage(ChatColor.GOLD + "[불토 10★] 부활 스택 1회 차감! (남은 횟수: " + (charges - 1) + "회)");
        });
    }

    @EventHandler
    public void onPlayerLevelUp(PlayerLevelChangeEvent event) {
        if (event.getNewLevel() <= event.getOldLevel()) return;

        Player player = event.getPlayer();
        PlayerInventory inv = player.getInventory();
        ItemStack mainHand = inv.getItemInMainHand();
        ItemStack offHand = inv.getItemInOffHand();

        boolean stackedAny = false;
        if (mainHand.getType() == Material.TOTEM_OF_UNDYING && getStars(mainHand) >= MAX_STARS) {
            setTotemCharges(mainHand, getTotemCharges(mainHand) + 1);
            refreshLore(mainHand);
            stackedAny = true;
        }
        if (offHand.getType() == Material.TOTEM_OF_UNDYING && getStars(offHand) >= MAX_STARS) {
            setTotemCharges(offHand, getTotemCharges(offHand) + 1);
            refreshLore(offHand);
            stackedAny = true;
        }
        if (stackedAny) {
            player.sendMessage(ChatColor.GOLD + "[불토 10★] 레벨업으로 부활 횟수가 +1 적립되었습니다!");
        }

        boolean hasMaxShield = (mainHand.getType() == Material.SHIELD && getStars(mainHand) >= MAX_STARS)
                || (offHand.getType() == Material.SHIELD && getStars(offHand) >= MAX_STARS);
        if (!hasMaxShield) return;

        boolean repairedAny = false;
        for (ItemStack item : inv.getContents()) {
            if (repairItem(item)) repairedAny = true;
        }
        for (ItemStack armor : inv.getArmorContents()) {
            if (repairItem(armor)) repairedAny = true;
        }
        if (repairItem(mainHand)) repairedAny = true;
        if (repairItem(offHand)) repairedAny = true;

        if (repairedAny) {
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8f, 1.4f);
            player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1.0, 0), 12, 0.4, 0.5, 0.4, 0.05);
            player.sendMessage(ChatColor.AQUA + "[방패 10★] 레벨업 효과로 모든 아이템의 내구도가 완전히 복구되었습니다!");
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

    private boolean repairItem(ItemStack item) {
        if (item == null || item.getType().isAir()) return false;
        ItemMeta meta = item.getItemMeta();
        if (!(meta instanceof Damageable damageable)) return false;
        if (damageable.getDamage() <= 0) return false;
        damageable.setDamage(0);
        item.setItemMeta(meta);
        return true;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("플레이어만 사용할 수 있습니다.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <enchant|enhance> [개수] | /sf max | /sf setstar <0-10> | /sf info");
            return true;
        }

        if (args[0].equalsIgnoreCase("info")) {
            ItemStack item = player.getInventory().getItemInMainHand();
            int stars = getStars(item);
            int lines = getEnchantLines(item);
            player.sendMessage(ChatColor.AQUA + "현재 스타포스: " + "★".repeat(stars) + "☆".repeat(MAX_STARS - stars) + " (" + stars + "/" + MAX_STARS + ")");
            player.sendMessage(ChatColor.LIGHT_PURPLE + "현재 인챈트 줄 수: " + lines + "줄 / 최대 " + MAX_ENCHANT_LINES + "줄");
            if (item.getType() == Material.TOTEM_OF_UNDYING) {
                player.sendMessage(ChatColor.GOLD + "부활 스택: " + getTotemCharges(item) + "회");
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("max")) {
            ItemStack item = player.getInventory().getItemInMainHand();
            if (!isTargetEquipment(item.getType())) {
                player.sendMessage(ChatColor.RED + "손에 강화 가능한 장비를 들어주세요.");
                return true;
            }
            setStarsAndStats(item, MAX_STARS);
            applyConstantHelmetEffects(player);
            syncJumpFlightPermission(player);
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.2f);
            player.sendMessage(ChatColor.GOLD + "손에 든 장비가 " + MAX_STARS + "★로 설정되었습니다!");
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
            targetStars = Math.max(0, Math.min(MAX_STARS, targetStars));
            setStarsAndStats(item, targetStars);
            applyConstantHelmetEffects(player);
            syncJumpFlightPermission(player);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);
            player.sendMessage(ChatColor.GOLD + "스타포스가 " + targetStars + "★로 설정되었습니다!");
            return true;
        }

        if (args[0].equalsIgnoreCase("give") && args.length >= 2) {
            int amount = 1;
            if (args.length >= 3) {
                try {
                    amount = Math.max(1, Integer.parseInt(args[2]));
                } catch (NumberFormatException ignored) {}
            }

            if (args[1].equalsIgnoreCase("enchant")) {
                player.getInventory().addItem(createScroll("enchant", ChatColor.LIGHT_PURPLE + "마법부여 주문서", "마법부여대를 우클릭해 옵션 재설정", amount));
                player.sendMessage(ChatColor.LIGHT_PURPLE + "마법부여 주문서 " + amount + "장을 지급했습니다.");
            } else if (args[1].equalsIgnoreCase("enhance")) {
                player.getInventory().addItem(createScroll("enhance", ChatColor.GOLD + "강화 주문서", "인챈트된 장비로 모루를 우클릭해 스타포스 강화", amount));
                player.sendMessage(ChatColor.GOLD + "강화 주문서 " + amount + "장을 지급했습니다.");
            } else {
                player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <enchant|enhance> [개수]");
            }
            return true;
        }

        player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <enchant|enhance> [개수] | /sf max | /sf setstar <0-10> | /sf info");
        return true;
    }

    @EventHandler
    public void onFish(PlayerFishEvent event) {
        Player player = event.getPlayer();
        ItemStack rod = player.getInventory().getItemInMainHand();
        if (rod.getType() != Material.FISHING_ROD) {
            rod = player.getInventory().getItemInOffHand();
        }
        if (rod.getType() != Material.FISHING_ROD) return;

        int stars = getStars(rod);
        if (stars <= 0) return;

        FishHook hook = event.getHook();
        if (event.getState() == PlayerFishEvent.State.FISHING) {
            int ticks = Math.max(20, 200 - stars * 16);
            hook.setWaitTime(ticks / 2, ticks);
        }

        if (stars < MAX_STARS) return;

        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH && event.getCaught() != null) {
            player.giveExp(stars * 12);
            if (ThreadLocalRandom.current().nextDouble() < 0.35) {
                player.getWorld().dropItemNaturally(player.getLocation(), new ItemStack(Material.DIAMOND, 1));
                player.sendMessage(ChatColor.AQUA + "[낚싯대 10★] 행운의 보물 낚시 발동!");
            }
        }

        if (event.getState() == PlayerFishEvent.State.REEL_IN || event.getState() == PlayerFishEvent.State.IN_GROUND || event.getState() == PlayerFishEvent.State.CAUGHT_ENTITY) {
            Location hookLoc = hook.getLocation();
            if (event.getState() == PlayerFishEvent.State.IN_GROUND) {
                Vector pull = hookLoc.toVector().subtract(player.getLocation().toVector());
                if (pull.lengthSquared() > 0.1) {
                    player.setVelocity(pull.normalize().multiply(1.55).setY(0.65));
                }
            } else if (event.getCaught() instanceof LivingEntity target && !target.getUniqueId().equals(player.getUniqueId())) {
                Vector pull = player.getLocation().toVector().subtract(target.getLocation().toVector());
                if (pull.lengthSquared() > 0.1) {
                    target.setVelocity(pull.normalize().multiply(1.45).setY(0.45));
                }
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 2, false, false, true));
                target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 40, 1, false, false, true));
            }

            World world = hookLoc.getWorld();
            if (world != null) {
                world.spawnParticle(Particle.SPLASH, hookLoc, 35, 1.4, 0.5, 1.4, 0.15);
                world.playSound(hookLoc, Sound.ENTITY_FISHING_BOBBER_SPLASH, 1.0f, 0.8f);
                for (Entity e : world.getNearbyEntities(hookLoc, ROD_VORTEX_RADIUS, ROD_VORTEX_RADIUS, ROD_VORTEX_RADIUS)) {
                    if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(player.getUniqueId())) continue;
                    Vector toCenter = hookLoc.toVector().subtract(target.getLocation().toVector());
                    if (toCenter.lengthSquared() > 0.01) {
                        target.setVelocity(toCenter.normalize().multiply(0.9).setY(0.3));
                    }
                    target.damage(ROD_VORTEX_DAMAGE, player);
                }
            }
        }
    }

    private void launchAxeBoomerang(Player player, ItemStack axe, int slot) {
        ItemStack snapshot = axe.clone();
        snapshot.setAmount(1);
        player.getInventory().setItem(slot, new ItemStack(Material.AIR));

        Location start = player.getEyeLocation().clone().add(player.getLocation().getDirection().multiply(0.9));
        Vector initialDir = player.getLocation().getDirection().normalize();
        World world = start.getWorld();
        if (world == null) {
            returnItemToSlotOrInventory(player, slot, snapshot);
            return;
        }

        ItemDisplay display = world.spawn(start, ItemDisplay.class, d -> {
            d.setItemStack(snapshot);
            d.setTransformation(new Transformation(
                    new Vector3f(0, 0, 0),
                    new AxisAngle4f(0, 0, 1, 0),
                    new Vector3f(1.35f, 1.35f, 1.35f),
                    new AxisAngle4f(0, 0, 1, 0)
            ));
            d.setInterpolationDuration(1);
        });

        final UUID playerId = player.getUniqueId();
        final Set<UUID> hitOut = new HashSet<>();
        final Set<UUID> hitBack = new HashSet<>();

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            int tick = 0;
            int embedWait = 0;
            boolean returning = false;
            boolean exploded = false;
            Vector moveDir = initialDir.clone();

            @Override
            public void run() {
                Player owner = Bukkit.getPlayer(playerId);
                if (owner == null || owner.isDead() || !owner.isOnline() || display.isDead()) {
                    recallAxeThrow(playerId, true);
                    return;
                }

                tick++;
                Location cur = display.getLocation();

                Vector axisVec = moveDir.clone().crossProduct(new Vector(0, 1, 0));
                if (axisVec.lengthSquared() < 1e-4) {
                    axisVec = new Vector(1, 0, 0);
                } else {
                    axisVec.normalize();
                }
                float angle = tick * 0.85f;
                display.setTransformation(new Transformation(
                        new Vector3f(0, 0, 0),
                        new AxisAngle4f(angle, (float) axisVec.getX(), (float) axisVec.getY(), (float) axisVec.getZ()),
                        new Vector3f(1.35f, 1.35f, 1.35f),
                        new AxisAngle4f(0, 0, 1, 0)
                ));

                cur.getWorld().spawnParticle(Particle.FLAME, cur, 10, 0.35, 0.35, 0.35, 0.05);

                if (embedWait > 0) {
                    embedWait--;
                    cur.getWorld().spawnParticle(Particle.CRIT, cur, 6, 0.3, 0.3, 0.3, 0.08);
                    if (embedWait == 0) {
                        returning = true;
                        owner.playSound(owner.getLocation(), Sound.ITEM_TRIDENT_RETURN, 1.0f, 1.15f);
                    }
                    return;
                }

                if (!returning) {
                    Location next = cur.clone().add(moveDir.clone().multiply(1.55));
                    Block block = next.getBlock();
                    boolean hitBlock = !block.isPassable();
                    double traveled = next.distance(start);

                    if (hitBlock && !exploded) {
                        exploded = true;
                        triggerAxeImpactExplosion(owner, cur);
                        embedWait = AXE_EMBED_TICKS;
                        return;
                    } else if (traveled >= AXE_BOOMERANG_RANGE || tick > 36) {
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
                    Location returnTarget = owner.getEyeLocation().clone().subtract(0, 0.25, 0);
                    Vector toOwner = returnTarget.toVector().subtract(cur.toVector());
                    if (toOwner.length() <= 2.0 || tick > 110) {
                        recallAxeThrow(playerId, true);
                        return;
                    }
                    moveDir = toOwner.normalize();
                    Location next = cur.clone().add(moveDir.clone().multiply(1.9));
                    display.teleport(next);

                    for (Entity e : cur.getWorld().getNearbyEntities(cur, 1.9, 1.9, 1.9)) {
                        if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(playerId)) continue;
                        if (!hitBack.add(target.getUniqueId())) continue;
                        target.setFireTicks(60);
                        target.damage(AXE_BOOMERANG_HIT_DAMAGE * 0.85, owner);
                    }
                }
            }
        }, 1L, 1L);

        activeAxeThrows.put(playerId, new ActiveAxeThrow(display, task, snapshot, slot));
    }

    private void triggerAxeImpactExplosion(Player owner, Location loc) {
        World world = loc.getWorld();
        if (world == null) return;
        world.createExplosion(loc, AXE_EXPLOSION_POWER, false, false, owner);
        world.spawnParticle(Particle.EXPLOSION_EMITTER, loc, 2, 0.4, 0.4, 0.4, 0.05);
        world.spawnParticle(Particle.FLAME, loc, 50, 2.4, 0.9, 2.4, 0.14);
        world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.15f, 0.85f);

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

    private void recallAxeThrow(UUID playerId, boolean returnToInventory) {
        ActiveAxeThrow active = activeAxeThrows.remove(playerId);
        if (active == null) return;
        active.task().cancel();
        if (!active.display().isDead()) active.display().remove();
        if (!returnToInventory) return;

        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline() || player.isDead()) return;

        returnItemToSlotOrInventory(player, active.slot(), active.snapshot());
    }

    private boolean consumeOneSpectralArrow(Player player) {
        PlayerInventory inv = player.getInventory();
        ItemStack off = inv.getItemInOffHand();
        if (off.getType() == Material.SPECTRAL_ARROW && off.getAmount() > 0) {
            off.setAmount(off.getAmount() - 1);
            return true;
        }
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            if (item != null && item.getType() == Material.SPECTRAL_ARROW && item.getAmount() > 0) {
                item.setAmount(item.getAmount() - 1);
                return true;
            }
        }
        return false;
    }

    private void launchYonduSpectralArrow(Player player, ItemStack bow, int slot) {
        recallYonduArrow(player.getUniqueId(), true);

        ItemStack snapshot = bow.clone();
        snapshot.setAmount(1);
        player.getInventory().setItem(slot, new ItemStack(Material.AIR));

        ItemStack arrowDisplayItem = new ItemStack(Material.SPECTRAL_ARROW);
        Location start = player.getEyeLocation().clone().add(player.getLocation().getDirection().multiply(1.0));
        World world = start.getWorld();
        if (world == null) {
            returnItemToSlotOrInventory(player, slot, snapshot);
            return;
        }

        ItemDisplay display = world.spawn(start, ItemDisplay.class, d -> {
            d.setItemStack(arrowDisplayItem);
            d.setTransformation(new Transformation(
                    new Vector3f(0, 0, 0),
                    new AxisAngle4f(0, 0, 1, 0),
                    new Vector3f(1.4f, 1.4f, 1.4f),
                    new AxisAngle4f(0, 0, 1, 0)
            ));
            d.setInterpolationDuration(1);
        });

        final UUID playerId = player.getUniqueId();
        final Map<UUID, Long> hitCooldowns = new HashMap<>();

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            int tick = 0;

            @Override
            public void run() {
                Player owner = Bukkit.getPlayer(playerId);
                if (owner == null || owner.isDead() || !owner.isOnline() || display.isDead()) {
                    recallYonduArrow(playerId, true);
                    return;
                }

                tick++;
                if (tick > YONDU_MAX_TICKS) {
                    recallYonduArrow(playerId, true);
                    return;
                }

                Location eye = owner.getEyeLocation();
                Vector look = eye.getDirection().normalize();

                LivingEntity aimTarget = null;
                double bestScore = Double.MAX_VALUE;
                for (Entity e : owner.getWorld().getNearbyEntities(eye, 36.0, 36.0, 36.0)) {
                    if (!(e instanceof LivingEntity le) || le.getUniqueId().equals(playerId)) continue;
                    Vector toEntity = le.getLocation().add(0, le.getHeight() * 0.5, 0).toVector().subtract(eye.toVector());
                    double dist = toEntity.length();
                    if (dist < 0.5) continue;
                    double angle = look.angle(toEntity.normalize());
                    if (angle < Math.toRadians(22.0)) {
                        double score = angle * 40.0 + dist * 0.25;
                        if (score < bestScore) {
                            bestScore = score;
                            aimTarget = le;
                        }
                    }
                }

                Location goal = (aimTarget != null)
                        ? aimTarget.getLocation().add(0, aimTarget.getHeight() * 0.55, 0)
                        : eye.clone().add(look.clone().multiply(12.0));

                Location cur = display.getLocation();
                Vector toGoal = goal.toVector().subtract(cur.toVector());
                Vector dir = (toGoal.lengthSquared() > 1e-4) ? toGoal.normalize() : look;

                Location next = cur.clone().add(dir.multiply(YONDU_ARROW_SPEED));
                Location oriented = next.clone();
                oriented.setDirection(dir);
                display.teleport(oriented);

                cur.getWorld().spawnParticle(Particle.END_ROD, cur, 3, 0.08, 0.08, 0.08, 0.01);
                cur.getWorld().spawnParticle(Particle.GLOW, cur, 2, 0.05, 0.05, 0.05, 0.0);

                long now = System.currentTimeMillis();
                for (Entity e : next.getWorld().getNearbyEntities(next, 1.5, 1.5, 1.5)) {
                    if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(playerId)) continue;
                    long lastHit = hitCooldowns.getOrDefault(target.getUniqueId(), 0L);
                    if (now - lastHit < YONDU_HIT_COOLDOWN_MS) continue;
                    hitCooldowns.put(target.getUniqueId(), now);

                    target.damage(YONDU_ARROW_DAMAGE, owner);
                    target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 80, 0, false, false, false));
                    next.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1.0, 0), 8, 0.3, 0.3, 0.3, 0.1);
                    next.getWorld().playSound(next, Sound.ENTITY_ARROW_HIT_PLAYER, 0.7f, 1.6f);
                }
            }
        }, 1L, 1L);

        activeYonduArrows.put(playerId, new ActiveYonduArrow(display, task, snapshot, slot));
        lastYonduLaunchTimeMs.put(playerId, System.currentTimeMillis());
        player.playSound(player.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1.0f, 1.7f);
        player.sendMessage(ChatColor.GOLD + "[발광화살 10★] 욘두 화살 출격! 우클릭 또는 웅크리기로 즉시 회수됩니다.");
    }

    private void recallYonduArrow(UUID playerId, boolean returnToInventory) {
        ActiveYonduArrow active = activeYonduArrows.remove(playerId);
        if (active == null) return;
        active.task().cancel();
        if (!active.display().isDead()) active.display().remove();
        if (!returnToInventory) return;

        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline() || player.isDead()) return;

        returnItemToSlotOrInventory(player, active.slot(), active.snapshot());
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.8f, 1.4f);
        player.sendMessage(ChatColor.AQUA + "[발광화살 10★] 활이 회수되었습니다.");
    }

    private void returnItemToSlotOrInventory(Player player, int slot, ItemStack item) {
        PlayerInventory inv = player.getInventory();
        ItemStack existing = (slot >= 0 && slot < inv.getSize()) ? inv.getItem(slot) : null;
        if (existing == null || existing.getType().isAir()) {
            inv.setItem(slot, item);
            return;
        }
        Map<Integer, ItemStack> leftover = inv.addItem(item);
        for (ItemStack drop : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
    }

    @EventHandler
    public void onBowShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack bow = event.getBow();
        if (bow == null || bow.getType() != Material.BOW) return;

        int stars = getStars(bow);
        if (stars <= 0) return;

        if (event.getProjectile() instanceof SpectralArrow && stars >= MAX_STARS) {
            event.setCancelled(true);
            int slot = player.getInventory().getHeldItemSlot();
            launchYonduSpectralArrow(player, bow, slot);
            return;
        }

        if (!(event.getProjectile() instanceof Arrow originalArrow)) return;

        double bonusDamage = stars * BOW_DAMAGE_PER_STAR;
        double speedMultiplier = 1.0 + (stars * 0.04);

        Vector baseDir = originalArrow.getVelocity().clone().normalize();
        double speed = originalArrow.getVelocity().length() * speedMultiplier;

        double totalArrowDamage = Math.max(originalArrow.getDamage(), BOW_MIN_BASE_DAMAGE) + bonusDamage;
        originalArrow.setDamage(totalArrowDamage);
        originalArrow.setVelocity(baseDir.clone().multiply(speed));

        if (stars >= MAX_STARS) {
            originalArrow.getPersistentDataContainer().set(explosiveArrowKey, PersistentDataType.BYTE, (byte) 1);

            Vector forward = baseDir.clone();
            Vector worldUp = Math.abs(forward.getY()) > 0.99 ? new Vector(0, 0, 1) : new Vector(0, 1, 0);
            Vector right = forward.clone().crossProduct(worldUp).normalize();
            Vector up = right.clone().crossProduct(forward).normalize();

            double spreadRad = Math.toRadians(4.0);
            int[] offsets = {-1, 0, 1};

            for (int gx : offsets) {
                for (int gy : offsets) {
                    if (gx == 0 && gy == 0) continue;

                    Vector dir = forward.clone()
                            .add(right.clone().multiply(Math.tan(spreadRad) * gx))
                            .add(up.clone().multiply(Math.tan(spreadRad) * gy))
                            .normalize()
                            .multiply(speed);

                    Arrow extra = player.launchProjectile(Arrow.class, dir);
                    extra.setDamage(totalArrowDamage);
                    extra.setCritical(originalArrow.isCritical());
                    extra.setFireTicks(originalArrow.getFireTicks());
                    extra.setPickupStatus(AbstractArrow.PickupStatus.CREATIVE_ONLY);
                    extra.getPersistentDataContainer().set(explosiveArrowKey, PersistentDataType.BYTE, (byte) 1);
                }
            }
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (event.getEntity() instanceof Trident trident) {
            tridentFlightHitEntities.remove(trident.getUniqueId());
            Byte done = trident.getPersistentDataContainer().get(tridentHitKey, PersistentDataType.BYTE);
            if (done != null && done == (byte) 1) return;

            if (event.getHitEntity() instanceof LivingEntity hitTarget) {
                trident.getPersistentDataContainer().set(tridentHitKey, PersistentDataType.BYTE, (byte) 1);
                Player shooter = (trident.getShooter() instanceof Player p) ? p : null;
                triggerTridentLightningArea(shooter, hitTarget.getLocation());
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
    public void onWeaponSpecialHit(EntityDamageByEntityEvent event) {
        if (event.isCancelled()) return;

        if (event.getDamager() instanceof Trident trident) {
            Byte done = trident.getPersistentDataContainer().get(tridentHitKey, PersistentDataType.BYTE);
            if ((done == null || done != (byte) 1) && event.getEntity() instanceof LivingEntity target) {
                trident.getPersistentDataContainer().set(tridentHitKey, PersistentDataType.BYTE, (byte) 1);
                Player shooter = (trident.getShooter() instanceof Player p) ? p : null;
                triggerTridentLightningArea(shooter, target.getLocation());
            }
            return;
        }

        if (!(event.getDamager() instanceof Player player)) return;

        ItemStack weapon = player.getInventory().getItemInMainHand();
        Material type = weapon.getType();
        String name = type.name();

        if (type == Material.TRIDENT && getStars(weapon) >= MAX_STARS) {
            if (event.getEntity() instanceof LivingEntity target) {
                triggerTridentLightningArea(player, target.getLocation());
            }
            return;
        }

        int stars = getStars(weapon);
        if (stars < MAX_STARS) return;

        if (name.endsWith("_SWORD")) {
            double finalDamage = event.getFinalDamage();
            if (finalDamage <= 0) return;

            Attribute maxHpAttr = attr("max_health");
            double maxHp = (maxHpAttr != null && player.getAttribute(maxHpAttr) != null)
                    ? Objects.requireNonNull(player.getAttribute(maxHpAttr)).getValue()
                    : 20.0;

            if (player.getHealth() < maxHp) {
                double heal = finalDamage * SWORD_LIFESTEAL_RATIO;
                player.setHealth(Math.min(maxHp, player.getHealth() + heal));
                player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.5, 0), 2, 0.3, 0.2, 0.3, 0.01);
            }
            return;
        }

        if (isPlainSpear(type)) {
            triggerWardenSonicBoom(player, event.getEntity().getLocation());
        }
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
                int steps = Math.min(36, (int) Math.ceil(dist * 2));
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
                && getStars(leggings) >= MAX_STARS;
    }

    private boolean hasMaxStarAxeInEitherHand(Player player) {
        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack off = player.getInventory().getItemInOffHand();
        boolean mainMatch = main.getType().name().endsWith("_AXE") && getStars(main) >= MAX_STARS;
        boolean offMatch = off.getType().name().endsWith("_AXE") && getStars(off) >= MAX_STARS;
        return mainMatch || offMatch;
    }

    private void syncJumpFlightPermission(Player player) {
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        UUID id = player.getUniqueId();
        if (hasMaxStarAxeInEitherHand(player)) {
            axeCreativeFlightUsers.add(id);
            if (!player.getAllowFlight()) {
                player.setAllowFlight(true);
            }
            return;
        }

        if (axeCreativeFlightUsers.remove(id)) {
            player.setFlying(false);
        }

        if (hasMaxStarLeggings(player)) {
            if (player.isOnGround()) leggingsDoubleJumpReady.add(id);
            boolean shouldAllow = leggingsDoubleJumpReady.contains(id);
            if (player.getAllowFlight() != shouldAllow) player.setAllowFlight(shouldAllow);
            return;
        }

        leggingsDoubleJumpReady.remove(id);
        if (player.getAllowFlight()) {
            player.setAllowFlight(false);
            player.setFlying(false);
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location to = event.getTo();
        if (to != null) {
            double dy = event.getFrom().getY() - to.getY();
            if (dy > 0.0) {
                accumulatedFallDistance.merge(player.getUniqueId(), dy, Double::sum);
            }

            boolean touchedGround = player.isOnGround() || to.getBlock().getRelative(BlockFace.DOWN).isSolid();
            if (touchedGround) {
                double fall = Math.max(player.getFallDistance(), accumulatedFallDistance.getOrDefault(player.getUniqueId(), 0.0));
                if (fall >= BOOTS_SLAM_MIN_FALL) {
                    ItemStack boots = player.getInventory().getBoots();
                    if (boots != null && boots.getType().name().endsWith("_BOOTS") && getStars(boots) >= MAX_STARS) {
                        accumulatedFallDistance.remove(player.getUniqueId());
                        triggerBootsSlam(player, to, fall);
                    }
                } else if (player.isOnGround()) {
                    accumulatedFallDistance.remove(player.getUniqueId());
                }
            }
        }
        applyConstantHelmetEffects(player);
        syncJumpFlightPermission(player);
    }

    private double computeBootsSlamDamage(double fallDistance) {
        double extra = Math.max(0.0, fallDistance - BOOTS_SLAM_MIN_FALL) * BOOTS_SLAM_DAMAGE_PER_BLOCK;
        return Math.min(BOOTS_SLAM_MAX_DAMAGE, BOOTS_SLAM_BASE_DAMAGE + extra);
    }

    private void triggerBootsSlam(Player player, Location center, double fallDistance) {
        long now = System.currentTimeMillis();
        long last = lastBootsSlamTimeMs.getOrDefault(player.getUniqueId(), 0L);
        if (now - last < BOOTS_SLAM_COOLDOWN_MS) return;
        lastBootsSlamTimeMs.put(player.getUniqueId(), now);

        World world = center.getWorld();
        if (world == null) return;

        double slamDamage = computeBootsSlamDamage(fallDistance);

        Block below = center.clone().subtract(0, 0.5, 0).getBlock();
        Material crackMat = below.getType().isAir() ? Material.STONE : below.getType();
        world.spawnParticle(Particle.BLOCK, center, 85, 2.4, 0.35, 2.4, 0.25, crackMat.createBlockData());
        world.spawnParticle(Particle.CLOUD, center, 40, 2.2, 0.25, 2.2, 0.14);
        world.spawnParticle(Particle.CRIT, center.clone().add(0, 0.4, 0), 36, 2.0, 0.5, 2.0, 0.22);
        world.spawnParticle(Particle.SWEEP_ATTACK, center.clone().add(0, 0.3, 0), 8, 1.8, 0.2, 1.8, 0.05);

        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2.0 / 24.0) * i;
            Location ringLoc = center.clone().add(Math.cos(angle) * 3.0, 0.2, Math.sin(angle) * 3.0);
            world.spawnParticle(Particle.CLOUD, ringLoc, 1, 0, 0.05, 0, 0.02);
        }

        world.playSound(center, Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1.25f, 0.65f);
        world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 0.75f, 0.6f);

        double rSq = BOOTS_SLAM_RADIUS * BOOTS_SLAM_RADIUS;
        for (Entity e : world.getNearbyEntities(center, BOOTS_SLAM_RADIUS, BOOTS_SLAM_RADIUS, BOOTS_SLAM_RADIUS)) {
            if (!(e instanceof LivingEntity target) || target.getUniqueId().equals(player.getUniqueId())) continue;
            if (target.getLocation().distanceSquared(center) > rSq) continue;

            target.damage(slamDamage, player);
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 2, false, false, true));
            Vector push = target.getLocation().toVector().subtract(center.toVector()).setY(0.5);
            if (push.lengthSquared() > 0.001) {
                target.setVelocity(push.normalize().multiply(1.25));
            }
        }
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        if (activeYonduArrows.containsKey(player.getUniqueId())) {
            recallYonduArrow(player.getUniqueId(), true);
        }
        Bukkit.getScheduler().runTask(this, () -> {
            applyConstantHelmetEffects(player);
            syncJumpFlightPermission(player);
        });
    }

    @EventHandler
    public void onToggleSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) return;
        Player player = event.getPlayer();
        if (activeYonduArrows.containsKey(player.getUniqueId())) {
            recallYonduArrow(player.getUniqueId(), true);
        }
    }

    @EventHandler
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        if (hasMaxStarAxeInEitherHand(player)) {
            return;
        }

        if (hasMaxStarLeggings(player) && leggingsDoubleJumpReady.contains(player.getUniqueId())) {
            event.setCancelled(true);
            leggingsDoubleJumpReady.remove(player.getUniqueId());
            player.setAllowFlight(false);
            player.setFlying(false);

            Vector jump = player.getLocation().getDirection().multiply(0.45).setY(0.75);
            player.setVelocity(jump);
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 0.85f, 1.1f);
            player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 10, 0.25, 0.1, 0.25, 0.04);
        }
    }

    @EventHandler
    public void onSpecialDamageImmunity(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        EntityDamageEvent.DamageCause cause = event.getCause();

        if (cause == EntityDamageEvent.DamageCause.FALL) {
            if (axeCreativeFlightUsers.contains(player.getUniqueId())) {
                accumulatedFallDistance.remove(player.getUniqueId());
                event.setCancelled(true);
                return;
            }
            ItemStack boots = player.getInventory().getBoots();
            if (boots != null && boots.getType().name().endsWith("_BOOTS") && getStars(boots) >= MAX_STARS) {
                double fall = Math.max(player.getFallDistance(), accumulatedFallDistance.getOrDefault(player.getUniqueId(), 0.0));
                accumulatedFallDistance.remove(player.getUniqueId());
                event.setCancelled(true);
                if (fall >= BOOTS_SLAM_MIN_FALL) {
                    triggerBootsSlam(player, player.getLocation(), fall);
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
            ItemStack helmet = player.getInventory().getHelmet();
            if (helmet != null && helmet.getType().name().endsWith("_HELMET") && getStars(helmet) >= MAX_STARS) {
                event.setCancelled(true);
                if (cause == EntityDamageEvent.DamageCause.FIRE_TICK || cause == EntityDamageEvent.DamageCause.FIRE) {
                    player.setFireTicks(0);
                }
            }
        }
    }

    @EventHandler
    public void onPickaxeBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.isSneaking() || player.getGameMode() == GameMode.CREATIVE) return;
        if (mining3x3.contains(player.getUniqueId())) return;

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (!tool.getType().name().endsWith("_PICKAXE")) return;
        if (getStars(tool) < MAX_STARS) return;

        Block center = event.getBlock();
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
        leggingsDoubleJumpReady.remove(id);
        axeCreativeFlightUsers.remove(id);
        mining3x3.remove(id);
        helmetEffectsApplied.remove(id);
        lastSpearSonicTimeMs.remove(id);
        lastTridentLightningTimeMs.remove(id);
        lastAxeThrowTimeMs.remove(id);
        lastYonduLaunchTimeMs.remove(id);
        lastBootsSlamTimeMs.remove(id);
        accumulatedFallDistance.remove(id);
        spearEffectGuard.remove(id);
        recallAxeThrow(id, true);
        recallYonduArrow(id, true);
    }

    @EventHandler
    public void onBlockInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK && action != Action.RIGHT_CLICK_AIR) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        ItemStack handItem = player.getInventory().getItemInMainHand();
        Block block = event.getClickedBlock();

        if (block != null && isTargetEquipment(handItem.getType())) {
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
        }

        if (activeYonduArrows.containsKey(player.getUniqueId())) {
            long elapsed = System.currentTimeMillis() - lastYonduLaunchTimeMs.getOrDefault(player.getUniqueId(), 0L);
            if (elapsed >= YONDU_LAUNCH_COOLDOWN_MS) {
                event.setCancelled(true);
                recallYonduArrow(player.getUniqueId(), true);
                return;
            }
        }

        if (handItem.getType() == Material.BOW && getStars(handItem) >= MAX_STARS) {
            if (consumeOneSpectralArrow(player)) {
                event.setCancelled(true);
                launchYonduSpectralArrow(player, handItem, player.getInventory().getHeldItemSlot());
                return;
            }
        }

        if (handItem.getType().name().endsWith("_AXE") && getStars(handItem) >= MAX_STARS && !activeAxeThrows.containsKey(player.getUniqueId())) {
            long now = System.currentTimeMillis();
            long last = lastAxeThrowTimeMs.getOrDefault(player.getUniqueId(), 0L);
            if (now - last >= AXE_BOOMERANG_COOLDOWN_MS) {
                event.setCancelled(true);
                lastAxeThrowTimeMs.put(player.getUniqueId(), now);
                launchAxeBoomerang(player, handItem, player.getInventory().getHeldItemSlot());
                return;
            }
        }

        if (handItem.getType() == Material.TRIDENT && getStars(handItem) >= MAX_STARS) {
            long now = System.currentTimeMillis();
            long last = lastTridentLightningTimeMs.getOrDefault(player.getUniqueId(), 0L);
            if (now - last < TRIDENT_RIGHT_CLICK_COOLDOWN_MS) return;
            lastTridentLightningTimeMs.put(player.getUniqueId(), now);

            RayTraceResult hit = player.getWorld().rayTraceBlocks(
                    player.getEyeLocation(),
                    player.getEyeLocation().getDirection(),
                    RANGED_SKILL_RAY_DISTANCE
            );
            Location targetLoc = (hit != null)
                    ? hit.getHitPosition().toLocation(player.getWorld())
                    : player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(RANGED_SKILL_DEFAULT_DISTANCE));

            triggerTridentLightningArea(player, targetLoc);
            return;
        }

        if (isPlainSpear(handItem.getType()) && getStars(handItem) >= MAX_STARS) {
            long now = System.currentTimeMillis();
            long last = lastSpearSonicTimeMs.getOrDefault(player.getUniqueId(), 0L);
            if (now - last < SPEAR_RIGHT_CLICK_COOLDOWN_MS) return;
            lastSpearSonicTimeMs.put(player.getUniqueId(), now);

            RayTraceResult hit = player.getWorld().rayTraceBlocks(
                    player.getEyeLocation(),
                    player.getEyeLocation().getDirection(),
                    RANGED_SKILL_RAY_DISTANCE
            );
            Location targetLoc = (hit != null)
                    ? hit.getHitPosition().toLocation(player.getWorld())
                    : player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(RANGED_SKILL_DEFAULT_DISTANCE));

            triggerWardenSonicBoom(player, targetLoc);
        }
    }

    private double[] getRateForItem(Material type, int stars) {
        double[] base = RATES[stars];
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
            lore.add(ChatColor.YELLOW + "현재 성급: " + "★".repeat(stars) + "☆".repeat(MAX_STARS - stars) + " (" + stars + "/" + MAX_STARS + ")");
            if (stars >= MAX_STARS) {
                lore.add(ChatColor.GOLD + "이미 최대 성급입니다!");
            } else {
                double[] rate = getRateForItem(handItem.getType(), stars);
                double success = rate[0] * 100;
                double destroy = rate[1] * 100;
                double fail = Math.max(0, 100.0 - success - destroy);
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
        if (!title.equals(ENCHANT_GUI_TITLE) && !title.equals(ENHANCE_GUI_TITLE)) {
            if (event.getWhoClicked() instanceof Player player) {
                Bukkit.getScheduler().runTask(this, () -> {
                    applyConstantHelmetEffects(player);
                    syncJumpFlightPermission(player);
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
            if (handItem.getEnchantments().isEmpty()) {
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
        }
        applyConstantHelmetEffects(player);
        syncJumpFlightPermission(player);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player) {
            applyConstantHelmetEffects(player);
            syncJumpFlightPermission(player);
        }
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
        if (currentStars >= MAX_STARS) {
            player.sendMessage(ChatColor.GOLD + "이미 최대 성급(" + MAX_STARS + "★)입니다.");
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
            if (item == null || item.getType() != Material.PAPER || !item.hasItemMeta()) continue;
            String tag = item.getItemMeta().getPersistentDataContainer().get(scrollTypeKey, PersistentDataType.STRING);
            if (type.equals(tag)) {
                item.setAmount(item.getAmount() - 1);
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
                || type == Material.BOW
                || type == Material.CROSSBOW
                || type == Material.SHIELD
                || type == Material.TOTEM_OF_UNDYING
                || type == Material.FISHING_ROD;
    }

    private int getStars(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        return item.getItemMeta().getPersistentDataContainer().getOrDefault(starKey, PersistentDataType.INTEGER, 0);
    }

    private int getEnchantLines(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 1;
        ItemMeta meta = item.getItemMeta();
        int savedLines = meta.getPersistentDataContainer().getOrDefault(enchantLinesKey, PersistentDataType.INTEGER, 1);
        int currentEnchants = meta.getEnchants().size();
        return Math.min(MAX_ENCHANT_LINES, Math.max(1, Math.max(savedLines, currentEnchants)));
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

        List<String> lore = meta.hasLore() ? new ArrayList<>(Objects.requireNonNull(meta.getLore())) : new ArrayList<>();
        lore.removeIf(line -> line.startsWith(ChatColor.GOLD + "스타포스:") || line.startsWith(ChatColor.AQUA + "특수 효과:"));
        lore.add(0, ChatColor.GOLD + "스타포스: " + "★".repeat(stars) + "☆".repeat(MAX_STARS - stars));

        Material type = item.getType();
        String name = type.name();

        if (name.endsWith("_SWORD")) {
            addBonus(meta, "attack_speed", stars * 0.20, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            addBonus(meta, "attack_damage", stars * 3.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            if (stars >= MAX_STARS) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 공격 시 피해량의 35% 흡혈!");
            }
        } else if (name.endsWith("_AXE")) {
            addBonus(meta, "attack_damage", stars * 4.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            addBonus(meta, "mining_efficiency", stars * 1.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            if (stars >= MAX_STARS) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 토르식 화염 부메랑(왕복 38·착탄 45) + 양손 비행!");
            }
        } else if (name.equals("MACE")) {
            addBonus(meta, "attack_damage", stars * 4.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            addBonus(meta, "attack_speed", stars * 0.12, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
        } else if (isSpear(type)) {
            addBonus(meta, "attack_damage", stars * 3.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            addBonus(meta, "attack_speed", stars * 0.20, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            if (type == Material.TRIDENT && stars >= MAX_STARS) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 번개(30, 반경 7.5, 사거리 112, 쿨 0.75s) · 궤적 감전(28)!");
            } else if (stars >= MAX_STARS) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 워든 초음파(40, 반경 7.0, 사거리 112, 쿨 0.75s)!");
            }
        } else if (type == Material.BOW) {
            if (stars >= MAX_STARS) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 3x3(9발) 폭발 · 우클릭 발광화살 욘두 추적(우클릭/웅크리기 회수)!");
            } else if (stars > 0) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 화살 피해 +" + String.format("%.1f", stars * BOW_DAMAGE_PER_STAR) + " / 속도 +" + (stars * 4) + "%");
            }
        } else if (type == Material.SHIELD) {
            if (stars >= MAX_STARS) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 레벨업 시 모든 아이템 내구도 100% 수리!");
            }
        } else if (type == Material.TOTEM_OF_UNDYING) {
            if (stars >= MAX_STARS) {
                int charges = meta.getPersistentDataContainer().getOrDefault(totemChargesKey, PersistentDataType.INTEGER, 0);
                lore.add(1, ChatColor.AQUA + "특수 효과: 레벨업 시 부활 +1 적립 · 부활 시 1회 차감 (남은 " + charges + "회)");
            }
        } else if (type == Material.FISHING_ROD) {
            if (stars >= MAX_STARS) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 낚시 가속 · 보물 확률 · 그래플 이동/당기기 · 회수 소용돌이(18)!");
            } else if (stars > 0) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 입질 대기 시간 단축 (+" + stars + "성)");
            }
        } else if (name.endsWith("_PICKAXE")) {
            addBonus(meta, "mining_efficiency", stars * 2.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            addBonus(meta, "attack_damage", stars * 1.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND, stars);
            if (stars >= MAX_STARS) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 3x3 범위 채굴 (웅크리면 1칸)");
            }
        } else if (name.endsWith("_HELMET")) {
            addBonus(meta, "armor", stars * 2.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.HEAD, stars);
            addBonus(meta, "armor_toughness", stars * 1.2, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.HEAD, stars);
            if (stars >= MAX_STARS) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 상시 면역·수중호흡·야간투시·포화·무한산소!");
            }
        } else if (name.endsWith("_CHESTPLATE")) {
            addBonus(meta, "armor", stars * 2.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.CHEST, stars);
            addBonus(meta, "max_health", stars * 4.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.CHEST, stars);
            addBonus(meta, "armor_toughness", stars * 1.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.CHEST, stars);
            if (stars > 0) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 1초마다 체력 " + String.format("%.2f", stars * 0.25) + " 자동 회복");
            }
        } else if (name.endsWith("_LEGGINGS")) {
            addBonus(meta, "armor", stars * 2.2, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.LEGS, stars);
            addBonus(meta, "knockback_resistance", Math.min(0.9, stars * 0.12), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.LEGS, stars);
            addBonus(meta, "jump_strength", stars * 0.05, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.LEGS, stars);
            if (stars >= MAX_STARS) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 공중 1회 더블 점프!");
            }
        } else if (name.endsWith("_BOOTS")) {
            addBonus(meta, "armor", stars * 1.8, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.FEET, stars);
            addBonus(meta, "movement_speed", stars * 0.07, AttributeModifier.Operation.ADD_SCALAR, EquipmentSlotGroup.FEET, stars);
            addBonus(meta, "safe_fall_distance", stars * 1.5, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.FEET, stars);
            if (stars >= MAX_STARS) {
                lore.add(1, ChatColor.AQUA + "특수 효과: 낙하 면역 + 즉시 충격파(기본 20·낙하 비례 최대 80)!");
            }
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
}
