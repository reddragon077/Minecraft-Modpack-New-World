# 2026-12-31 — REDDRAGON07 — Nutrition effects

Status: desktop installed and isolated client verified, natural pacing and co-op open

Branch/commit: `main` following `e545107e8a5c5e8f2dca30088ab175262d3ba6dc`

Build: `NewWorldCore-1.21.1-NeoForge-0.5.103.0-alpha-diet.jar` (9,011,686 bytes) SHA-256 `8b98bd3d6228b735f3254d28dc784947c4a962bbdeb7c47184654f5348ec61ef`

Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Give unbalanced meals gameplay consequences. Keep development and deployment on desktop and laptop sync paused.

## Starting state

Clean main, fetched and checked fast-forward. Desktop .102 had five personal food groups, water, a suggested meal and a 10% water saving. The verified backup at `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-diet103-20261231-223950` covers 5,405 files, including 12 worlds, 31 schematics and both project JARs.

## Decisions

- Each group below 40 warns. At 25 or less use mild penalties and at 10 or less replace them with severe ones. Carbohydrate affects movement by 5/10%, protein mining by 10/20%, fat attack speed by 8/16%, vitamins healing by 15/30%, minerals water consumption by +10/20%. Values are initial tuning. No direct damage or extra timer drain. Keep all five groups at 60 for the existing water benefit.
- Pause effects aboard the owner's ship. Keep current nutrition across trips. Restore each stat when its group reaches 26. Allow normal use of the specific recommended food at full hunger while sneaking only for a deficient group.

## Changes

- ProvisionRules, Provisions, ShipControls, NanoVisor, PlayerShipScreen and ProvisionRulesSmokeTest. Reuse diet102 and the environment packet. Three transient attributes, LivingHealEvent and the existing fractional water counter drive the effects.
- Updated the embedded and source patch manifest, core JAR, lock and mod list. Added the Tanık effects page to the guide with an unedited gameplay screenshot. Updated the readmes, change log, installation, known issues, roadmap and sync records.

## Verification

### Passed

- Java 21 build via `tools/build-newworldcore-geology-patch.ps1`. All 505 combinations of one group and its value, suggested foods, shield and running water rates, balance and repetition checks passed.
- Disposable NeoForge 21.1.268 client loaded a previous .102 test save and read [68, 24, 49, 43, 61] before test setup. At [20, 8, 36, 25, 10] on Earth, movement −5%, mining −20%, no attack penalty, 4 healing points gave 3.4 and hydration used 48 units per second. The tablet showed all groups, labels and foods. At all 25, measured −5/−10/−8%, healing 3.4 and 44 water units. At all 10, measured −10/−20/−16%, healing 2.8 and 48 units. Each 600 units uses one water point.
- A normal salmon meal took protein from 8 to 26 and removed the mining penalty. At full hunger, sneaking with a carrot restored vitamins from 25 to 52, consumed one of two carrots and stopped. Mushroom stew restored minerals from 10 to 29 and left a bowl. Releasing Use early left the bread intact. Creative, spectator and returning to the ship cleared all three modifiers and restored healing to 4. All 10s persisted aboard with no drain.
- `tools/chapter1/check.py --core ... --export ...` and `check_compat.py --export ...` against that client passed. 231 quests, 203 custom crafting locks, 243 project items, 30 active compatibility checks. KubeJS loaded all 13 scripts with no script errors, 422 additions, 439 removals, zero recipe failures.
- `tools/build-curseforge-package.ps1` plus ZIP checks passed for both hashes, 29 layouts, absence of personal files and probe, patch manifest and 351 identical data entries including directories. Installed just the core after the isolated client closed. Verified 5,404 other backup entries still identical. Full `tools/test-newworld-instance.ps1` passed with 316 pinned addons and 308 active JARs.

### Failed

- First launcher catalogue count was stale. File verification and a subsequent full catalogue check passed. The pre-existing AE2 Useful Utilities JEI bookmark mixin warning also appeared on .102. A NeoForge version check could not parse a response. Neither prevented the test session.

### Not tested

- Real-time depletion across multiple full outings, co-op, dedicated server, other mods that write health directly or use nonstandard food handlers. Used controlled levels on a disposable save. No personal world opened.

## Next executable step

On a survival crew copy compare the tablet before departure and after ordinary outings. Assess whether the grace period and the food supply offered by the starting ship are adequate. Keep laptop sync paused.

## References

[Previous](2026-12-31_desktop_nano.md) · [Guide](../../docs/Nano_Vizor.md#besin-etkileri) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md)
