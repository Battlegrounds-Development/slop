# slop gotchas

Line numbers are for `main` as of 2026-12-19. "Before #N" means the open PR fixes it.

- **No bundled `config.yml` (before #14).** `onEnable` calls `saveDefaultConfig()` (slop.java:19) but the jar has none, so on a fresh server Bukkit throws and slop doesn't enable. Avoid touching `src/main/resources/config.yml` while #14 is open.
- **Ability items are matched by custom model data 2000–2008 only (before #19).** `PowerManager.isAbilityHotbarItem` (PowerManager.java:301-307) and `AbilityHotbarListener` (AbilityHotbarListener.java:34-42). `reapplyPower` on every join/respawn clears matching hotbar items, deleting other plugins' items with that model data.
- **Ability items are real items (before #20).** Golden apple, totem, trident, netherite, nether star (`*Ability#getItemMaterial`). The right-click is cancelled only when the ability fires (AbilityHotbarListener.java:52), the off hand is ignored, and `/power clear` only removes hotbar copies (PowerManager.java:292-299), so items can be eaten, thrown, or farmed.
- **Shared sidebar (before #21).** `AbilityCooldownSidebarTask` draws on `player.getScoreboard()` (AbilityCooldownSidebarTask.java:43-49, 87-92), which is the server's main scoreboard for everyone, so all players see the last player's cooldowns and any player without abilities unregisters it for all.
- **Synchronous saves (before #22).** `setPower`/`clearPower` → `save()` → `saveConfig()` on the main thread (PowerManager.java:53-59, 72, 82); a crash mid-write can truncate `config.yml`.
- **Per-player maps never shrink (before #22).** `abilityBindings` and the cooldown tracker are `HashMap`s with no quit cleanup (PowerManager.java:28-30, AbilityCooldownTracker.java:10).
- **`config.yml` is the player data file.** `save()` rewrites the `players` section in the plugin's config (PowerManager.java:53-59); there's no separate data file.
- `ViltrumiteModeTracker` is static state (ViltrumiteModeTracker.java:14), so it survives a plugin reload.
- `/power ability` fires the **first ready** ability (`triggerAbility`, PowerManager.java:184-209), unlike right-clicking, which fires the ability bound to the held slot.
- The vanilla item cooldown set on success uses the base cooldown (AbilityHotbarListener.java:49-50), but Viltrumite's City-Breaker mode shortens the real one to ×0.55, so the two can disagree.
- Sidebar lines are trimmed to 38 chars plus a hidden colour suffix to stay unique (AbilityCooldownSidebarTask.java:66-68).
- Potion effects are infinite and hidden (`INFINITE_DURATION`, PowerManager.java:23, 252); `clearPowerEffects` removes every effect type any power uses, including ones from other sources.
- Abilities get their plugin via `JavaPlugin.getProvidingPlugin(getClass())` (e.g. CityBreakerModeAbility.java:47), so they can't run outside a loaded plugin in tests.
