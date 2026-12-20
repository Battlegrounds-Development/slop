# slop architecture

Sources are under `src/main/java/me/remag501/` (no `slop` sub-package).

## Classes
| Class | Role |
|---|---|
| `slop` | Main class (lower-case name, plugin.yml `main: me.remag501.slop`). Builds `PowerManager`, loads it, registers `/power`, both listeners, and the 1-second sidebar task. Saves and cancels the task on disable. |
| `power/PowerType` | Enum of the five powers: SPEEDSTER, TITAN, SKYBOUND, COSMIC, VILTRUMITE. Each has a display name, description, its abilities (`List<Ability>`) and permanent effects (`EffectSpec(effectType, amplifier)`). `fromInput` parses keys. |
| `power/PowerManager` | Player → power (`Map<UUID, PowerType>`), player → (hotbar slot → ability) bindings, and the `AbilityCooldownTracker`. `setPower` / `clearPower` / `reapplyPower` apply effects and hand out ability items; `triggerBoundAbility(player, slot)` checks the cooldown, activates, and records it. Loads and saves `config.yml`. |
| `power/AbilityCooldownTracker` | `UUID → (abilityId → readyAtMillis)`. Wall-clock cooldowns. |
| `power/ViltrumiteModeTracker` | Static `UUID → activeUntilMillis` for City-Breaker mode; while active, Viltrumite cooldowns are ×0.55 (`PowerManager.getEffectiveCooldownSeconds`). |
| `power/ability/*Ability` | One class per ability implementing `Ability` (id, display name, description, item material, cooldown seconds, `activate(Player)`). Some run their own `BukkitRunnable` via `JavaPlugin.getProvidingPlugin(getClass())`. |
| `power/ability/AbilityItemBuilder` | `buildAbilityHotbarItem` makes the hotbar ability item (lore, custom model data `2000 + slot`). `buildAbilityItem` (`1000 + slot`) is unused. |
| `command/PowerCommand` | `/power` (aliases `powers`, `superpower`): no args or `gui`/`open` → menu; `list`, `info`, `ability`/`cast` (fires the first ready ability), `choose`/`set <power>`, `clear`, `help`. Players only; checks `slop.power.use` (default true). |
| `gui/PowerSelectionMenu` | The power picker inventory, recognised by its `PowerMenuHolder` holder. |
| `listener/PowerListener` | Reapplies the power on join and respawn; handles menu clicks (pick or clear) and cancels drags. |
| `listener/AbilityHotbarListener` | Right-click (main hand) on an ability item fires the ability bound to the held slot and sets the vanilla item cooldown. |
| `listener/AbilityCooldownSidebarTask` | Every 20 ticks draws a "Ability Cooldowns" sidebar (objective `slop_cd`) for each player with bound abilities. |

## Data
- `config.yml` in the plugin folder holds player data: `players.<uuid>: <POWER>`. Nothing else is read from it.
- Bindings and cooldowns are in memory only. Bindings are rebuilt from the power on join (`reapplyPower`); cooldowns reset on restart.

## Threading
All main thread. On main, `setPower` / `clearPower` call `save()` → `plugin.saveConfig()`, a synchronous write. After slop#22, saves serialise on the main thread, write on one background thread to `config.yml.tmp` and move it into place; `onDisable` waits and saves synchronously.

## Lifecycle
- **Enable:** `saveDefaultConfig()` (needs a bundled `config.yml`, slop#14), `PowerManager.load()`, register command, listeners and the sidebar task.
- **Disable:** cancel the sidebar task, `save()`. Ability runnables are cancelled by Bukkit with the plugin.
- **Reload:** there's no reload command.

## Tests
JUnit 5 in `src/test/java/me/remag501/power/` (`PowerTypeTest`, `PowerManagerUnitTest`, `AbilityCooldownTrackerTest`); open PRs add MockBukkit tests.
