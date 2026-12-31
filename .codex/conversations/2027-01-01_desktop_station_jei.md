# 2027-01-01 — REDDRAGON07 — Ship stations in JEI

Status: verified in an isolated single-player client and installed on the desktop
Branch/commit: `main` following `f216e3a6ab8fd3bf467ddb8e72e7d0e53fc764ee`

Build: `NewWorldCore-1.21.1-NeoForge-0.5.106.0-alpha-station-jei.jar` (9,108,210 bytes) SHA-256 `5c3eb9d563d32ab64b852b6efebc5a6d2b5674ce0963d26f882ff25918df755d`

Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Show which ship station handles a recipe in JEI, with real inputs, outputs, energy, duration and research. Make the same convention work for the other ship stations.

## Starting state

Clean desktop .105. Fetched GitHub and pulled fast-forward only. Verified the local NeoForge 21.1.268 instance with 320 pins and 312 active JARs. With the game closed, made a SHA-verified backup of 5,405 files at `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-jei106-20270101-022948` with 12 saves, 31 schematics and both forks. The original JAR was also copied to the local build area. All client runs used disposable copies of NWReload. Laptop sync stays paused.

## Decisions

- Use real JEI categories, item slots, catalysts and original machine screens. Keep gameplay and inventory authority on the server. JEI shows a guide, including prerequisites for locked operations. No auto-transfer or recipe unlocks.
- Use the same live cooking bill for server actions and client slots. Retain recipe alternatives and portions, vessel counts, tool wear and side-output chance. Preserve the three native JEI navigation paths for outputs, uses and machines. Remove the redundant information tab for custom meals. The hydroponics information tab still explains setup.
- Represent treatment, decontamination, charting, analysis and WE operations by their effects. The first crystal researches stability and later crystals provide WE credit. Show initial research cost before skill discounts and distinguish repeat printing.
- Limit scope to actions with defined ingredients and an output or service effect. Passive generation, travel and warnings have no invented crafting recipes.

## Changes

- Added StationJei and StationPages under the player patch. TabletJei registers categories, catalysts, recipes and hit targets from DeckScreen and GalleyPanel. Galley shares requirements and FE costs. DeckLife, Canteen, Expedition, ExpeditionKit, Research, ChapterOne, StationMenu and StationScreen expose or share existing constants and recipe data.
- Updated the patch manifest, pack lock, NewWorldCore JAR, player and setup guides, release notes, roadmap and handoff. Added install checks in `tools/chapter1/check.py` and a standalone client verification helper `tools/chapter1/StationJeiAudit.java` for future test profiles. No new mod pins or room layouts.

## Verification

### Passed

- `tools/build-newworldcore-geology-patch.ps1` on JDK 21 against the checked .57 baseline, including the existing smoke suites. Confirmed embedded patch manifest matches the repository.
- `tools/build-curseforge-package.ps1 -OutputDirectory dist/community106`. ZIP integrity, both hash and size matches, unchanged data resources, 320 pins, 29 schematics, no personal options, saves or probe.

- Final NeoForge 21.1.268 test client with JEI and a disposable NWReload copy exited cleanly. Verified all 201 operations across 9 categories, alternative inputs, item outputs and 16 catalyst links. The integrated server cooked all 143 preparations. Opened 16 sample pages. Saved three unedited views in the [guide](../../docs/Gemi_Mutfagi.md#jei).
- On the actual screens, R on the sandwich opened the galley, U on an ingredient included the galley and R on a crop included hydroponics. A normal click selected the second row without opening JEI.
- Ran `tools/chapter1/check.py` and `check_compat.py` with the final client export. Passed 231 quests, 203 recipe locks, 31 active and 14 optional checks, 23 book categories and the station checks.
- Matched all 312 intended JARs to the test instance by SHA-256. Only the test instance had the extra probe. Replaced NewWorldCore while the game was closed. Confirmed 5,404 other backed-up files and all 29 packaged schematics still match the desktop. The full `tools/test-newworld-instance.ps1` passed with 320 pinned add-ons and 312 active JARs after CurseForge reindexed the local JAR.

### Failed

- The initial full profile check reported a catalogue count mismatch during launcher indexing. The catalogue then listed the exact .106 filename and the unchanged strict verifier passed on retry.
- The first test simulated the uses key with only INPUT. JEI also requests CATALYST, so four machine checks using only INPUT missed their tabs. Corrected the test to use both roles.
- The first pass found long titles and an overflowing research requirement. The second pass wrapped the text but a screenshot revealed an unpainted bottom strip. Bound the background to the full card dimensions.
- AE2 Useful Utilities reported a BookmarkOverlayMixin signature warning also present in .105. The existing mod remained installed. The bookmark add-on is outside this change.

### Not tested

Dedicated server, co-op, in-session datapack reload, every individual service execution and non-default interface scales. Existing survival worlds have not been opened.

## Next executable step

In a survival copy, compare the displayed grid study and repeat costs with the discounted values on the live station. Check ingredient lookup at the owner's preferred GUI scale. Keep laptop sync paused.

## References

[Previous](2027-01-01_desktop_galley.md) · [Guide](../../docs/Gemi_Mutfagi.md#jei) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md)
