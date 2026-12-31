# 2026-12-31 — REDDRAGON07 — Balanced meals

Status: installed on desktop and verified in an isolated client, long-term tuning open

Branch/commit: `main` following `2e92412dd6a06f87a776fe2697765de6b93ed0e8`

Build: `NewWorldCore-1.21.1-NeoForge-0.5.104.0-alpha-balance.jar` (9,013,148 bytes) SHA-256 `68ccc643d1ddb484ccf62b9d7ea37624a159e741a9462fb719a7a33656d33189`

Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Reward balanced meals in the existing crew survival system. Keep the laptop paused.

## Starting state

Clean main at .103, fetched and checked fast-forward. The verified desktop backup at `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-balance104-20261231-231915` covers 5,405 files including 12 worlds, 31 schematics and both project JARs.

## Decisions

- The lowest food group determines the tier. At 60 movement, mining, attack speed and healing gain 3/6/4/5%, with existing 10% water saving. At 80 double each benefit. Use a single signed adjustment per stat and the same per-player 45-second clock as deficiencies. The timer shows time until dropping one tier.
- Allow preflight use of each group's suggested food at full hunger aboard until that group reaches 80. Keep the 25 cutoff in the field. Reuse normal food consumption, previous meal history, group values and recovery controls. No new mod, save migration or world changes.

## Changes

- ProvisionRules, Provisions, ShipControls, PlayerShipScreen, NanoVisor and ProvisionRulesSmokeTest. The environment frame now reports elapsed seconds in the food cycle. Updated patch manifest, core JAR, lock, mod list, bilingual readmes, player guide, two client screenshots, changelog, setup, issues, roadmap, sync and handoff records.

## Verification

### Passed

- Installed only the new core on the closed desktop profile. All 5,404 other backed-up files matched by SHA-256. Both file checks and the full launcher catalogue check with `tools/test-newworld-instance.ps1` passed for 316 pinned addons and 308 active JARs.
- Java 21 `tools/build-newworldcore-geology-patch.ps1` with the pinned baseline. 505 deficit and 505 balance cases, 45 timer offsets, water rates, home and field food eligibility, sign labels and starter meal calculation passed.
- Isolated NeoForge 21.1.268 client loaded the previous .103 test save with all five scores at 10. From controlled 50s at full hunger, sneaking and using bread and cooked salmon aboard produced [66,72,64,64,65]. The tablet displayed 03:45 ready. Healing stayed 4 aboard and the attribute modifiers were absent.
- On Earth the same player gained +3/+6/+4%, healing 4 → 4.2 and water use 36 units per second. Sneaking with steak at full hunger in the field did not spend it. At controlled tier II levels the three modifiers reached +6/+12/+8%, healing 4 → 4.4 and water use 32 units per second compared with 40 at baseline. Inspected both Tanık pages and the field visor.
- At simulated elapsed time 43 the regular server tick lowered 80 → 79 and 60 → 59. Bonuses stepped down to tier I then cleared. All 10s restored the .103 penalties and healing 2.8. A carrot raised vitamins from 10 to 37. Creative, spectator and the ship cleared modifiers. Survival restored them. Meal time stayed at 9 seconds and hydration held steady aboard.
- Integrated server export passed `tools/chapter1/check.py` and `check_compat.py` with 231 quests, 203 crafting locks, 243 project items and 30 active checks. KubeJS loaded 13 scripts without errors, added 422 and removed 439 recipes with zero failures.
- `tools/build-curseforge-package.ps1` and archive verification passed both pinned hashes, 29 layouts, source and embedded patch manifest, all 351 data entries unchanged and no private worlds, probe or options.

### Failed

- The pre-existing AE2 Useful Utilities JEI bookmark mixin warning persisted. Some third-party version lookups could not resolve their hosts. Neither blocked game testing.

### Not tested

- Natural multi-outing balance, dedicated server, co-op and modded healing that bypasses the NeoForge event. The second menu in the guide is calculated from the actual food table. Only the starter pair was eaten together in the test.

## Next executable step

In a survival copy try the starter pair before the first outing and check whether 03:45 is enough to make preparing another meal worthwhile.

## References

[Previous](2026-12-31_desktop_diet.md) · [Guide](../../docs/Nano_Vizor.md#dengeli-beslenme) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md)
