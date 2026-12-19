package me.remag501.power;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class AbilityCooldownTrackerPruneTest {

    @Test
    void pruneDropsExpiredCooldownsAndEmptyPlayers() {
        AbilityCooldownTracker tracker = new AbilityCooldownTracker();
        UUID player = UUID.randomUUID();
        tracker.markUsed(player, "dash", 0L, 5);
        tracker.markUsed(player, "blink", 0L, 20);

        tracker.pruneExpired(player, 10_000L);
        assertEquals(1, tracker.trackedPlayers());
        assertTrue(tracker.isOnCooldown(player, "blink", 10_000L));

        tracker.pruneExpired(player, 30_000L);
        assertEquals(0, tracker.trackedPlayers());
    }
}
