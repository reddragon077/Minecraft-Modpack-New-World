# 2026-12-30 · REDDRAGON07 · Workbench .88

Verified in a disposable single-player client. Branch `main` from `527922601327e82cb3a9a9bbc611c8878b87d981`.

## User goal

Set the visual direction for ship equipment and start coding. The player will design and place rooms with WorldEdit. Keep CelesTech separate from ship infrastructure and mandatory progress.

## Starting state

Clean synced Casting .87. Previous `NewWorldCore-1.21.1-NeoForge-0.5.87.0-alpha-casting.jar` SHA-256 `62acbd3ecf4c12d5a2a29abe1eea6012ebaeaf4045d0f67305ad05d9a59989ef`. Doctor and third-party pins unchanged.

## Decisions

- Keep the independent starter console viable. The new scanner and refit bench are optional specializations of that console. No automatic room placement, ship edits, new continuous block scans, or client-side progression decisions.
- All five CelesTech tasks are optional. The mod remains installed. Optional tasks, its own objects and the .87 life deck preview still use it. The player's own AE2 and other machines keep their behavior.
- The UI shows active work. The first models are static and use native block textures. Remaining equipment redesigns, moving arms and visible samples are concept work.

## Changes

- `NewWorldCore-1.21.1-NeoForge-0.5.88.0-alpha-workbench.jar` (3937506 bytes) SHA-256 `ace773ee5a99dcc9ba51bd6853d3ba1024bb381cca3d3d805e1c8b475633abc9`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.21-Voyage.jar` (4781299 bytes) SHA-256 `cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc`

- [Visual guide](../../docs/Gemi_Donanimi.md) includes 12 designs and three actual screenshots. [Builder guide](../../structures/nw_lab/README.md) and two Sponge v2 schematics. The package script installs the two standalone templates. The gallery stays outside the game.
- LabAssembly, ChapterOne, StationMenu, StationScreen, RecoveryRooms, ResearchStages, patch build and manifest, hardware.py and chapter_one.js implement the blocks, templates, recipes and menu routing. A full assembly needs eight housings, one research console, drawer, head and display. Incomplete assemblies revert to the starter at the lower console.
- Updated quests.py, pages.py, voyage.py, two generated chapters, both language files, stellar advancement, regression checks, FTB rewrite pairs, lock, mod list, documentation and shared notes.
- Before installation verified .87 SHA-256, saved a local copy, checked closed profile and known old content. Backed up all 4893 save files in eight worlds and verified each hash, plus six replaced files and old JAR, at `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-workbench-20261230-103947`. Installed only the .88 core, the six files and the two schematics. No changes to saves or the laptop.

## Verification

### Passed

- Ran `tools/build-newworldcore-geology-patch.ps1` with the verified baseline, Java 21, ASM 9.10.1 and the local pinned dependencies. Ran `python -B -X utf8 tools/chapter1/quests.py` twice with identical outputs. Compared 600 unique FTB IDs against HEAD. Reviewed 05_signal and 25_celestech FTB rewrites against the previous client. Existing IDs unchanged.
- Isolated NeoForge 21.1.268 survival client with an extra local harness and staged research conditions. 211 shaped NewWorldCore recipes observed, 406 additions and 441 removals in KubeJS with zero failed recipes. Five creative items. Installed WorldEdit read both schematics at origin (0,0,0), minimum (-1,0,0), size (3,2,2), console at origin. For both vanilla structure templates all four rotations and all three upper access positions recognized. Missing rear housing rejected.
- Scanner refused a tool, printed four grid boards, closed invalidated menu returned all four. Timed Patterns work advanced. Bench refused charcoal and retained the name and Efficiency II on the II pickaxe. Standalone console opened. The archive rejected a missing FE node prerequisite, then allowed completion without Stellar Fabricator and retained the 1k cell.
- Extended the disposable test with AE2 on the harness compile path. WorldEdit 7.3.8 performed eight clipboard pastes with air ignored and eight undo operations in the isolated ship. Both machines recognized facing north, east, south and west at the console. After each undo the 3 × 3 × 2 checking volume was empty. All three steps for pickaxe, axe, shovel and sword passed through server menu actions. The equipped helmet went from 10000 to 10500 with the charge action.
- `python -B -X utf8 tools/chapter1/check.py --core dist/playable/core88.jar --export dist/playable/s88b/audit` and `check_compat.py --export dist/playable/s88b/audit` verified 231 quests, 42 skills, 161 project items, 66 locks, 33 gated outputs, 64 essence drops and compatibility data. Tested gallery at 375 and 1440 px, keyboard wrap, tabs and decoded images. Verified gallery ZIP CRC.
- `tools/build-curseforge-package.ps1 -OutputDirectory ./dist/community88 -ExternalModsDirectory <desktop mods>` created local ZIP SHA-256 `f5845a881efe0d35ac1f7e9bc15c8aee6dfab9d4f046cb842bae71a13fa5486b`. Checked CRC, manifest, disabled web server, two new schematics, custom pins and absence of worlds/logs. Desktop `tools/test-newworld-instance.ps1 -InstanceRoot <desktop> -PendingCurseForgeScan` passed with 317 pins and 310 active JARs.

### Failed and corrected

- Early compile used an inaccessible creative tab field. Switched to a registered tab key. The first client showed a missing quartz texture and a corner schematic origin. Changed the material reference and WorldEdit metadata and reran the client. Remaining unrelated Curios, model and GeckoLib messages and first-load DWM registry message are tracked in [Known issues](../../docs/Known%20Issues.md).

### Not tested

User worlds, manual chat commands, existing ARS migration, real co-op, a full survival playthrough, launcher catalogue refresh, laptop and a clean launcher import.

## Next executable step

In a disposable copy of the owner's ship, paste the two templates into clear space per the builder guide. Check access facing, legacy wall console and save/reopen with the intended room layout. Keep all room designs and placement under player control.

## References

[Original design decision](2026-12-30_ship_hardware.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md)
