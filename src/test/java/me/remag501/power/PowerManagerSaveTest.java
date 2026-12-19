package me.remag501.power;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.plugin.PluginMock;

class PowerManagerSaveTest {

    private ServerMock server;
    private PluginMock plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.createMockPlugin("slop");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private YamlConfiguration savedFile() {
        return YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "config.yml"));
    }

    @Test
    void powersAreWrittenAndCanBeLoadedBack() {
        PlayerMock player = server.addPlayer();
        PowerManager manager = new PowerManager(plugin);

        manager.setPower(player, PowerType.TITAN); // queues a background save
        manager.saveNow();                        // waits for it, then saves again

        assertEquals("TITAN", savedFile().getString("players." + player.getUniqueId()));
        assertFalse(new File(plugin.getDataFolder(), "config.yml.tmp").exists());

        plugin.reloadConfig();
        PowerManager reloaded = new PowerManager(plugin);
        reloaded.load();
        assertEquals(PowerType.TITAN, reloaded.getPower(player.getUniqueId()).orElseThrow());
    }

    @Test
    void clearingAPowerRemovesItFromTheFile() {
        PlayerMock player = server.addPlayer();
        PowerManager manager = new PowerManager(plugin);

        manager.setPower(player, PowerType.COSMIC);
        manager.clearPower(player);
        manager.saveNow();

        assertFalse(savedFile().contains("players." + player.getUniqueId()));
    }

    @Test
    void forgetSessionDropsBindingsButKeepsRunningCooldowns() {
        PlayerMock player = server.addPlayer();
        PowerManager manager = new PowerManager(plugin);
        manager.setPower(player, PowerType.SPEEDSTER);
        manager.triggerBoundAbility(player, 0); // Dash, 8 s cooldown

        manager.forgetSession(player.getUniqueId());

        assertFalse(manager.hasBoundAbilities(player));
        assertTrue(manager.getRemainingCooldownSeconds(player, PowerType.SPEEDSTER.getAbilities().get(0)) > 0,
                "relogging must not reset a running cooldown");
        manager.saveNow();
    }
}
