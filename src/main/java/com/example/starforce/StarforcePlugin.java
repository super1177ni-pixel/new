package com.example.starforce;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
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
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class StarforcePlugin extends JavaPlugin implements CommandExecutor, Listener {

    private static final int MAX_STARS = 10;
    private static final boolean INCLUDE_CURSED_ENCHANTS = false;

    private NamespacedKey starKey;
    private NamespacedKey scrollTypeKey;
    private NamespacedKey modKey;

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
        this.scrollTypeKey = new NamespacedKey(this, "scroll_type");
        this.modKey = new NamespacedKey(this, "starforce_bonus");

        Objects.requireNonNull(getCommand("sf")).setExecutor(this);
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("플레이어만 사용할 수 있습니다.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <enchant|enhance> [개수] | /sf info");
            return true;
        }

        if (args[0].equalsIgnoreCase("info")) {
            ItemStack item = player.getInventory().getItemInMainHand();
            int stars = getStars(item);
            player.sendMessage(ChatColor.AQUA + "현재 스타포스: " + "★".repeat(stars) + "☆".repeat(MAX_STARS - stars) + " (" + stars + "/" + MAX_STARS + ")");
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

        player.sendMessage(ChatColor.YELLOW + "사용법: /sf give <enchant|enhance> [개수] | /sf info");
        return true;
    }

    @EventHandler
    public void onBlockInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Block block = event.getClickedBlock();
        if (block == null) return;

        Material blockType = block.getType();
        Player player = event.getPlayer();
        ItemStack handItem = player.getInventory().getItemInMainHand();

        if (blockType == Material.ENCHANTING_TABLE) {
            if (!isTargetEquipment(handItem.getType())) return;
            event.setCancelled(true);

            if (!consumeScroll(player, "enchant")) {
                player.sendMessage(ChatColor.RED + "인벤토리에 [마법부여 주문서]가 필요합니다!");
                return;
            }
            handleReroll(player, handItem);

        } else if (blockType == Material.ANVIL || blockType == Material.CHIPPED_ANVIL || blockType == Material.DAMAGED_ANVIL) {
            if (!isTargetEquipment(handItem.getType())) return;
            event.setCancelled(true);

            if (handItem.getEnchantments().isEmpty()) {
                player.sendMessage(ChatColor.RED + "먼저 마법부여대에서 인챈트를 해야 강화할 수 있습니다!");
                return;
            }
            if (!consumeScroll(player, "enhance")) {
                player.sendMessage(ChatColor.RED + "인벤토리에 [강화 주문서]가 필요합니다!");
                return;
            }
            handleEnhance(player, handItem);
        }
    }

    private void handleReroll(Player player, ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        for (Enchantment ench : new ArrayList<>(meta.getEnchants().keySet())) {
            meta.removeEnchant(ench);
        }

        List<Enchantment> pool = getEnchantPool(item);
        if (pool.isEmpty()) {
            player.sendMessage(ChatColor.RED + "마법부여 옵션을 굴릴 수 없는 아이템입니다.");
            return;
        }

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        int count = rng.nextInt(1, Math.min(3, pool.size()) + 1);
        Collections.shuffle(pool, rng);

        for (int i = 0; i < count; i++) {
            Enchantment chosen = pool.get(i);
            int level = rng.nextInt(1, chosen.getMaxLevel() + 1);
            meta.addEnchant(chosen, level, true);
        }

        item.setItemMeta(meta);
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1f, 1.2f);
        player.sendMessage(ChatColor.LIGHT_PURPLE + "[마법부여] " + ChatColor.WHITE + "옵션이 재설정되었습니다!");
    }

    private void handleEnhance(Player player, ItemStack item) {
        int currentStars = getStars(item);
        if (currentStars >= MAX_STARS) {
            player.sendMessage(ChatColor.GOLD + "이미 최대 성급(" + MAX_STARS + "★)입니다.");
            return;
        }

        double[] rate = RATES[currentStars];
        double roll = ThreadLocalRandom.current().nextDouble();

        if (roll < rate[0]) {
            int nextStars = currentStars + 1;
            setStarsAndStats(item, nextStars);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.3f);
            player.sendMessage(ChatColor.GREEN + "[스타포스] 강화 성공! (" + currentStars + "★ → " + nextStars + "★)");

            if (nextStars >= 8) {
                Bukkit.broadcastMessage(ChatColor.GOLD + "[알림] " + player.getName() + "님이 " + nextStars + "★ 강화에 성공했습니다!");
            }
        } else if (roll < rate[0] + rate[1]) {
            String itemName = item.getType().name();
            player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_BREAK_BLOCK, 1f, 0.7f);
            Bukkit.broadcastMessage(ChatColor.DARK_RED + "[파괴] " + ChatColor.RED + player.getName() + "님의 " + currentStars + "★ " + itemName + " 장비가 파괴되었습니다!");
        } else {
            int nextStars = Math.max(0, currentStars - 1);
            setStarsAndStats(item, nextStars);
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 0.8f);
            player.sendMessage(ChatColor.RED + "[스타포스] 강화 실패! (" + currentStars + "★ → " + nextStars + "★)");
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
                || type == Material.BOW
                || type == Material.CROSSBOW
                || type == Material.TRIDENT
                || type == Material.SHIELD
                || type == Material.FISHING_ROD;
    }

    private int getStars(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        return item.getItemMeta().getPersistentDataContainer().getOrDefault(starKey, PersistentDataType.INTEGER, 0);
    }

    private Attribute attr(String key) {
        return Registry.ATTRIBUTE.get(NamespacedKey.minecraft(key));
    }

    private void setStarsAndStats(ItemStack item, int stars) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        meta.getPersistentDataContainer().set(starKey, PersistentDataType.INTEGER, stars);

        List<String> lore = meta.hasLore() ? new ArrayList<>(Objects.requireNonNull(meta.getLore())) : new ArrayList<>();
        lore.removeIf(line -> line.startsWith(ChatColor.GOLD + "스타포스:"));
        lore.add(0, ChatColor.GOLD + "스타포스: " + "★".repeat(stars) + "☆".repeat(MAX_STARS - stars));
        meta.setLore(lore);

        String name = item.getType().name();
        Attribute targetAttr = null;
        AttributeModifier.Operation op = AttributeModifier.Operation.ADD_NUMBER;
        EquipmentSlotGroup slot = EquipmentSlotGroup.HAND;
        double amount = 0;

        if (name.endsWith("_SWORD")) {
            targetAttr = attr("attack_speed");
            amount = stars * 0.15;
            slot = EquipmentSlotGroup.MAINHAND;
        } else if (name.endsWith("_HELMET")) {
            targetAttr = attr("armor_toughness");
            amount = stars * 0.5;
            slot = EquipmentSlotGroup.HEAD;
        } else if (name.endsWith("_CHESTPLATE")) {
            targetAttr = attr("max_health");
            amount = stars * 1.0;
            slot = EquipmentSlotGroup.CHEST;
        } else if (name.endsWith("_LEGGINGS")) {
            targetAttr = attr("knockback_resistance");
            amount = Math.min(1.0, stars * 0.08);
            slot = EquipmentSlotGroup.LEGS;
        } else if (name.endsWith("_BOOTS")) {
            targetAttr = attr("movement_speed");
            amount = stars * 0.015;
            op = AttributeModifier.Operation.ADD_SCALAR;
            slot = EquipmentSlotGroup.FEET;
        }

        if (targetAttr != null) {
            meta.removeAttributeModifier(targetAttr);
            if (stars > 0) {
                meta.addAttributeModifier(
                        targetAttr,
                        new AttributeModifier(modKey, amount, op, slot)
                );
            }
        }

        item.setItemMeta(meta);
    }

    private List<Enchantment> getEnchantPool(ItemStack item) {
        List<Enchantment> pool = new ArrayList<>();
        for (Enchantment ench : Registry.ENCHANTMENT) {
            if (ench.canEnchantItem(item) && (INCLUDE_CURSED_ENCHANTS || !ench.isCursed())) {
                pool.add(ench);
            }
        }
        return pool;
    }
}
