package me.remag501.listener;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import me.remag501.power.PowerType;
import me.remag501.power.ability.Ability;
import me.remag501.power.ability.AbilityItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class AbilityItemGuardListenerTest {

    private ServerMock server;
    private PlayerMock player;
    private final AbilityItemGuardListener listener = new AbilityItemGuardListener();

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        server.addSimpleWorld("world");
        player = server.addPlayer();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static ItemStack abilityItem(String id) {
        for (PowerType type : PowerType.values()) {
            for (Ability ability : type.getAbilities()) {
                if (ability.getId().equals(id)) {
                    return AbilityItemBuilder.buildAbilityHotbarItem(ability, 0);
                }
            }
        }
        throw new IllegalArgumentException(id);
    }

    @Test
    void abilityGoldenAppleCannotBeEaten() {
        ItemStack apple = abilityItem("city_breaker_mode");
        PlayerItemConsumeEvent event = new PlayerItemConsumeEvent(player, apple, EquipmentSlot.HAND);
        listener.onConsume(event);
        assertTrue(event.isCancelled());
    }

    @Test
    void normalFoodIsUntouched() {
        PlayerItemConsumeEvent event = new PlayerItemConsumeEvent(player, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE), EquipmentSlot.HAND);
        listener.onConsume(event);
        assertFalse(event.isCancelled());
    }

    @Test
    void abilityTotemDoesNotResurrect() {
        player.getInventory().setItemInMainHand(abilityItem("blood_frenzy"));
        EntityResurrectEvent event = new EntityResurrectEvent(player, EquipmentSlot.HAND);
        listener.onResurrect(event);
        assertTrue(event.isCancelled());
    }

    @Test
    void abilityItemsCannotBeDropped() {
        Item dropped = player.getWorld().dropItem(player.getLocation(), abilityItem("predator_lock"));
        PlayerDropItemEvent event = new PlayerDropItemEvent(player, dropped);
        listener.onDrop(event);
        assertTrue(event.isCancelled());
    }

    @Test
    void abilityItemsCannotBeSwappedToTheOffHand() {
        PlayerSwapHandItemsEvent event = new PlayerSwapHandItemsEvent(player, new ItemStack(Material.AIR), abilityItem("dash"));
        listener.onSwapHands(event);
        assertTrue(event.isCancelled());
    }
}
