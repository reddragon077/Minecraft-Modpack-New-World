# 2027-01-01 — REDDRAGON07 — Ship galley and hydroponics

Status: installed and verified on desktop. Isolated single-player checks passed. Co-op and long-run tuning remain open.

Branch/commit: `main` following `51447cad87f46a4cbcd3ce140a3f1b77b1d7b0b5`

Build: `NewWorldCore-1.21.1-NeoForge-0.5.105.0-alpha-galley.jar` (9,085,662 bytes) SHA-256 `bf7cf89302759d25a2ba8395835447b5e76c4b51b3f9c63bed3e1f476b5d3019`

Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Add Farmer's Delight with compatible add-ons, prepare meals in the existing ship kitchen and limit the onboard garden to four active trays.

## Starting state

Clean .104 desktop, fetched and checked with fast-forward only. The profile passed 316 pins and 308 active JARs. The SHA-verified backup at `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-galley105-20270101-000041` covers 5,405 files including 12 saves, 31 schematics and both custom mods. Only isolated copies of NWReload were opened for play checks. Laptop sync remains paused.

## Decisions

- Keep existing layouts, access checks, food history, full-hunger rules for the field and emergency FE reserve. Farmer's Delight equipment is still available. Storage Delight provides cabinets. The range uses the main inventory.
- Four active planting positions in the interior's saved data, including mature plants and unloaded positions. No chunk forcing. A fifth decorative position cannot be planted until harvest or removal. Pay for two stages with scheduled ticks. Migrate existing beds as wheat.
- The meal projection uses the same nutrition function as consumption. Own preparations use the Örüntü, Otomasyon and Yankı milestones. The galley and tray crafting recipes remain under Güç.

## Changes

- Pinned Farmer's Delight 1.3.4, Corn Delight 1.2.10, Mysterious Mountain Lib 1.2.15 and Storage Delight 26.09.17 in the manifest and lock. Regenerated the mod list. Only the two project forks belong in Git.
- Added Galley, GalleyFood, GalleyPanel and Hydroponics under the player patch. Updated DeckMenu, DeckScreen, DeckLife, DeckBlocks, TabletJei, ProvisionRules and Provisions. Live server recipes, matched inventory units and output containers, tool wear and remainders, JEI item info, Turkish panel and Corn Delight texts. Added model and sprite aliases for renamed assets.
- Updated the build, patch manifest, Java art generator, item model generator, nutrition smoke tests and recipe audits. Build checks the Farmer's Delight SHA-1 from the lock. Use -FarmersDelightJar for a staged dependency outside the profile.
- Updated the roadmap, player guides, changelog, setup, handoff, project memory and the laptop checklist. Two unedited screenshots from the isolated client illustrate the guide.

## Verification

### Passed

- JDK 21 build with `tools/build-newworldcore-geology-patch.ps1` against the validated .57 baseline. 508 generated maps, 18 seam checks, nutrition and existing smoke suites passed.
- NeoForge 21.1.268 isolated client. The range produced a sandwich by a screen click. Live menu actions produced a fried egg, cooked rice, boiled corn, two cabbage leaves and bread. A mismatched send and a two-wheat batch were rejected. Three wheat worked. One knife damage survived reload. Breakfast returned the milk bucket and beef stew used a bowl.
- Real client input consumed the sandwich at full hunger. The five groups moved from 50 to 67/68/62/65/61 as projected, then to 83/84/77/71/73 with breakfast. Breakfast returned an empty bowl. On an earlier test four recipes stayed locked as expected. Supplying test progress let all 143 server actions run.
- Planted four trays with bottles and bone meal. The fifth was refused despite sufficient items. Breaking one freed a slot for carrot. After reloading, four stayed active and the carrot had 170 seconds remaining. Wheat reached stage 2 then 3 at natural speed. Clicking harvest yielded a wheat and a seed, releasing the fourth slot.
- `tools/chapter1/check.py` and `check_compat.py` against the live server export. 231 quests, 254 project items, 203 custom crafting locks, 132 base kitchen recipes, 11 ship preparations, 13 seed pairs. 31 active compatibility recipes, 14 optional and 23 book categories. KubeJS 13 scripts loaded, 422 recipes added, 439 removed, zero failures.
- `tools/build-curseforge-package.ps1` followed by ZIP verification. 320 pins, 29 layouts, matching fork hashes, embedded patch manifest, 303 unchanged core data files, no probe, personal settings or saves.

- Final isolated run E used the desktop mod set with a test-only probe. With the required research granted and inputs provided, all 143 preparations returned the expected item and at least the specified quantity. Corn was locked before Örüntü. A missing light prevented planting and restoring it allowed the fourth planting. The probe is absent from the player profile and ZIP.
- Installed the four dependencies and .105 with Minecraft closed. The first profile check passed with -PendingCurseForgeScan while the launcher indexed the new JARs. After the catalogue refreshed, `tools/test-newworld-instance.ps1` passed without that switch for NeoForge 21.1.268, 320 pins, 312 active JARs, quests, KubeJS, JEI and portals. Rechecked all 5,404 backed-up files other than the replaced core by SHA-256 and matched the 29 packaged layouts against the profile.

### Failed

- The old audit expected the Anthralite knife upgrade to be absent. Both required items now exist. Updated it to require the live smithing serializer and exact input/output pair. The corrected check passed.
- A server-only forced eating attempt ended without consuming a meal. A follow-up with actual client input succeeded. Crouching on the elevator during the same run moved the tester down to Y 110 so distant tray actions correctly closed. The test harness tried to read a closed menu. The test initially targeted the removed fifth tray after harvesting. In the final run the tester stepped away from the elevator and reinstalled the missing tray. The four-slot check then passed.
- Mysterious Mountain Lib warns about a missing optional sound. Unrelated model and version-check warnings remain. Neither blocked single-player testing.

### Not tested

- Dedicated server, co-op, migration of more than four simultaneously planted legacy beds, natural growth cycles other than wheat, long-run balance and an independent CurseForge import on another machine. The user's worlds and bridge layout were not opened or changed.

## Next executable step

In a survival copy, use the range and four garden positions to provision an eight-minute outing. Assess whether carrots, rice and soy justify the planting times. Leave layout changes and laptop sync to the user's next request.

## References

[Previous](2026-12-31_desktop_balance.md) · [Guide](../../docs/Gemi_Mutfagi.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md)
