# 2026-12-28 — desktop — Tablet

Status: verified on desktop, laptop acceptance pending
Branch/commit: main, release following f20680021db5bf2dea7e1f7e5180e8a1e202ce4f
Build: NewWorldCore-1.21.1-NeoForge-0.5.81.0-alpha-tablet.jar (3846567 bytes)
SHA-256 79b863d215d0d458b379b23a1b4d28aace554397163b5cc5767bd1586508b1a7
DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.20-ProjectE.jar unchanged, SHA-256 b9354c7407fd9831e14b2c0f81925871b205e8221c9919e1af2122d32790a1b6

## User goal

Give the three recovery rooms usable interfaces, create our own handheld tablet and unify the existing ship controls with it.

## Starting state

Clean main on REDDRAGON07, synced to Crew .80. Existing wall stations reacted to items directly. The player tests on REDDRAGON. Saved the verified .80 core with SHA-256 c43b62857c248bc0b4d030ba65a157f3767bee5197555c04b44949e032c510b4 before replacing it.

## Decisions

- Original Tanık pixel icons, dark shell, colour-coded controls, right-edge home key, keyboard shortcuts and a page for each ship function. No third-party art copied.
- The tablet opens eight existing functions and three station guides. Crafting, analysis and upgrades require the physical station on the owner's ship. Its wall panel and central controller open the same menu. One temporary tray per player. Closing cancels unfinished work and returns items through Minecraft inventory handling.
- Keep the actual FE reserve, WE, research, skill and ship checks on the server. Slot contents determine the operation. Preserve existing rooms and all quest identifiers.

## Changes

- NewWorldCore player sources, ArchiveRecords, patch manifest and NewWorldClassPatcher. Compiled against the FTB Library and EMI APIs from pack-lock. StationScreen and RoomControllerScreen opt out of the inventory shortcut sidebar. Scaled stations reserve their actual bounds in EMI and leave other overlays at native scale. Added the station protocol, menu and screen, field-only selection, live status, foundry timer and a shared shell for player controls and all seven legacy terminals. Compatible Doctor TARDIS screens receive an exterior rim when space permits. Their internal widgets stay native.
- KubeJS registration, recipe, tooltip, original sprite and generator. Updated quests and route hints from tools/chapter1, documentation and lock. Turned off Distraction-Free Recipes help text across inventories to leave room for the side key. The toggle and recipe lookup remain available. External mod UI can still say Show Recipes or Search EMI. Player waypoint names bypass discovery label translation.
- Shared delta from f206800 is 24 files under kubejs, config/ftbquests/quests and config/distraction_free_recipes-client.toml, plus the core replacement. No other JAR changes. Keep saves, local settings and test harnesses out of Git.

## Verification

### Passed

- Built with tools/build-newworldcore-geology-patch.ps1 and the pinned baseline. Build checks passed. Generated 30 chapters and 127 connected quests. All 367 FTB IDs retained. Server audit through tools/chapter1/check.py --core and --export verified tablet hooks and crafting, 156 project items, 33 gated outputs and starter material reachability. Existing FTB rewrite digests unchanged.
- Disposable NeoForge 21.1.268 clients at 1440 × 900, Turkish, GUI scales 2 and 3. The fresh world at scale 2 ran with the final slot handling before a discovery text update. The scale 3 test on a copy of the .80 world ran again with the release JAR. Both used the same 24 shared files. Compared the two archives. Only HudText, PanelText and PlayerDiscoveries0650 and its nested classes changed. Eight Turkish and English display checks passed, including IDs, analysis level and time units. Local instrumentation used a separate test mod, selected menu inputs and server fixtures. No personal world was opened.
- Copied .80 world at scale 3. Tablet count one, right-click event, eight tiles, return keys, all seven terminal renderers with test menus, ARS renderer, radar filter and navigation deposit tab. All three .80 panels and centers opened the matching menu. A copper ingot yielded four boards, input preview and output clicks worked. Five non-favourite FIELD records were eligible. The second page reached L2 then L3 with one paper and one shard for the same record. Closing a running batch returned both raw iron. A completed batch consumed one for two ingots.
- A new survival world received a tablet. All 193 shaped crafting samples matched. The test walked the ten lessons, checked the four tool upgrades, shift transfers and out-of-range rejection. Assisted locked / funded checks for all five routes and samples passed. The FE, engine and Warp panels switched to modules. A pickaxe used one board and an unlocked route consumed no additional chip. No KubeJS errors.
- On the closed desktop instance, backed up and verified 4,393 save files and all existing files in the release delta under Backups/NewWorld-tablet-20261228. Installed only the 24 shared files and the replacement core. tools/test-newworld-instance.ps1 -PendingCurseForgeScan verified 319 pinned addons, 312 active JARs, the quests and KubeJS. Launcher catalogue refresh is not verified.
- Ran tools/build-curseforge-package.ps1 -OutputDirectory dist/tablet and verified all changed files, manifest count, 30 chapters, the two project JARs and CC Tweaked, with no saves, logs or probes. ZIP SHA-256 38fe7fe6e2abc1660085e853867acb7f74915e834bd8494ee8e63c7ade220838.

### Failed

- The first archive list used visible(), which only exposes favourites. The fix uses the ship's full discovery table, filters visited field surveys and verifies the selected key. Reproduced and fixed missing ARS return at scale 3 and a recipe help overlay across the side key. A packaging attempt during testing respected the game-open guard. A second check showed the inventory sidebar over the matrix caption and Distraction-Free Recipes at the right edge. Used the screen-specific FTB API and scaled only the tablet background, slots and highlights.
- Existing third-party log warnings remain, including an update-check parse failure and ignored invalid resource filenames. The fresh-world test logged 15 invalid air stack messages, matching the previous .80 test and the earlier .81 candidate on the same route. Source unconfirmed. No corresponding test failure.

### Not tested

- Laptop acceptance, dedicated server and concurrent players, the full unassisted campaign, every third-party widget, all screen ratios and resource packs. At large GUI scales third-party overlays or pop-up notifications may still reach the tablet edges.

## Next executable step

After permission for this release, back up the closed laptop profile, update a clean main from f206800, verify the 24 file delta and both core hashes, and test the two station access points on a copy of the existing ship. Keep N, F6 and the compass working.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Station guide](../../docs/20_Chapter_1_Kurtarma.md) · [Crew](2026-12-28_desktop_crew.md) · [Handoff](../HANDOFF.md)
