package ru.nosmiworld.nosmiitems;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NosmiItems extends JavaPlugin implements Listener, TabCompleter {

    private static final Pattern HEX = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private NamespacedKey itemKey;

    @Override
    public void onEnable() {
        itemKey = new NamespacedKey(this, "custom_item_id");
        Bukkit.getPluginManager().registerEvents(this, this);
        if (getCommand("nitems") != null) {
            getCommand("nitems").setTabCompleter(this);
        }

        // Проверка левой руки раз в секунду (20 тиков) — легкая нагрузка, ноль лагов
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    ItemStack offhand = p.getInventory().getItemInOffHand();
                    String id = getCustomId(offhand);
                    if ("gnev_zevsa".equals(id)) {
                        // Сила III (amp 2), Скорость III (amp 2), Регенерация I (amp 0)
                        p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 45, 2, true, false, true));
                        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 2, true, false, true));
                        p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 45, 0, true, false, true));
                    }
                }
            }
        }.runTaskTimer(this, 20L, 20L);
    }

    public ItemStack createItem(String id, int amount) {
        if (id.equalsIgnoreCase("gnev_zevsa")) {
            ItemStack item = new ItemStack(Material.TOTEM_OF_UNDYING, amount);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(color("&#FFD700&l⚡ Гнев Зевса ⚡"));
                meta.setLore(Arrays.asList(
                        color("&8Артефакт Богов"),
                        "",
                        color("&#FFF3B0Пока находится во &6второй руке&7:"),
                        color(" &#FFB700▪ &fСила &cIII"),
                        color(" &#FFB700▪ &fСкорость &bIII"),
                        color(" &#FFB700▪ &fРегенерация &dI"),
                        "",
                        color("&cПроклятие утраты")
                ));
                meta.addEnchant(Enchantment.VANISHING_CURSE, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, "gnev_zevsa");
                // Привязка текстуры из NosmiRP (1.21.4)
                meta.setItemModel(new NamespacedKey("nosmi", "gnev_zevsa"));
                item.setItemMeta(meta);
            }
            return item;
        }

        if (id.equalsIgnoreCase("amulet_berserka")) {
            ItemStack item = new ItemStack(Material.TOTEM_OF_UNDYING, amount);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(color("&#FF3B3B&l🩸 Амулет Берсерка 🩸"));
                meta.setLore(Arrays.asList(
                        color("&8Древний Талисман"),
                        "",
                        color("&#FFB8B8Пока находится во &cвторой руке&7:"),
                        color(" &#FF5555▪ &fЗдоровье: &c+4 ❤"),
                        color(" &#FF5555▪ &fУрон: &6+2 ⚔"),
                        color(" &#FF5555▪ &fБроня: &b+1 🛡"),
                        ""
                ));
                // Атрибуты работают строго во второй руке (OFFHAND)
                meta.addAttributeModifier(Attribute.MAX_HEALTH, new AttributeModifier(
                        new NamespacedKey(this, "berserk_hp"), 4.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.OFFHAND
                ));
                meta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(
                        new NamespacedKey(this, "berserk_dmg"), 2.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.OFFHAND
                ));
                meta.addAttributeModifier(Attribute.ARMOR, new AttributeModifier(
                        new NamespacedKey(this, "berserk_armor"), 1.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.OFFHAND
                ));
                meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, "amulet_berserka");
                // Привязка текстуры из NosmiRP (1.21.4)
                meta.setItemModel(new NamespacedKey("nosmi", "amulet_berserka"));
                item.setItemMeta(meta);
            }
            return item;
        }

        return null;
    }

    private String getCustomId(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(itemKey, PersistentDataType.STRING);
    }

    // Запрещаем использовать кастомные предметы в крафтах и ставить как блоки
    @EventHandler
    public void onCraft(PrepareItemCraftEvent e) {
        for (ItemStack item : e.getInventory().getMatrix()) {
            if (getCustomId(item) != null) {
                e.getInventory().setResult(null);
                return;
            }
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        if (getCustomId(e.getItemInHand()) != null) {
            e.setCancelled(true);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 3 || !args[0].equalsIgnoreCase("give")) {
            sender.sendMessage(color("&#FFB700Использование: &f/nitems give <ник> <gnev_zevsa|amulet_berserka> [кол-во]"));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(color("&cИгрок &f" + args[1] + " &cне в сети!"));
            return true;
        }

        int amount = 1;
        if (args.length >= 4) {
            try {
                amount = Math.max(1, Math.min(64, Integer.parseInt(args[3])));
            } catch (NumberFormatException ignored) {
            }
        }

        ItemStack item = createItem(args[2], amount);
        if (item == null) {
            sender.sendMessage(color("&cНеизвестный предмет! Доступны: &fgnev_zevsa, amulet_berserka"));
            return true;
        }

        target.getInventory().addItem(item);
        sender.sendMessage(color("&#55FF55Выдано: &f" + item.getItemMeta().getDisplayName() + " &7(x" + amount + ") &aигроку &f" + target.getName()));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Collections.singletonList("give");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            List<String> players = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) players.add(p.getName());
            return players;
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            return Arrays.asList("gnev_zevsa", "amulet_berserka");
        }
        if (args.length == 4 && args[0].equalsIgnoreCase("give")) {
            return Arrays.asList("1", "5", "16", "64");
        }
        return Collections.emptyList();
    }

    private String color(String text) {
        Matcher matcher = HEX.matcher(text);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(buffer, ChatColor.of("#" + matcher.group(1)).toString());
        }
        matcher.appendTail(buffer);
        return ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }
}
