package me.remag501;

import me.remag501.command.PowerCommand;
import me.remag501.gui.PowerSelectionMenu;
import me.remag501.listener.AbilityCooldownSidebarTask;
import me.remag501.listener.AbilityHotbarListener;
import me.remag501.listener.PowerListener;
import me.remag501.power.PowerManager;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.plugin.java.JavaPlugin;

public class slop extends JavaPlugin {

    private PowerManager powerManager;
    private BukkitTask abilitySidebarTask;
    private AbilityCooldownSidebarTask abilitySidebar;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.powerManager = new PowerManager(this);
        this.powerManager.load();
        PowerSelectionMenu powerSelectionMenu = new PowerSelectionMenu(this.powerManager);

        if (getCommand("power") != null) {
            PowerCommand powerCommand = new PowerCommand(this.powerManager, powerSelectionMenu);
            getCommand("power").setExecutor(powerCommand);
            getCommand("power").setTabCompleter(powerCommand);
        } else {
            getLogger().severe("Command 'power' is missing from plugin.yml");
        }

        getServer().getPluginManager().registerEvents(new PowerListener(this.powerManager, powerSelectionMenu), this);
        getServer().getPluginManager().registerEvents(new AbilityHotbarListener(this.powerManager), this);
        this.abilitySidebar = new AbilityCooldownSidebarTask(this.powerManager);
        this.abilitySidebarTask = this.abilitySidebar.runTaskTimer(this, 0L, 20L);
        getLogger().info("slop enabled: superpowers are ready. [Pipeline Test]");
    }

    @Override
    public void onDisable() {
        if (this.abilitySidebarTask != null) {
            this.abilitySidebarTask.cancel();
            this.abilitySidebarTask = null;
        }
        if (this.abilitySidebar != null) {
            this.abilitySidebar.restoreScoreboards();
            this.abilitySidebar = null;
        }
        if (this.powerManager != null) {
            this.powerManager.save();
        }
        getLogger().info("slop disabled: powers saved.");
    }
}
