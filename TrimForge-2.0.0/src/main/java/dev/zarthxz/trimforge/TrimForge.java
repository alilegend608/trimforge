package dev.zarthxz.trimforge;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class TrimForge extends JavaPlugin implements Listener, TabExecutor {

    private static final int GUI_SIZE = 54;
    private static final int DEFAULT_ARMOR_SLOT = 20;
    private static final int DEFAULT_TEMPLATE_SLOT = 22;
    private static final int DEFAULT_MATERIAL_SLOT = 24;
    private static final int DEFAULT_RESULT_SLOT = 40;
    private static final int DEFAULT_CLEAR_SLOT = 49;
    private static final int DEFAULT_CLOSE_SLOT = 53;
    private static final int DEFAULT_FOOTER_SLOT = 51;

    private File settingsFile;
    private YamlConfiguration settings;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    @Override
    public void onEnable() {
        printBanner();
        createSettingsFile();
        loadSettings();
        Objects.requireNonNull(getCommand("trim"), "Command 'trim' is missing from plugin.yml").setExecutor(this);
        Objects.requireNonNull(getCommand("trim")).setTabCompleter(this);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("TrimForge v" + getDescription().getVersion() + " enabled | Powered By zArthxz");
    }

    @Override
    public void onDisable() {
        cooldowns.clear();
        getLogger().info("TrimForge disabled.");
    }

    private void printBanner() {
        getLogger().info("----------------------------------------");
        getLogger().info("  TrimForge v" + getDescription().getVersion());
        getLogger().info("  Powered By zArthxz");
        getLogger().info("----------------------------------------");
    }

    private void createSettingsFile() {
        File configFolder = new File(getDataFolder(), "config");
        if (!configFolder.exists() && !configFolder.mkdirs()) {
            getLogger().severe("Could not create config directory.");
        }
        settingsFile = new File(configFolder, "config.yml");
        if (!settingsFile.exists()) {
            saveResource("config/config.yml", false);
        }
    }

    private void loadSettings() {
        if (settingsFile == null) createSettingsFile();
        settings = YamlConfiguration.loadConfiguration(settingsFile);
    }

    private boolean hasAdminPermission(CommandSender sender) {
        return sender.hasPermission("trimforge.admin") || sender.hasPermission("trimforge.reload");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                send(sender, "players-only");
                return true;
            }
            if (getBoolean("settings.require-permission", true) && !player.hasPermission("trimforge.use")) {
                send(player, "no-permission");
                return true;
            }
            openWorkshop(player);
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "reload" -> {
                if (!hasAdminPermission(sender)) { send(sender, "no-permission"); return true; }
                loadSettings();
                send(sender, "config-reloaded");
                return true;
            }
            case "help" -> { sendHelp(sender); return true; }
            case "version", "info" -> {
                send(sender, "version", Map.of("version", getDescription().getVersion()));
                return true;
            }
            case "open" -> {
                if (!hasAdminPermission(sender) && !sender.hasPermission("trimforge.open.other")) {
                    send(sender, "no-permission");
                    return true;
                }
                if (args.length < 2) { send(sender, "usage"); return true; }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) { send(sender, "player-not-found", Map.of("player", args[1])); return true; }
                openWorkshop(target);
                send(sender, "opened-for-player", Map.of("player", target.getName()));
                return true;
            }
            default -> { send(sender, "help"); return true; }
        }
    }

    private void sendHelp(CommandSender sender) {
        send(sender, "help");
        sendRaw(sender, "&7/trim &8- &fOpen the TrimForge workshop");
        sendRaw(sender, "&7/trim reload &8- &fReload configuration &8(Admin)");
        sendRaw(sender, "&7/trim open <player> &8- &fOpen workshop for a player &8(Admin)");
        sendRaw(sender, "&7/trim version &8- &fShow version | Powered By &6zArthxz");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> suggestions = new ArrayList<>();
            if (hasAdminPermission(sender)) suggestions.add("reload");
            suggestions.add("help");
            suggestions.add("version");
            if (hasAdminPermission(sender) || sender.hasPermission("trimforge.open.other")) suggestions.add("open");
            return suggestions.stream().filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase())).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("open")) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase())).toList();
        }
        return List.of();
    }

    private void openWorkshop(Player player) {
        int[] slots = getGuiSlots();
        GuiHolder holder = new GuiHolder();
        Inventory inventory = Bukkit.createInventory(holder, GUI_SIZE, color(getString("gui.title", "&8✦ &6&lTRIMFORGE &8✦")));
        holder.setInventory(inventory);

        Material fill = Material.matchMaterial(getString("gui.fill-material", "GRAY_STAINED_GLASS_PANE"));
        if (fill == null || !fill.isItem()) fill = Material.GRAY_STAINED_GLASS_PANE;
        ItemStack pane = createItem(fill, " ", List.of());
        for (int slot = 0; slot < GUI_SIZE; slot++) inventory.setItem(slot, pane);

        inventory.setItem(slots[0], null);
        inventory.setItem(slots[1], null);
        inventory.setItem(slots[2], null);

        Set<Integer> reserved = new HashSet<>(List.of(slots[0], slots[1], slots[2], slots[3], slots[4], slots[5]));
        if (slots[6] >= 0) reserved.add(slots[6]);

        if (!reserved.contains(11)) inventory.setItem(11, createItem(Material.NETHERITE_CHESTPLATE, "&6&l① ARMOR", List.of("&7Place a helmet, chestplate,", "&7leggings or boots below.")));
        if (!reserved.contains(13)) inventory.setItem(13, createItem(Material.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE, "&b&l② TRIM PATTERN", List.of("&7Place any vanilla trim", "&7smithing template below.")));
        if (!reserved.contains(15)) inventory.setItem(15, createItem(Material.AMETHYST_SHARD, "&d&l③ TRIM MATERIAL", List.of("&7Choose the color/material", "&7for your armor trim.")));
        if (!reserved.contains(31)) inventory.setItem(31, createItem(Material.SMITHING_TABLE, "&e&lFORGE RESULT", List.of("&7Click the preview to craft.", "&7Shift-click to craft all.")));

        inventory.setItem(slots[3], barrier(getMessage("invalid-inputs", Map.of())));
        inventory.setItem(slots[4], createItem(Material.BUCKET, "&c&lCLEAR INPUTS", List.of("&7Return all items from", "&7the three input slots.")));
        inventory.setItem(slots[5], createItem(Material.OAK_DOOR, "&c&lCLOSE", List.of("&7Close the workshop.")));

        if (slots[6] >= 0) {
            Material footerMaterial = Material.matchMaterial(getString("gui.footer-item", "PAPER"));
            if (footerMaterial == null || !footerMaterial.isItem()) footerMaterial = Material.PAPER;
            List<String> footerLore = getStringList("gui.footer-lore");
            if (footerLore.isEmpty()) footerLore = List.of("&7Premium Armor Trim Workshop", "&8Version " + getDescription().getVersion());
            inventory.setItem(slots[6], createItem(footerMaterial, getString("gui.footer-name", "&8Powered By &6zArthxz"), footerLore));
        }

        player.openInventory(inventory);
        playSound(player, "sounds.open", Sound.BLOCK_ENDER_CHEST_OPEN);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof GuiHolder)) return;
        int[] slots = getGuiSlots();
        int rawSlot = event.getRawSlot();
        if (rawSlot < 0) return;

        if (rawSlot == slots[3]) {
            event.setCancelled(true);
            if (!(event.getWhoClicked() instanceof Player player)) return;
            boolean craftAll = event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT;
            if (!craftAll && event.getClick() != ClickType.LEFT && event.getClick() != ClickType.RIGHT) return;
            Bukkit.getScheduler().runTask(this, () -> craft(player, top, craftAll));
            return;
        }
        if (rawSlot == slots[4]) {
            event.setCancelled(true);
            if (event.getWhoClicked() instanceof Player player) Bukkit.getScheduler().runTask(this, () -> clearInputs(player, top));
            return;
        }
        if (rawSlot == slots[5]) {
            event.setCancelled(true);
            Bukkit.getScheduler().runTask(this, () -> event.getWhoClicked().closeInventory());
            return;
        }
        if (rawSlot < top.getSize()) {
            if (!isInputSlot(rawSlot, slots)) { event.setCancelled(true); return; }
            if (event.getClick() != ClickType.LEFT && event.getClick() != ClickType.RIGHT) { event.setCancelled(true); return; }
            ItemStack cursor = event.getCursor();
            if (cursor != null && !cursor.getType().isAir() && !TrimService.isValidForSlot(cursor, rawSlot, slots[0], slots[1], slots[2])) {
                event.setCancelled(true);
                return;
            }
            refreshNextTick(top);
            return;
        }
        if (event.isShiftClick()) event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof GuiHolder)) return;
        int[] slots = getGuiSlots();
        ItemStack cursor = event.getOldCursor();
        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < top.getSize()) {
                if (!isInputSlot(rawSlot, slots) || cursor == null || cursor.getType().isAir()
                        || !TrimService.isValidForSlot(cursor, rawSlot, slots[0], slots[1], slots[2])) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
        refreshNextTick(top);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof GuiHolder)) return;
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!getBoolean("settings.return-items-on-close", true)) return;
        giveBackInputs(player, event.getInventory());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        cooldowns.remove(event.getPlayer().getUniqueId());
    }

    private void craft(Player player, Inventory inventory, boolean craftAll) {
        int[] slots = getGuiSlots();
        int cooldownSeconds = getInt("settings.cooldown-seconds", 0);
        if (cooldownSeconds > 0) {
            long last = cooldowns.getOrDefault(player.getUniqueId(), 0L);
            long remaining = (cooldownSeconds * 1000L) - (System.currentTimeMillis() - last);
            if (remaining > 0) {
                send(player, "cooldown", Map.of("seconds", String.valueOf((remaining + 999) / 1000)));
                playSound(player, "sounds.error", Sound.ENTITY_VILLAGER_NO);
                return;
            }
        }
        int maxAmount = previewAmount(inventory, slots);
        if (maxAmount <= 0) {
            inventory.setItem(slots[3], barrier(getMessage("invalid-inputs", Map.of())));
            send(player, "invalid-inputs");
            playSound(player, "sounds.error", Sound.ENTITY_VILLAGER_NO);
            return;
        }
        int amount = craftAll ? maxAmount : 1;
        ItemStack result = TrimService.createTrimmedArmor(inventory.getItem(slots[0]), inventory.getItem(slots[1]), inventory.getItem(slots[2]), amount);
        if (result == null) {
            inventory.setItem(slots[3], barrier(getMessage("invalid-inputs", Map.of())));
            send(player, "invalid-inputs");
            return;
        }
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(result.clone());
        if (!leftovers.isEmpty()) {
            int leftoverAmount = 0;
            for (ItemStack leftover : leftovers.values()) leftoverAmount += leftover.getAmount();
            int addedAmount = amount - leftoverAmount;
            if (addedAmount <= 0) { send(player, "inventory-full"); playSound(player, "sounds.error", Sound.ENTITY_VILLAGER_NO); return; }
            amount = addedAmount;
        }
        consume(inventory, slots[0], amount);
        if (getBoolean("settings.consume-items", true)) {
            if (getBoolean("settings.consume-template", true)) consume(inventory, slots[1], amount);
            if (getBoolean("settings.consume-material", true)) consume(inventory, slots[2], amount);
        }
        cooldowns.put(player.getUniqueId(), System.currentTimeMillis());
        refreshResult(inventory);
        if (amount > 1) send(player, "crafted-multiple", Map.of("amount", String.valueOf(amount)));
        else send(player, "crafted");
        playSound(player, "sounds.craft", Sound.BLOCK_SMITHING_TABLE_USE);
    }

    private void clearInputs(Player player, Inventory inventory) {
        giveBackInputs(player, inventory);
        refreshResult(inventory);
        send(player, "items-returned");
        playSound(player, "sounds.clear", Sound.BLOCK_CHEST_CLOSE);
    }

    private void giveBackInputs(Player player, Inventory inventory) {
        int[] slots = getGuiSlots();
        for (int slot : new int[]{slots[0], slots[1], slots[2]}) {
            ItemStack item = inventory.getItem(slot);
            if (item == null || item.getType().isAir()) continue;
            Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item.clone());
            leftovers.values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
            inventory.setItem(slot, null);
        }
    }

    private int previewAmount(Inventory inventory, int[] slots) {
        return TrimService.craftableAmount(inventory.getItem(slots[0]), inventory.getItem(slots[1]), inventory.getItem(slots[2]),
                getBoolean("settings.consume-items", true), getBoolean("settings.consume-template", true), getBoolean("settings.consume-material", true),
                getBoolean("settings.allow-stack-craft", true), getInt("settings.max-stack-craft", 16));
    }

    private void refreshNextTick(Inventory inventory) {
        Bukkit.getScheduler().runTask(this, () -> { if (inventory.getHolder() instanceof GuiHolder) refreshResult(inventory); });
    }

    private void refreshResult(Inventory inventory) {
        int[] slots = getGuiSlots();
        int amount = previewAmount(inventory, slots);
        ItemStack preview = amount > 0 ? TrimService.createTrimmedArmor(inventory.getItem(slots[0]), inventory.getItem(slots[1]), inventory.getItem(slots[2]), amount) : null;
        inventory.setItem(slots[3], preview == null ? barrier(getMessage("invalid-inputs", Map.of())) : preview);
    }

    private void consume(Inventory inventory, int slot, int amount) {
        ItemStack item = inventory.getItem(slot);
        if (item == null || item.getType().isAir() || amount <= 0) return;
        int remaining = item.getAmount() - amount;
        if (remaining <= 0) inventory.setItem(slot, null);
        else item.setAmount(remaining);
    }

    private boolean isInputSlot(int slot, int[] slots) { return slot == slots[0] || slot == slots[1] || slot == slots[2]; }

    private int[] getGuiSlots() {
        int[] defaults = {DEFAULT_ARMOR_SLOT, DEFAULT_TEMPLATE_SLOT, DEFAULT_MATERIAL_SLOT, DEFAULT_RESULT_SLOT, DEFAULT_CLEAR_SLOT, DEFAULT_CLOSE_SLOT, DEFAULT_FOOTER_SLOT};
        int[] values = {getSlot("gui.armor-slot", defaults[0]), getSlot("gui.template-slot", defaults[1]), getSlot("gui.material-slot", defaults[2]), getSlot("gui.result-slot", defaults[3]), getSlot("gui.clear-slot", defaults[4]), getSlot("gui.close-slot", defaults[5]), getSlot("gui.footer-slot", defaults[6])};
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < 6; i++) {
            if (!seen.add(values[i])) { getLogger().warning("Duplicate GUI slot in config. Using defaults."); return defaults.clone(); }
        }
        return values;
    }

    private int getSlot(String path, int fallback) {
        if (settings == null) return fallback;
        int value = settings.getInt(path, fallback);
        return value >= 0 && value < GUI_SIZE ? value : fallback;
    }

    private ItemStack barrier(String description) { return createItem(Material.BARRIER, "&c&lNOT READY", List.of("&7" + ChatColor.stripColor(color(description)))); }

    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) { meta.setDisplayName(color(name)); if (lore != null && !lore.isEmpty()) meta.setLore(lore.stream().map(this::color).toList()); item.setItemMeta(meta); }
        return item;
    }

    private void send(CommandSender sender, String key) { send(sender, key, Map.of()); }

    private void send(CommandSender sender, String key, Map<String, String> placeholders) {
        sender.sendMessage(color(getString("messages.prefix", "&8[&6TrimForge&8] &r") + getMessage(key, placeholders)));
    }

    private void sendRaw(CommandSender sender, String raw) { sender.sendMessage(color(getString("messages.prefix", "&8[&6TrimForge&8] &r") + raw)); }

    private String getMessage(String key, Map<String, String> placeholders) {
        String message = getString("messages." + key, "&cMissing: " + key);
        if (placeholders != null) for (Map.Entry<String, String> e : placeholders.entrySet()) message = message.replace("{" + e.getKey() + "}", e.getValue());
        return message;
    }

    private String getString(String path, String fallback) { return settings == null ? fallback : settings.getString(path, fallback); }
    private boolean getBoolean(String path, boolean fallback) { return settings == null ? fallback : settings.getBoolean(path, fallback); }
    private int getInt(String path, int fallback) { return settings == null ? fallback : settings.getInt(path, fallback); }
    private double getDouble(String path, double fallback) { return settings == null ? fallback : settings.getDouble(path, fallback); }
    private List<String> getStringList(String path) { return settings == null ? List.of() : settings.getStringList(path); }

    private void playSound(Player player, String path, Sound fallback) {
        if (!getBoolean("settings.play-sounds", true)) return;
        String name = getString(path, fallback.name());
        Sound sound;
        try { sound = Sound.valueOf(name.toUpperCase()); } catch (Exception e) { sound = fallback; }
        player.playSound(player.getLocation(), sound, (float) getDouble("sounds.volume", 0.7), (float) getDouble("sounds.pitch", 1.15));
    }

    private String color(String text) { return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text); }
}