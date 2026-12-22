package com.example.testtrimgui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * TrimForge - premium armor trim workshop.
 * Original project upgraded and credited to zArthxz.
 */
public final class TrimForge extends JavaPlugin implements Listener, TabExecutor {
    private static final int GUI_SIZE = 54;
    private static final int ARMOR_SLOT = 20;
    private static final int TEMPLATE_SLOT = 22;
    private static final int MATERIAL_SLOT = 24;
    private static final int RESULT_SLOT = 40;
    private static final int CLEAR_SLOT = 49;
    private static final int CLOSE_SLOT = 53;

    private File settingsFile;
    private YamlConfiguration settings;

    @Override
    public void onEnable() {
        createSettingsFile();
        loadSettings();

        Objects.requireNonNull(getCommand("trim"), "Command 'trim' is missing from plugin.yml")
                .setExecutor(this);
        Objects.requireNonNull(getCommand("trim")).setTabCompleter(this);
        getServer().getPluginManager().registerEvents(this, this);

        getLogger().info("TrimForge v" + getDescription().getVersion() + " enabled. Credit: zArthxz.");
    }

    @Override
    public void onDisable() {
        getLogger().info("TrimForge disabled.");
    }

    private void createSettingsFile() {
        File configFolder = new File(getDataFolder(), "config");
        if (!configFolder.exists() && !configFolder.mkdirs()) {
            getLogger().severe("Could not create config directory: " + configFolder.getAbsolutePath());
        }
        settingsFile = new File(configFolder, "config.yml");
        if (!settingsFile.exists()) {
            saveResource("config/config.yml", false);
        }
    }

