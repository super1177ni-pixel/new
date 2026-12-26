package com.example.starforce;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class StarforcePlugin extends JavaPlugin implements CommandExecutor, Listener {

    private static final int MAX_STARS = 10;
    private static final int MAX_ENCHANT_LINES = 5;
    private static final double LINE_EXPAND_CHANCE = 0.25; // 인챈트 시 줄이 늘어날 확률 (25%)
    private static final boolean INCLUDE_CURSED_ENCHANTS = false;

    private static final String ENCHANT_GUI_TITLE = ChatColor.DARK_PURPLE + "마법부여대 - 옵션 재설정";
    private static final String ENHANCE_GUI_TITLE = ChatColor.DARK_GRAY + "모루 - 스타포스 강화";

    private NamespacedKey starKey;
    private NamespacedKey enchantLinesKey;
    private NamespacedKey scrollTypeKey;

    // 더블 점프 상태 관리 (10강 레깅스 전용)
    private final Set<UUID> doubleJumpReady = new HashSet<>();

    private static final double[][] RATES = {
            {0.95, 0.00}, // 0 -> 1
            {0.90, 0.00}, // 1 -> 2
            {0.85, 0.00}, // 2 -> 3
            {0.80, 0.01}, // 3 -> 4
            {0.75, 0.01}, // 4 -> 5
            {0.70, 0.02}, // 5 -> 6
            {0.60, 0.03}, // 6 -> 7
            {0.50, 0.05}, // 7 -> 8
            {0.40, 0.08}, // 8 -> 9
            {0.30, 0.12}  // 9 -> 10
    };

    @Override
    public void onEnable() {
        this.starKey = new NamespacedKey(this, "starforce_level");
        this.enchantLinesKey = new NamespacedKey(this, "enchant_lines");
        this.scrollTypeKey = new NamespacedKey(this, "scroll_type");

        Objects.requireNonNull(getCommand("sf")).setExecutor(this);
        Bukkit.getPluginManager().registerEvents(this, this);

        // 2초(40틱)마다 투구 스타포스 성급에 따라 체력 자동 회복
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.isDead()) continue;
                ItemStack helmet = player.getInventory().getHelmet();
                if (helmet == null || !helmet.getType().name().endsWith("_HELMET")) continue;

                int stars = getStars(helmet);
                if (stars <= 0) continue;

                Attribute maxHpAttr = attr("max_health");
                double maxHp = (maxHpAttr != null && player.getAttribute(maxHpAttr) != null)
                        ? Objects.requireNonNull(player.getAttribute(maxHpAttr)).getValue()
                        : 20.0;

                if (player.getHealth() < maxHp) {
                    double healAmount = stars * 0.25; // 10성 기준 2초마다 2.5(하트 1
