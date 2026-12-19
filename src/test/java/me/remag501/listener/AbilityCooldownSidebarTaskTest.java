package me.remag501.listener;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import me.remag501.power.PowerManager;
import me.remag501.power.PowerType;
import org.bukkit.Bukkit;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Scoreboard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class AbilityCooldownSidebarTaskTest {

    private ServerMock server;
    private PowerManager powers;
    private AbilityCooldownSidebarTask task;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        powers = new PowerManager(null);
        task = new AbilityCooldownSidebarTask(powers);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Scoreboard main() {
        return Bukkit.getScoreboardManager().getMainScoreboard();
    }

    @Test
    void eachPlayerWithAbilitiesGetsTheirOwnSidebar() {
        PlayerMock a = server.addPlayer();
        PlayerMock b = server.addPlayer();
        powers.bindAbility(a, PowerType.SPEEDSTER.getAbilities().get(0), 0);
        powers.bindAbility(b, PowerType.TITAN.getAbilities().get(0), 0);

        task.run();

        assertNotSame(main(), a.getScoreboard());
        assertNotSame(main(), b.getScoreboard());
        assertNotSame(a.getScoreboard(), b.getScoreboard());
        assertNotNull(a.getScoreboard().getObjective(DisplaySlot.SIDEBAR));
        assertNull(main().getObjective("slop_cd"), "the shared main scoreboard must not get the objective");
    }

    @Test
    void playerWithoutAbilitiesDoesNotClearSomeoneElsesSidebar() {
        PlayerMock withPower = server.addPlayer();
        server.addPlayer(); // no power
        powers.bindAbility(withPower, PowerType.SPEEDSTER.getAbilities().get(0), 0);

        task.run();

        assertNotNull(withPower.getScoreboard().getObjective("slop_cd"));
    }

    @Test
    void clearingAbilitiesAndDisablingRestoresTheMainScoreboard() {
        PlayerMock a = server.addPlayer();
        PlayerMock b = server.addPlayer();
        powers.bindAbility(a, PowerType.SPEEDSTER.getAbilities().get(0), 0);
        powers.bindAbility(b, PowerType.SPEEDSTER.getAbilities().get(0), 0);
        task.run();

        powers.unbindAbility(a, 0);
        task.run();
        assertSame(main(), a.getScoreboard());

        task.restoreScoreboards();
        assertSame(main(), b.getScoreboard());
    }
}
