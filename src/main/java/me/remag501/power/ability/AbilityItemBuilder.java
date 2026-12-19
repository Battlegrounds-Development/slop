package me.remag501.power.ability;

import me.remag501.power.PowerType;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

/**
 * Utility class for creating ability item representations in the inventory.
 */
public class AbilityItemBuilder {

    /** PDC key holding the ability id on every hotbar ability item slop hands out. */
    public static final NamespacedKey ABILITY_ID_KEY = new NamespacedKey("slop", "ability_id");

    static final int HOTBAR_MODEL_BASE = 2000;
    static final int HOTBAR_SIZE = 9;
    private static final String ACTIVATE_LORE = ChatColor.GREEN + "Right-click to activate";

    public static ItemStack buildAbilityItem(Ability ability, int hotbarSlot) {
        ItemStack item = new ItemStack(ability.getItemMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        meta.setDisplayName(ChatColor.LIGHT_PURPLE + ability.getDisplayName());
        meta.setLore(List.of(
                ChatColor.GRAY + ability.getDescription(),
                "",
                ChatColor.AQUA + "Slot: " + (hotbarSlot + 1),
                ChatColor.AQUA + "Cooldown: " + ability.getCooldownSeconds() + "s",
                "",
                ChatColor.YELLOW + "Place in hotbar to bind"
        ));

        meta.setCustomModelData(1000 + hotbarSlot);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack buildAbilityHotbarItem(Ability ability, int hotbarSlot) {
        ItemStack item = new ItemStack(ability.getItemMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        meta.setDisplayName(ChatColor.LIGHT_PURPLE + ability.getDisplayName());
        meta.setLore(List.of(
                ChatColor.GRAY + ability.getDescription(),
                ChatColor.AQUA + "Cooldown: " + ability.getCooldownSeconds() + "s",
                "",
                ACTIVATE_LORE
        ));

        // Custom model data is kept for the resource pack; identity comes from the PDC tag.
        meta.setCustomModelData(HOTBAR_MODEL_BASE + hotbarSlot);
        meta.getPersistentDataContainer().set(ABILITY_ID_KEY, PersistentDataType.STRING, ability.getId());
        item.setItemMeta(meta);
        return item;
    }

    /**
     * Returns true if the item is a slop hotbar ability item.
     *
     * <p>Items are recognised by their PDC tag. Items handed out before the tag existed are
     * still recognised, but only when the custom model data, the material and the
     * "Right-click to activate" lore all match an ability, so items from other plugins
     * (Oraxen and friends also use custom model data) are never mistaken for ability items.
     */
    public static boolean isAbilityItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(ABILITY_ID_KEY, PersistentDataType.STRING)) {
            return true;
        }
        return isLegacyAbilityItem(item.getType(), meta);
    }

    private static boolean isLegacyAbilityItem(Material material, ItemMeta meta) {
        if (!meta.hasCustomModelData()) {
            return false;
        }
        int model = meta.getCustomModelData();
        if (model < HOTBAR_MODEL_BASE || model >= HOTBAR_MODEL_BASE + HOTBAR_SIZE) {
            return false;
        }
        List<String> lore = meta.getLore();
        if (lore == null || !lore.contains(ACTIVATE_LORE)) {
            return false;
        }
        for (PowerType type : PowerType.values()) {
            for (Ability ability : type.getAbilities()) {
                if (ability.getItemMaterial() == material) {
                    return true;
                }
            }
        }
        return false;
    }
}
