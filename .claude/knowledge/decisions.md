# slop decisions

Settled by the owner (2026-12-19) or confirmed by PRs. Don't re-ask these.

## Priority
- slop is a **tester plugin**: low priority. Fix real bugs simply; don't redesign it, add features, or spend effort on polish.

## Ability items
- Locking ability items in their hotbar slot is fine (slop#20). Players don't need to rearrange them; bindings are per slot.
- Ability items can't be eaten, thrown, used as a totem, dropped, moved, stored, framed, or dropped on death; `/power clear` removes them from the whole inventory (slop#20).
- Ability items are identified by a `slop:ability_id` PDC tag, not by custom model data alone, so other plugins' items are never deleted or triggered (slop#19).

## Sidebar and data
- Each player sees only their own cooldown sidebar, on a private scoreboard (slop#21). Vanilla `/team` isn't used on the server, so per-player scoreboards are fine.
- Player powers are saved off the main thread, atomically; shutdown saves synchronously (slop#22).
- On quit, bindings are dropped and expired cooldowns pruned; **running cooldowns are kept**, so relogging can't reset them (slop#22).
- The jar bundles a default `config.yml` (`players: {}`) so the plugin enables on a fresh server (slop#14).

## Cross-plugin rules
- A reload must never halt gameplay.
- Remove config settings nothing reads instead of wiring them up.
