package dev.zarthxz.trimforge;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

public final class TrimService {

    private TrimService() {}

    public static boolean isArmor(Material material) {
        if (material == null) return false;
        String name = material.name();
        return name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE")
                || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS");
    }

    public static boolean isValidForSlot(ItemStack item, int slot, int armorSlot, int templateSlot, int materialSlot) {
        if (item == null || item.getType().isAir()) return false;
        if (slot == armorSlot) return isArmor(item.getType());
        if (slot == templateSlot) return patternFromTemplate(item) != null;
        if (slot == materialSlot) return trimMaterialFromItem(item) != null;
        return false;
    }

    public static TrimPattern patternFromTemplate(ItemStack template) {
        if (template == null || template.getType().isAir()) return null;
        String suffix = "_ARMOR_TRIM_SMITHING_TEMPLATE";
        String materialName = template.getType().name();
        if (!materialName.endsWith(suffix)) return null;
        String key = materialName.substring(0, materialName.length() - suffix.length()).toLowerCase();
        return Registry.TRIM_PATTERN.get(NamespacedKey.minecraft(key));
    }

    public static TrimMaterial trimMaterialFromItem(ItemStack item) {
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

    public static int craftableAmount(ItemStack armor, ItemStack template, ItemStack materialItem,
                                      boolean consumeItems, boolean consumeTemplate, boolean consumeMaterial,
                                      boolean allowStackCraft, int maxStackCraft) {
        if (armor == null || armor.getType().isAir() || !isArmor(armor.getType())) return 0;
        if (template == null || template.getType().isAir() || patternFromTemplate(template) == null) return 0;
        if (materialItem == null || materialItem.getType().isAir() || trimMaterialFromItem(materialItem) == null) return 0;

        int amount = armor.getAmount();
        if (consumeItems && consumeTemplate) amount = Math.min(amount, template.getAmount());
        if (consumeItems && consumeMaterial) amount = Math.min(amount, materialItem.getAmount());
        if (!allowStackCraft) return Math.min(amount, 1);
        if (maxStackCraft > 0) amount = Math.min(amount, maxStackCraft);
        return Math.max(amount, 0);
    }

    public static ItemStack createTrimmedArmor(ItemStack armor, ItemStack template, ItemStack materialItem, int amount) {
        if (armor == null || armor.getType().isAir() || !isArmor(armor.getType())) return null;
        if (template == null || template.getType().isAir()) return null;
        if (materialItem == null || materialItem.getType().isAir()) return null;
        if (amount <= 0) return null;

        TrimPattern pattern = patternFromTemplate(template);
        TrimMaterial trimMaterial = trimMaterialFromItem(materialItem);
        if (pattern == null || trimMaterial == null) return null;

        ItemStack result = armor.clone();
        result.setAmount(amount);
        if (!(result.getItemMeta() instanceof ArmorMeta meta)) return null;
        meta.setTrim(new ArmorTrim(trimMaterial, pattern));
        result.setItemMeta(meta);
        return result;
    }
}