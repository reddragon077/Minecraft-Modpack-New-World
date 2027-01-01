# 2027-01-01 — REDDRAGON07 desktop — Station 11 fieldwork

Status: `verified` for the single-player cases below. Stage 12 remains partial.
Branch/commit: `main` / base `9874d28c598a8684603cb8157c4246efba0d69f1`. Use `git log -1 -- .codex/conversations/2027-01-01_desktop_ruins.md` for the release revision.

- `NewWorldCore-1.21.1-NeoForge-0.5.112.0-alpha-fieldwork.jar` (9208408 bytes) SHA-256 `82ef3d3e01def4b3e745ded76f299f54e2c9c7f94d24ddd319fea106c9b11d92`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` (4775735 bytes) SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Continue the Yeryüzü chapter with three locations, puzzles, evidence, loot and research before Köz.

## Starting state

Clean desktop main after fetch and fast-forward pull. The strict .111 profile check passed with NeoForge 21.1.268, 320 pins and 312 active JARs. Keep the laptop paused and preserve the ship layout.

## Decisions

- Leave the original radio puzzle and power study intact. After decoding, let the player survey and explicitly confirm each permanent structure in loaded terrain. Record one origin at the first available Yeryüzü landing. Keep it when the ship moves.
- Share locations and one-time drawers per world. Store puzzle and research evidence per explorer. All study items can also be sourced separately. A replacement chiseled tuff brick at the registered position restores the panel.
- The pump and relay can be solved in either order. Match the tapes in the archive and calibrate the probe before the well. Time the continuous measurement on the server. Preserve the normal copper printing action and require explicit selection of a field study.
- Require the heat curve before a new jump calculation consumes its input. Preserve running work and previous jump, route and arrival milestones. No new mod dependency.

## Changes

- NewWorldCore FieldSites, FieldWork, FieldPanel and FieldStudies plus the Echo, DeckMenu, PlayerShipScreen, ChapterOne, Research, Atmosphere and Station classes. Updated patch manifest, owned core and pack lock. Original DoctorWhoMod unchanged.
- Added the 07_station FTB page, eight advancements and Turkish text in both locale files (the existing fallback). Updated ordering, jump dependencies, chapter generators, accepted FTB serializations, checks and JEI audit. Updated both READMEs, installation and player guides, release notes, roadmap and handoff.

## Verification

### Passed

- Java 21 build from the .57 baseline with `tools/build-newworldcore-geology-patch.ps1` and its smoke tests. `python -B -X utf8 tools/chapter1/quests.py` generated 34 pages and 243 quests. Compared the chapter files to HEAD. All 605 old chapter file IDs and three group IDs remained, with 21 additions. Across all quest files there are now 629 unique IDs.
- `python -B -X utf8 tools/chapter1/check.py --core <final jar> --export dist/playable/ruins112h/audit` and `tools/chapter1/check_compat.py --export dist/playable/ruins112h/audit` passed against the isolated integrated server. 203 recipe locks, 31 active and 14 optional integrations, 23 book categories. JEI reported 205 cards across nine categories, 16 catalyst links. KubeJS loaded 5/5 startup, 2/2 client and 6/6 server scripts with zero script errors and warnings.
- Ran Minecraft copies with a local test harness. The first successful candidate (`9ee071f0345ae8137c1721adbfa5e122a1b91dfbb6df8d643cca26132f6410bc`) completed the three sites, four studies, clock puzzle and start of the Köz calculation. The next candidate (`919361c7117915a6594a6da398550cae1580dc5c33fcbf16d8be4df004c816b4`) adjusted the structures, panel headings and permission checks.
- Repeated the full flow on the second candidate. The harness supplied earlier milestones and materials, creative flat test plots, teleports and the ship laboratory. At the three sites, the player used survival mode, physical right clicks and server menu buttons. A block placed after preview blocked construction without being replaced. Remote puzzle commands failed. Wrong water and dial settings, a wrong clock correction and a reversed fan all failed safely. Recorded both tapes and the full uninterrupted 11-second trace. The pump gave two bread once. Early research and jump attempts kept the input. All four field studies started with the right ingredient. Set each progress counter to one second before completion for the final normal energy tick. The damaged navigation card was accepted for jump_calc only after S4. Saved pump and laboratory screenshots in docs/gorseller/tanik.
- On the terrain build (`af413d37dfb6c38e7d719a2334f5494ff1ca26f1397c9469ce69901fe487eead`) sampled 12 walkable points each around three test centers on a second copy of the same world. The meadow near the first center went from 0/12 to 11/12 valid previews. The other two areas gave 7/12 and 4/12. These are local checks on one seed, not a global rate. With prior milestones supplied and peaceful difficulty, survival preview, confirmation and physical panel interaction passed for all three natural sites. Verified the ladder block on the south entrance. Moved the test player between locations by teleport. The screenshot showed a gap under the relay antenna. Aligned the mast and connected the bars before packaging.
- The final build differs from the terrain build only in the FieldSites plan and generated switch classes. Repeated the complete puzzle and study flow on the final JAR with an isolated 17 × 15 dirt plot for each site (east-west × north-south). The test player occupied another grass block 15 south of each center. All three empty-hand survival clicks from two blocks south opened the expected panel. Verified changes after preview were refused and the placed block survived. Checked early and interrupted fan runs, all four accelerated studies and successful jump_calc start. The game saved and closed normally.
- Repeated the three natural installations in the final build with fall damage disabled only in the test world. All three previews, confirmation, ladder checks, survival right clicks and the relay mast and crossbar checks passed. 22/36 preview samples again. Normal exit. Player guide includes actual views of the three structures. The camera used creative mode.
- Reopened a copy of the first candidate save with the second JAR. Locations, evidence, clock correction and the active calculation persisted. All three physical panels opened. The pump refilled the canteen. Drawers stayed empty.
- `tools/build-curseforge-package.ps1 -OutputDirectory dist/community112-final -ExternalModsDirectory dist/vein` produced a 13,157,181 byte development ZIP, SHA-256 `b262e2bd74fa74bbd400c2eb35164d4e1c80534cc348f66db74a34dd28774ce4`. Checked ZIP integrity, 1,131 entries, 29 public schematics, both owned builds and 39 data/config files. No test mod or saves.
- Desktop .112 passed the strict profile check after refreshing the CurseForge mod list. NeoForge 21.1.268, 320 pins and 312 active JARs. Backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-ruins112-20270101-200936` verified 5,434 files. All 5,403 hashes from 12 saves and 31 personal WorldEdit schematics matched after deployment. Replaced NewWorldCore and installed 28 FTB pages, both languages and nine advancement files. DoctorWhoMod stayed unchanged. The first run of `tools/test-newworld-instance.ps1 -InstanceRoot <desktop>` still saw the previous core name in the catalogue. The file check with `-PendingCurseForgeScan` passed. Refreshed the mod list in CurseForge and reran without the flag. The strict check passed. Did not launch the personal profile.