    private void loadSettings() {
        settings = YamlConfiguration.loadConfiguration(settingsFile);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("trimforge.admin")) {
                send(sender, "no-permission");
                return true;
            }
            loadSettings();
            send(sender, "config-reloaded");
            return true;
        }

        if (args.length > 0) {
            send(sender, "help");
            return true;
        }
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

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("trimforge.admin")) {
            String input = args[0].toLowerCase();
            return "reload".startsWith(input) ? List.of("reload") : List.of();
        }
        return List.of();
    }

    private void openWorkshop(Player player) {
        Inventory inventory = Bukkit.createInventory(new TrimHolder(), GUI_SIZE,
                color(getString("gui.title", "&8✦ &6&lTRIMFORGE &8✦")));

        Material fill = Material.matchMaterial(getString("gui.fill-material", "GRAY_STAINED_GLASS_PANE"));
        if (fill == null || !fill.isItem()) fill = Material.GRAY_STAINED_GLASS_PANE;
        ItemStack pane = createItem(fill, " ", List.of());
        for (int slot = 0; slot < GUI_SIZE; slot++) inventory.setItem(slot, pane);

        // Input slots are intentionally empty and accept only their matching item types.
        inventory.setItem(ARMOR_SLOT, null);
        inventory.setItem(TEMPLATE_SLOT, null);
        inventory.setItem(MATERIAL_SLOT, null);

        inventory.setItem(11, createItem(Material.NETHERITE_CHESTPLATE, "&6&l① ARMOR",
                List.of("&7Place a helmet, chestplate,", "&7leggings or boots below.")));
        inventory.setItem(13, createItem(Material.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE, "&b&l② TRIM PATTERN",
                List.of("&7Place any vanilla trim", "&7smithing template below.")));
        inventory.setItem(15, createItem(Material.AMETHYST_SHARD, "&d&l③ TRIM MATERIAL",
                List.of("&7Choose the color/material", "&7for your armor trim.")));
        inventory.setItem(31, createItem(Material.SMITHING_TABLE, "&e&lFORGE RESULT",
                List.of("&7Click the preview to craft.", "&8One of each input is used.")));
        inventory.setItem(RESULT_SLOT, barrier(getMessage("invalid-inputs")));
        inventory.setItem(CLEAR_SLOT, createItem(Material.BUCKET, "&c&lCLEAR INPUTS",
                List.of("&7Return all items from", "&7the three input slots.")));
        inventory.setItem(CLOSE_SLOT, createItem(Material.OAK_DOOR, "&c&lCLOSE",
                List.of("&7Close the workshop.")));

        player.openInventory(inventory);
        play(player, Sound.BLOCK_ENDER_CHEST_OPEN);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof TrimHolder)) return;

        int rawSlot = event.getRawSlot();
        if (rawSlot < 0) return;

        if (rawSlot == RESULT_SLOT) {
            event.setCancelled(true);
            if (!(event.getWhoClicked() instanceof Player player)) return;
            if (event.getClick() != ClickType.LEFT && event.getClick() != ClickType.RIGHT) return;
            Bukkit.getScheduler().runTask(this, () -> craft(player, top));
            return;
        }

        if (rawSlot == CLEAR_SLOT) {
            event.setCancelled(true);
            if (event.getWhoClicked() instanceof Player player) {
                Bukkit.getScheduler().runTask(this, () -> clearInputs(player, top));
            }
            return;
        }

        if (rawSlot == CLOSE_SLOT) {
            event.setCancelled(true);
            Bukkit.getScheduler().runTask(this, () -> event.getWhoClicked().closeInventory());
            return;
        }

        if (rawSlot < top.getSize()) {
            if (!isInputSlot(rawSlot)) {
                event.setCancelled(true);
                return;
            }

            // Restrict input interaction to normal clicks; this blocks hotbar swaps,
            // collect-to-cursor, drops and other inventory-action edge cases.
            if (event.getClick() != ClickType.LEFT && event.getClick() != ClickType.RIGHT) {
                event.setCancelled(true);
                return;
            }

            ItemStack cursor = event.getCursor();
            if (cursor != null && !cursor.getType().isAir() && !isValidForSlot(cursor, rawSlot)) {
                event.setCancelled(true);
                return;
            }
            refreshNextTick(top);
            return;
        }

        // Never allow shift-clicking player inventory items into the custom menu.
        if (event.isShiftClick()) event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof TrimHolder)) return;

        ItemStack cursor = event.getOldCursor();
        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < top.getSize()) {
                if (!isInputSlot(rawSlot) || cursor == null || cursor.getType().isAir()
                        || !isValidForSlot(cursor, rawSlot)) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
        refreshNextTick(top);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof TrimHolder)) return;
        if (!(event.getPlayer() instanceof Player player)) return;
        returnInputs(player, event.getInventory());
    }

    private void craft(Player player, Inventory inventory) {
        ItemStack armor = inventory.getItem(ARMOR_SLOT);
        ItemStack template = inventory.getItem(TEMPLATE_SLOT);
        ItemStack material = inventory.getItem(MATERIAL_SLOT);
        ItemStack result = createTrimmedArmor(armor, template, material);

        if (result == null) {
            inventory.setItem(RESULT_SLOT, barrier(getMessage("invalid-inputs")));
            send(player, "invalid-inputs");
            return;
        }

        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(result.clone());
        if (!leftovers.isEmpty()) {
            // The output is one item, so a non-empty leftovers map means nothing was inserted.
            send(player, "inventory-full");
            return;
        }

        if (getBoolean("settings.consume-items", true)) {
            consumeOne(inventory, ARMOR_SLOT);
            consumeOne(inventory, TEMPLATE_SLOT);
            consumeOne(inventory, MATERIAL_SLOT);
        }

        refreshResult(inventory);
        send(player, "crafted");
        play(player, Sound.BLOCK_SMITHING_TABLE_USE);
    }

    private ItemStack createTrimmedArmor(ItemStack armor, ItemStack template, ItemStack materialItem) {
        if (armor == null || armor.getType().isAir() || !isArmor(armor.getType())) return null;
        if (template == null || template.getType().isAir()) return null;
        if (materialItem == null || materialItem.getType().isAir()) return null;

        TrimPattern pattern = patternFromTemplate(template);
        TrimMaterial trimMaterial = trimMaterialFromItem(materialItem);
        if (pattern == null || trimMaterial == null) return null;

        ItemStack result = armor.clone();
        result.setAmount(1);
        if (!(result.getItemMeta() instanceof ArmorMeta meta)) return null;
        meta.setTrim(new ArmorTrim(trimMaterial, pattern));
        result.setItemMeta(meta);
        return result;
    }

    private TrimPattern patternFromTemplate(ItemStack template) {
        if (template == null || template.getType().isAir()) return null;
        String suffix = "_ARMOR_TRIM_SMITHING_TEMPLATE";
        String materialName = template.getType().name();
        if (!materialName.endsWith(suffix)) return null;

        String key = materialName.substring(0, materialName.length() - suffix.length()).toLowerCase();
        return Registry.TRIM_PATTERN.get(NamespacedKey.minecraft(key));
    }

    private TrimMaterial trimMaterialFromItem(ItemStack item) {
        if (item == null || item.getType().isAir()) return null;
        return switch (item.getType()) {
            case QUARTZ -> TrimMaterial.QUARTZ;
            case IRON_INGOT -> TrimMaterial.IRON;
            case NETHERITE_INGOT -> TrimMaterial.NETHERITE;
            case REDSTONE -> TrimMaterial.REDSTONE;
            case COPPER_INGOT -> TrimMaterial.COPPER;
            case GOLD_INGOT -> TrimMaterial.GOLD;
            case EMERALD -> TrimMaterial.EMERALD;
            case DIAMOND -> TrimMaterial.DIAMOND;
            case LAPIS_LAZULI -> TrimMaterial.LAPIS;
            case AMETHYST_SHARD -> TrimMaterial.AMETHYST;
            default -> null;
        };
    }

    private boolean isValidForSlot(ItemStack item, int slot) {
        if (item == null || item.getType().isAir()) return false;
        return switch (slot) {
            case ARMOR_SLOT -> isArmor(item.getType());
            case TEMPLATE_SLOT -> patternFromTemplate(item) != null;
            case MATERIAL_SLOT -> trimMaterialFromItem(item) != null;
            default -> false;
        };
    }

    private boolean isArmor(Material material) {
        String name = material.name();
        return name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE")
                || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS");
    }

    private boolean isInputSlot(int slot) {
        return slot == ARMOR_SLOT || slot == TEMPLATE_SLOT || slot == MATERIAL_SLOT;
    }

    private void refreshNextTick(Inventory inventory) {
        Bukkit.getScheduler().runTask(this, () -> {
            if (inventory.getHolder() instanceof TrimHolder) refreshResult(inventory);
        });
    }

    private void refreshResult(Inventory inventory) {
        ItemStack result = createTrimmedArmor(inventory.getItem(ARMOR_SLOT),
                inventory.getItem(TEMPLATE_SLOT), inventory.getItem(MATERIAL_SLOT));
        inventory.setItem(RESULT_SLOT, result == null ? barrier(getMessage("invalid-inputs")) : result);
    }

    private void clearInputs(Player player, Inventory inventory) {
        for (int slot : new int[]{ARMOR_SLOT, TEMPLATE_SLOT, MATERIAL_SLOT}) {
            ItemStack item = inventory.getItem(slot);
            if (item == null || item.getType().isAir()) continue;
            Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item.clone());
            if (!leftovers.isEmpty()) {
                // Never delete a player's input: overflow is safely dropped at their feet.
                leftovers.values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
            }
            inventory.setItem(slot, null);
        }
        refreshResult(inventory);
        send(player, "items-returned");
        play(player, Sound.BLOCK_CHEST_CLOSE);
    }

    private void returnInputs(Player player, Inventory inventory) {
        for (int slot : new int[]{ARMOR_SLOT, TEMPLATE_SLOT, MATERIAL_SLOT}) {
            ItemStack item = inventory.getItem(slot);
            if (item == null || item.getType().isAir()) continue;
            Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item.clone());
            if (!leftovers.isEmpty()) {
                // A closing GUI cannot retain items, so overflow must be dropped to avoid item loss.
                leftovers.values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
            }
            inventory.setItem(slot, null);
        }
    }

    private void consumeOne(Inventory inventory, int slot) {
        ItemStack item = inventory.getItem(slot);
        if (item == null || item.getType().isAir()) return;
        if (item.getAmount() <= 1) inventory.setItem(slot, null);
        else item.setAmount(item.getAmount() - 1);
    }

    private ItemStack barrier(String description) {
        return createItem(Material.BARRIER, "&c&lNOT READY", List.of("&7" + ChatColor.stripColor(color(description))));
    }

    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(name));
            if (!lore.isEmpty()) meta.setLore(lore.stream().map(this::color).toList());
            item.setItemMeta(meta);
        }
        return item;
    }

    private void send(CommandSender sender, String key) {
        sender.sendMessage(color(getString("messages.prefix", "&8[&6TrimForge&8] &r")
                + getMessage(key)));
    }

    private String getMessage(String key) {
        return getString("messages." + key, "&cMissing message: " + key);
    }

    private String getString(String path, String fallback) {
        return settings == null ? fallback : settings.getString(path, fallback);
    }

    private boolean getBoolean(String path, boolean fallback) {
        return settings == null ? fallback : settings.getBoolean(path, fallback);
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    private void play(Player player, Sound sound) {
        if (getBoolean("settings.play-sounds", true)) player.playSound(player.getLocation(), sound, 0.7f, 1.15f);
    }

    private static final class TrimHolder implements InventoryHolder {
        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
