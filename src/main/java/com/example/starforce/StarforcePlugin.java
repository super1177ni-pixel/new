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
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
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
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerLevelChangeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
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
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class StarforcePlugin extends JavaPlugin implements CommandExecutor, Listener {

    private static final int MAX_STARS = 10;
    private static final int MAX_ENCHANT_LINES = 5;
    private static final double LINE_EXPAND_CHANCE = 0.25;
    private static final boolean INCLUDE_CURSED_ENCHANTS = false;
    private static final double SWORD_LIFESTEAL_RATIO = 0.20;

    // 창(워든 초음파) & 삼지창(궤적 감전 + 번개 30) 밸런스 상수
    private static final double SPEAR_SONIC_RADIUS = 3.5;
    private static final double SPEAR_SONIC_DAMAGE = 10.0;
    private static final double TRIDENT_LIGHTNING_DAMAGE = 30.0;
    private static final double TRIDENT_FLIGHT_RADIUS = 1.6;
    private static final double TRIDENT_FLIGHT_DAMAGE = 10.0;
    private static final double SPEAR_SUCCESS_MULTIPLIER = 0.65;
    private static final long SPEAR_RIGHT_CLICK_COOLDOWN_MS = 1200L;

    // 활 & 폭발 밸런스 상수
    private static final double BOW_DAMAGE_PER_STAR = 3.0;
    private static final double BOW_MIN_BASE_DAMAGE = 6.0;
    private static final float BOW_EXPLOSION_POWER = 3.8f;
    private static final double BOW_EXPLOSION_RADIUS = 5.5;
    private static final double BOW_EXPLOSION_EXTRA_DAMAGE = 9.0;

    // 창 무한 점프 도배 방지 쿨타임(ms)
    private static final long SPEAR_INFINITE_JUMP_COOLDOWN_MS = 180L;

    // 투구 10강에서 제거할 나쁜 상태이상 목록 (발광, 불길한 예감, 시련의 징조 제외)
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
    private NamespacedKey scrollTypeKey;
    private NamespacedKey explosiveArrowKey;
    private NamespacedKey tridentHitKey;

    private final Set<UUID> leggingsDoubleJumpReady = new HashSet<>();
    private final Set<UUID> mining3x3 = new HashSet<>();
    private final Set<UUID> helmetEffectsApplied = new HashSet<>();
    private final Map<UUID, Long> lastSpearJumpTimeMs = new HashMap<>();
    private final Map<UUID, Long> lastSpearSonicTimeMs = new HashMap<>();
    private final Set<UUID> spearEffectGuard = new HashSet<>();
    private final Map<UUID, Set<UUID>> tridentFlightHitEntities = new HashMap<>();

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
        this.scrollTypeKey = new NamespacedKey(this, "scroll_type");
        this.explosiveArrowKey = new NamespacedKey(this, "explosive_arrow");
        this.tridentHitKey = new NamespacedKey(this, "trident_lightning_done");

        Objects.requireNonNull(getCommand("sf")).setExecutor(this);
        Bukkit.getPluginManager().registerEvents(this, this);

        // 2틱마다: 공중 삼지창 궤적 이펙트 & 스침 감전
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (World world : Bukkit.getWorlds()) {
                for (Trident trident : world.getEntitiesByClass(Trident.class)) {
                    if (trident.isDead() || trident.isOnGround()) continue;
                    if (trident.getVelocity().lengthSquared() < 0.04) continue;

                    Location loc = trident.getLocation();
                    world.spawnParticle(Particle.ELECTRIC_SPARK, loc, 6, 0.25, 0.25, 0.25, 0.04);
                    world.spawnParticle(Particle.SOUL_FIRE_FLAME, loc, 3, 0.15, 0.15, 0.15, 0.02);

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
                        world.playSound(loc, Sound.ENTITY_TRIDENT_THUNDER, 0.35f, 1.6f);
                    }
                }
            }
            tridentFlightHitEntities.keySet().removeIf(uuid -> Bukkit.getEntity(uuid) == null);
        }, 2L, 2L);

        // 2초마다: 투구 10강 버프/디버프 정리 / 갑옷 체력 회복 / 점프 권한 동기화
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.isDead()) continue;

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
                    player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, 260, 0, false, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 260, 0, false, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 100, 0, false, false, false));
                    helmetEffectsApplied.add(player.getUniqueId());
                } else if (helmetEffectsApplied.remove(player.getUniqueId())) {
                    player.removePotionEffect(PotionEffectType.WATER_BREATHING);
                    player.removePotionEffect(PotionEffectType.NIGHT_VISION);
                    player.removePotionEffect(PotionEffectType.SATURATION);
                }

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
        }, 40L, 40L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTotemResurrect(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        PlayerInventory inv = player.getInventory();
        ItemStack mainHand = inv.getItemInMainHand();
        ItemStack offHand = inv.getItemInOffHand();

        boolean mainIsMaxTotem = mainHand.getType() == Material.TOTEM_OF_UNDYING && getStars(mainHand) >= MAX_STARS;
        boolean offIsMaxTotem = offHand.getType() == Material.TOTEM_OF_UNDYING && getStars(offHand) >= MAX_STARS;

        if (!mainIsMaxTotem && !offIsMaxTotem) return;

        EquipmentSlot targetSlot = offIsMaxTotem ? EquipmentSlot.OFF_HAND : EquipmentSlot.HAND;
        ItemStack snapshot = (offIsMaxTotem ? offHand : mainHand).clone();
        snapshot.setAmount(1);

        Bukkit.getScheduler().runTask(this, () -> {
            if (!player.isOnline()) return;
            if (targetSlot == EquipmentSlot.OFF_HAND) {
                if (inv.getItemInOffHand().getType().isAir()) {
                    inv.setItemInOffHand(snapshot);
                }
            } else {
                if (inv.getItemInMainHand().getType().isAir()) {
                    inv.setItemInMainHand(snapshot);
                }
            }
            player.sendMessage(ChatColor.GOLD + "[불토 10★] 불사의 토템이 소모되지 않고 유지되었습니다!");
        });
    }

    @EventHandler
    public void onPlayerLevelUp(PlayerLevelChangeEvent event) {
        if (event.getNewLevel() <= event.getOldLevel()) return;

        Player player = event.getPlayer();
        PlayerInventory inv = player.getInventory();
        ItemStack mainHand = inv.getItemInMainHand();
        ItemStack offHand = inv.getItemInOffHand();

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
            return true;
        }

        if (args[0].equalsIgnoreCase("max")) {
            ItemStack item = player.getInventory().getItemInMainHand();
            if (!isTargetEquipment(item.getType())) {
                player.sendMessage(ChatColor.RED + "손에 강화 가능한 장비를 들어주세요.");
                return true;
            }
            setStarsAndStats(item, MAX_STARS);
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
    public void onBowShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack bow = event.getBow();
        if (bow == null || bow.getType() != Material.BOW) return;

        int stars = getStars(bow);
        if (stars <= 0) return;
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
                    extra.setKnockbackStrength(originalArrow.getKnockbackStrength());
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
                triggerTridentLightning(shooter, hitTarget);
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
                triggerTridentLightning(shooter, target);
            }
            return;
        }

        if (!(event.getDamager() instanceof Player player)) return;

        ItemStack weapon = player.getInventory().getItemInMainHand();
        Material type = weapon.getType();
        String name = type.name();

        if (type == Material.TRIDENT) {
            if (event.getEntity() instanceof LivingEntity target) {
                triggerTridentLightning(player, target);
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

    private void triggerTridentLightning(Player attacker, LivingEntity target) {
        if (attacker != null && spearEffectGuard.contains(attacker.getUniqueId())) return;
        if (attacker != null) spearEffectGuard.add(attacker.getUniqueId());

        try {
            Location loc = target.getLocation();
            loc.getWorld().strikeLightningEffect(loc);
            loc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, loc.clone().add(0, 1, 0), 28, 0.8, 0.8, 0.8, 0.15);
            loc.getWorld().playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1.0f, 1.1f);

            if (attacker != null) {
                target.damage(TRIDENT_LIGHTNING_DAMAGE, attacker);
            } else {
                target.damage(TRIDENT_LIGHTNING_DAMAGE);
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
                int steps = Math.min(24, (int) Math.ceil(dist * 2));
                for (int i = 1; i <= steps; i++) {
                    Location pLoc = origin.clone().add(step.clone().multiply(i * 0.5));
                    center.getWorld().spawnParticle(Particle.SONIC_BOOM, pLoc, 1, 0, 0, 0, 0);
                }
            }
            center.getWorld().spawnParticle(Particle.SONIC_BOOM, center.clone().add(0, 1, 0), 2, 0.4, 0.4, 0.4, 0);
            center.getWorld().playSound(center, Sound.ENTITY_WARDEN_SONIC_BOOM, 1.0f, 1.0f);

            for (Entity entity : center.getWorld().getNearbyEntities(center, SPEAR_SONIC_RADIUS, SPEAR_SONIC_RADIUS, SPEAR_SONIC_RADIUS)) {
                if (!(entity instanceof LivingEntity target)) continue;
                if (attacker != null && target.getUniqueId().equals(attacker.getUniqueId())) continue;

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

    private boolean hasMaxStarSpearJumpInHand(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        Material type = hand.getType();
        return isPlainSpear(type) && getStars(hand) >= MAX_STARS;
    }

    private void syncJumpFlightPermission(Player player) {
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        boolean hasSpearJump = hasMaxStarSpearJumpInHand(player);
        boolean hasLeggings = hasMaxStarLeggings(player);

        if (hasSpearJump) {
            if (!player.getAllowFlight()) player.setAllowFlight(true);
            return;
        }

        if (hasLeggings) {
            if (player.isOnGround()) leggingsDoubleJumpReady.add(player.getUniqueId());
            boolean shouldAllow = leggingsDoubleJumpReady.contains(player.getUniqueId());
            if (player.getAllowFlight() != shouldAllow) player.setAllowFlight(shouldAllow);
            return;
        }

        leggingsDoubleJumpReady.remove(player.getUniqueId());
        if (player.getAllowFlight()) {
            player.setAllowFlight(false);
            player.setFlying(false);
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        syncJumpFlightPermission(event.getPlayer());
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        Bukkit.getScheduler().runTask(this, () -> syncJumpFlightPermission(event.getPlayer()));
    }

    @EventHandler
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        if (hasMaxStarSpearJumpInHand(player)) {
            event.setCancelled(true);
            player.setFlying(false);

            long now = System.currentTimeMillis();
            long last = lastSpearJumpTimeMs.getOrDefault(player.getUniqueId(), 0L);
            if (now - last < SPEAR_INFINITE_JUMP_COOLDOWN_MS) return;
            lastSpearJumpTimeMs.put(player.getUniqueId(), now);

            Vector jump = player.getLocation().getDirection().multiply(0.45).setY(0.75);
            player.setVelocity(jump);
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 0.9f, 1.3f);
            player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 12, 0.3, 0.1, 0.3, 0.05);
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
            ItemStack boots = player.getInventory().getBoots();
            if (boots != null && boots.getType().name().endsWith("_BOOTS") && getStars(boots) >= MAX_STARS) {
                event.setCancelled(true);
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
        mining3x3.remove(id);
        helmetEffectsApplied.remove(id);
        lastSpearJumpTimeMs.remove(id);
        lastSpearSonicTimeMs.remove(id);
        spearEffectGuard.remove(id);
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

        if (isPlainSpear(handItem.getType()) && getStars(handItem) >= MAX_STARS) {
            long now = System.currentTimeMillis();
            long last = lastSpearSonicTimeMs.getOrDefault(player.getUniqueId(), 0L);
            if (now - last < SPEAR_RIGHT_CLICK_COOLDOWN_MS) return;
            lastSpearSonicTimeMs.put(player.getUniqueId(), now);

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

        player.openInventory