### Failed

- The initial natural terrain run rejected all 12 sampled points near a clover meadow. The only successful preview elsewhere was followed by two test button commands in the same tick, so the menu rejected the second. Extended the plant and soil checks, used only already loaded chunks, allowed five blocks of relief and spaced out the test inputs.
- Two runs logged player death from falling after a camera teleport. A click on the relay panel failed in the first run, the survey menu closed in the second. The first copy waited in ChunkMap.scheduleUnload during stopServer. After confirming the test process, parent command, time and stack trace, stopped only that disposable test JVM. Do not use its save. The second copy shut down normally. Removed aerial detours for the flat run and disabled fall damage in the natural survey fixture only.
- Fixed an AABB construction error before packaging. First game fixture had its exterior in Köz, so there was no valid initial origin. Clarified the message and reran with the exterior on Yeryüzü. Unrelated resource warnings and errors from installed mods remain in the game logs.

### Not tested

- Fresh survival from spawn through the entire flight, full study durations, environmental recovery rates, dedicated server, party permissions and simultaneous use. Stage 12 co-op acceptance remains open.

## Next executable step

On a separate survival copy, check the expedition budget and clue readability from the 96-block signal through a normal return with two samples. Time the studies without acceleration before testing the Köz flight.

## References

[Player guide](../../docs/21_Tanik_Sefer.md#on-bir-saniye-önce) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Previous check](2027-01-01_desktop_diagnostics.md)
