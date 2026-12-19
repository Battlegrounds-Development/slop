package me.remag501.listener;

import me.remag501.power.ability.AbilityItemBuilder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/**
 * Keeps ability hotbar items as ability buttons only.
 *
 * <p>Ability items are real items: an enchanted golden apple, a totem of undying, a trident,
 * netherite ingots and scrap, a nether star and so on. Without this listener players could eat,
 * throw or pop them, and move them out of the hotbar (drop, chest, death drops). Since
 * {@code /power clear} only removed them from the hotbar and choosing a power hands out a new
 * set, that was an unlimited source of those items.
 */
public class AbilityItemGuardListener implements Listener {

    private static boolean isAbility(ItemStack item) {
        return AbilityItemBuilder.isAbilityItem(item);
    }

    /** Right-click with an ability item in either hand never uses the item itself. */
    @EventHandler(priority = EventPriority.LOW)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (isAbility(event.getItem())) {
            event.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
            event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
        }
    }

    /** Stops putting ability items in item frames or feeding them to mobs. */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        ItemStack item = event.getPlayer().getInventory().getItem(event.getHand());
        if (isAbility(item)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        if (isAbility(event.getItem())) {
            event.setCancelled(true);
        }
    }

    /** The Blood Frenzy item is a totem of undying; it must not save the player from death. */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onResurrect(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        EquipmentSlot hand = event.getHand();
        if (hand != null && isAbility(player.getInventory().getItem(hand))) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (isAbility(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }

    /** Ability items are handed out again on respawn, so they never drop on death. */
    @EventHandler(priority = EventPriority.LOW)
    public void onDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(AbilityItemGuardListener::isAbility);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        if (isAbility(event.getMainHandItem()) || isAbility(event.getOffHandItem())) {
            event.setCancelled(true);
        }
    }

    /**
     * Ability items stay in the slot they were given. Bindings are per hotbar slot, so a
     * moved item would not move its ability anyway.
     */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (isAbility(event.getCurrentItem()) || isAbility(event.getCursor())) {
            event.setCancelled(true);
            return;
        }
        if (event.getClick() == ClickType.NUMBER_KEY && event.getHotbarButton() >= 0
                && isAbility(event.getWhoClicked().getInventory().getItem(event.getHotbarButton()))) {
            event.setCancelled(true);
            return;
        }
        if (event.getClick() == ClickType.SWAP_OFFHAND
                && isAbility(event.getWhoClicked().getInventory().getItemInOffHand())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (isAbility(event.getOldCursor())) {
            event.setCancelled(true);
        }
    }
}
