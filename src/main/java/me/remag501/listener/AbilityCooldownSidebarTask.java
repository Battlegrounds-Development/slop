package me.remag501.listener;

import me.remag501.power.PowerManager;
import me.remag501.power.ability.Ability;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Updates a sidebar scoreboard with bound ability cooldowns.
 *
 * <p>A sidebar belongs to a scoreboard, not to a player, and every player starts on the
 * server's main scoreboard. Writing the objective there showed one shared sidebar to
 * everybody: each player's update overwrote the last, so everyone saw whichever player was
 * processed last, and a player without a power unregistered the sidebar for everyone. Players
 * on the main scoreboard now get a private scoreboard while they have abilities bound.
 */
public class AbilityCooldownSidebarTask extends BukkitRunnable {

    private static final String OBJECTIVE_ID = "slop_cd";
    private final PowerManager powerManager;

    /** Private scoreboards this task created, by player. */
    private final Map<UUID, Scoreboard> ownedBoards = new HashMap<>();

    public AbilityCooldownSidebarTask(PowerManager powerManager) {
        this.powerManager = powerManager;
    }

    @Override
    public void run() {
        // Forget players who logged out.
        ownedBoards.keySet().removeIf(id -> Bukkit.getPlayer(id) == null);
        for (Player player : Bukkit.getOnlinePlayers()) {
            updateSidebar(player);
        }
    }

    /** Puts every player this task moved back on the main scoreboard. Call on disable. */
    public void restoreScoreboards() {
        Scoreboard main = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Map.Entry<UUID, Scoreboard> entry : ownedBoards.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player != null && player.getScoreboard() == entry.getValue()) {
                player.setScoreboard(main);
            }
        }
        ownedBoards.clear();
    }

    /**
     * The scoreboard to draw this player's sidebar on. Players on the shared main scoreboard
     * get a private one; a scoreboard another plugin gave the player is used as before.
     */
    private Scoreboard boardFor(Player player) {
        Scoreboard current = player.getScoreboard();
        if (current != Bukkit.getScoreboardManager().getMainScoreboard()) {
            return current;
        }
        Scoreboard own = Bukkit.getScoreboardManager().getNewScoreboard();
        ownedBoards.put(player.getUniqueId(), own);
        player.setScoreboard(own);
        return own;
    }

    private void updateSidebar(Player player) {
        if (!powerManager.hasBoundAbilities(player)) {
            clearSidebar(player);
            return;
        }

        Scoreboard scoreboard = boardFor(player);
        Objective objective = scoreboard.getObjective(OBJECTIVE_ID);
        if (objective == null) {
            objective = scoreboard.registerNewObjective(OBJECTIVE_ID, "dummy", ChatColor.DARK_AQUA + "Ability Cooldowns");
        }
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        resetObjectiveEntries(scoreboard, objective);

        List<Map.Entry<Integer, Ability>> entries = new ArrayList<>(powerManager.getBoundAbilities(player).entrySet());
        entries.sort(Comparator.comparingInt(Map.Entry::getKey));

        int score = entries.size();
        for (Map.Entry<Integer, Ability> entry : entries) {
            int slot = entry.getKey();
            Ability ability = entry.getValue();
            int remaining = powerManager.getRemainingCooldownSeconds(player, ability);

            String status = remaining > 0
                    ? ChatColor.RED + String.valueOf(remaining) + "s"
                    : ChatColor.GREEN + "READY";
            String line = ChatColor.AQUA + "[" + (slot + 1) + "] " + ChatColor.WHITE + ability.getDisplayName() + " " + status;

            // Scoreboard entries must be unique and <= 40 chars; append hidden color code key.
            String unique = trimToMax(line, 38) + String.valueOf(ChatColor.COLOR_CHAR) + Integer.toHexString(slot % 10);
            objective.getScore(unique).setScore(score--);
        }
    }

    private void resetObjectiveEntries(Scoreboard scoreboard, Objective objective) {
        for (String entry : scoreboard.getEntries()) {
            if (objective.getScore(entry).isScoreSet()) {
                scoreboard.resetScores(entry);
            }
        }
    }

    private String trimToMax(String value, int max) {
        if (value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }

    private void clearSidebar(Player player) {
        Scoreboard own = ownedBoards.remove(player.getUniqueId());
        if (own != null && player.getScoreboard() == own) {
            player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
            return;
        }
        Scoreboard scoreboard = player.getScoreboard();
        if (scoreboard == Bukkit.getScoreboardManager().getMainScoreboard()) {
            return; // never touch the shared board
        }
        Objective objective = scoreboard.getObjective(OBJECTIVE_ID);
        if (objective != null) {
            objective.unregister();
        }
    }
}
