# AETHERIUM-MOB-LEVELS 1.2.0 — Integration contract

## AETHERIUM-ENTIDADES
- Optional dependency: `AETHERIUM-ENTIDADES`.
- AML reads `aetherium_creature` and `aetherium_creature:<shortId>` scoreboard tags.
- A matching `aetherium-creatures.<shortId>` profile overrides the vanilla species range and preferred rank.
- AML remains the sole owner of mob levels, ranks, attributes and visual effects.

## AETHERIUM Solo Leveling
- Optional dependency: `AETHERIUM-SoloLeveling`.
- Listen to `MobKilledByPlayerEvent` for player kills.
- Event API: `getMob()`, `getKiller()`, `getLevel()`, `getRank()`, `getXpMultiplier()`, `getEffectiveXpMultiplier()`, `setXpScale(double)`.
- `XpExport.snapshot(mob, killer)` provides a `KillSnapshot`; `dropWeight()` is a relative factor, not a probability.
- AML exports mob information; Solo Leveling owns player XP, drops, gems and rewards.

## Build
Paper 1.21.4 · Java 21 · Gradle wrapper 8.12 · Plugin 1.2.0.
