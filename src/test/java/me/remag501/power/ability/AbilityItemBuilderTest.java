package me.remag501.power.ability;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import me.remag501.power.PowerType;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

class AbilityItemBuilderTest {

    @BeforeEach
    void setUp() {
        MockBukkit.mock();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static ItemStack withModel(Material material, int model, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setCustomModelData(model);
        if (lore != null) {
            meta.setLore(lore);
        }
        item.setItemMeta(meta);
        return item;
    }

    @Test
    void recognisesItemsItBuilds() {
        Ability dash = PowerType.SPEEDSTER.getAbilities().get(0);
        assertTrue(AbilityItemBuilder.isAbilityItem(AbilityItemBuilder.buildAbilityHotbarItem(dash, 0)));
    }

    @Test
    void ignoresOtherPluginsItemsInTheSameCustomModelDataRange() {
        // e.g. an Oraxen item that happens to use custom model data 2003
        assertFalse(AbilityItemBuilder.isAbilityItem(withModel(Material.PAPER, 2003, List.of("Bandage"))));
        assertFalse(AbilityItemBuilder.isAbilityItem(withModel(Material.SUGAR, 2003, null)));
    }

    @Test
    void stillRecognisesUntaggedItemsFromBeforeTheTag() {
        ItemStack legacy = withModel(Material.SUGAR, 2000,
                List.of(ChatColor.GRAY + "desc", ChatColor.GREEN + "Right-click to activate"));
        assertTrue(AbilityItemBuilder.isAbilityItem(legacy));
    }

    @Test
    void ignoresPlainItems() {
        assertFalse(AbilityItemBuilder.isAbilityItem(new ItemStack(Material.SUGAR)));
        assertFalse(AbilityItemBuilder.isAbilityItem(null));
    }
}
