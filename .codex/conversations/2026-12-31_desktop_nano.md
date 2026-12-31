# 2026-12-31 — REDDRAGON07 — Nano visor and provisions

Status: isolated client tests and desktop installation complete, long-run balance open

Branch/commit: `main`, following `e917edb7c5853ec10c283e84a56a1c246d974c30`

Build: `NewWorldCore-1.21.1-NeoForge-0.5.102.0-alpha-nano.jar` (9,007,133 bytes) SHA-256 `b8581f6b5c5613c0d7cc8a9f44efc26f86c5b3ebfc77d64fcdf32f9ed5456f3f`

Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Implement the approved Tanık visor, thirst and balanced meals in the playable desktop pack. Keep laptop sync paused.

## Starting state

Clean desktop main with .101 planet conditions and the existing survival crew timer. Fetched origin and checked fast-forward. Backed up and verified 5,405 files at `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-nano102-20261231-214357` including 12 worlds, 31 schematics and both project builds.

## Decisions

- Water and five food groups are personal and only drain during expeditions. The vessel holds four servings. It belongs to the water slot or a hand. Issue a full vessel once aboard and craft empty spares with leather and string. No new research prerequisite.
- Dehydration adds a second of support use per second. No direct damage. Varied meals at 60 or more in all groups save 10% water. Repetition uses the last eight servings. Modded food values depend on tags and food properties.
- Keep the upper right clear for JourneyMap. Group the mask and filter with the temperature gauge. Keep standard health, hunger and hotbar when telemetry is unavailable. Do not modify personal key bindings, the quantum armor mod or ship layouts.

## Changes

- Player code in NanoVisor, Provisions, ProvisionRules, Canteen, Expedition, ExpeditionKit, FieldGear, DeckLife, ShipControls, PlayerShipScreen, BridgeFeed and BridgeRenderer. Reuses the existing environment frame and crew save. Added one salmon and one carrot to starter food.
- Updated patch manifest, Java 21 build and ProvisionRulesSmokeTest, chapter1 hardware, ShipFinishes and check.py. Added a water slot, recipe, item, 13 HUD sprites and bilingual labels. Updated pack lock, core JAR and mod list. Updated player guide, readmes, changelog, setup, roadmap, issues and sync notes.

## Verification

### Passed

- `tools/test-newworld-instance.ps1` passed on desktop after the CurseForge catalogue refreshed. 316 pinned add-ons and 308 active JARs. After installing the verified core all 5,404 other backup entries still matched the desktop by SHA-256. The initial catalogue count still included an old entry, so a file-only check and then a full recheck were performed.
- Saved unedited in-game screenshots from runs C and D. At Y 164 on Köz the visor marked the landed ship at 74 m horizontal distance. With a change of view the distance moved to the compass. Each of the five groups lost one point across the accumulated field interval.
- `tools/build-newworldcore-geology-patch.ps1` with Java 21 and the pinned baseline. Water rates for all six environments, capped drinking, repetition, meal values and example recovery passed. Embedded patch manifest matched. All 300 previous data entries remain. Only the equipment slot list changed and three entries were added.
- Disposable 1.21.1 / NeoForge 21.1.268 clients. Initial .101 save received 4/4. Tablet drink 62 → 82 and refill 3 → 4. F8 used one serving. Next login restored 81 water, 3/4 and all five groups with no new canteen. Water potion restored 82 → 100. Köz at Y 68 showed 1.25 g and carbon filter drain outside the active shield. With water at zero the timer moved from 14 to 12 before the forced expiry test. Automatic recall reached the ship and began recharging.
- `tools/build-curseforge-package.ps1` and ZIP verification. Both pinned hashes, manifest and 29 identical layout files passed. No saves, personal options or test JAR.
- Final JAR in run C. A held cooked salmon finished normally and raised hunger from 9 to 15. The diet went from [68, 24, 49, 43, 61] to [68, 42, 61, 55, 72]. Drinking a water bottle capped hydration at 100 without changing diet. The tablet used one serving and refilled from 2 to 4. Field refill was refused at 71 m from the ship. GUI scales 2 and 3 were sampled.
- In run D the galley sink panel's actual server handler showed 1/4, returned "Matara dolu." and changed the item to 4/4. Used a direct handler call on the test ship. Existing desktop bindings include N for several mods. The held tablet also opens the page, so user settings remain intact.
- `tools/chapter1/check.py --core ... --export ...` and `tools/chapter1/check_compat.py --export ...` passed against the final client's integrated server. 243 project items, 203 custom locks, 231 quests, 30 active compatibility checks. All KubeJS script groups loaded with zero script errors, 422 added recipes, 439 removed and zero failed.

### Failed

- The first client exposed overlap with the performance counters, passive chat and AppleSkin hunger icons. The second run showed those areas clear. The initial test started item use with no held input and the next client kept a pickaxe selected. Neither represented a completed meal.
- The first export audit grouped the canteen with grid-locked fittings. The corrected audit checks the personal recipe, its ingredients, uniqueness and lack of a research lock separately.
- The existing Curios message about the unregistered `example` slot also appears in the prior .101 control. No such error for `nw_water`. Unrelated third-party asset and version check messages persist.

### Not tested

- Full unaccelerated expeditions, co-op, alternate food consumption mechanisms, physical sink interaction, every GUI scale and a new survival start. Client runs use a throwaway copy, controlled inventory, teleports, support and diet values. No personal save opened.

## Next executable step

Take a survival crew copy through a normal eight-minute surface outing. Test the physical sink and confirm the meal suggestions and water pacing. Do not resume laptop sync without a new request.

## References

[Guide](../../docs/Nano_Vizor.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Previous build](2026-12-31_desktop_planets.md) · [Handoff](../HANDOFF.md)
