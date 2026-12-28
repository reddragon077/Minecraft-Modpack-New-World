# 2026-12-28 — desktop — Tanık

Status: `verified` for the limited single-player checks below. Launcher reconciliation and balance remain open.
Branch/commit: `main` from `85a01a4`. The commit adding this record contains the release.

- NewWorldCore `NewWorldCore-1.21.1-NeoForge-0.5.77.0-alpha-echo.jar` (3748086 bytes)
  SHA-256 `ce2248549fbb53bf5b8fe5b8624f617031527dc0c88902d6928465e1077d01ff`
- Doctor `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.20-ProjectE.jar` (4782686 bytes)
  SHA-256 `b9354c7407fd9831e14b2c0f81925871b205e8221c9919e1af2122d32790a1b6`

## User goal

Restore the ship-first opening from the vision, put a time limit on outside exploration, join magic and AE2 to research, and require an affordable first alloy followed by local materials for further planets and a universe crossing. Include the remembered skill progression.

## Starting state

Desktop .76 and Doctor 5.8.19 started with a workbench objective. NeoForge 21.1.268, 292 locked entries and 285 active JARs. Project Infinity 0.1 is a local Forge 1.20.1 reference. Read project memory, handoff, session history, canonical roadmap and vision, story, research, planet and travel docs before changing the opening.

## Decisions

- The new request reopens previously excluded major magic systems. Preserve Create removal. Use published 1.21.1 builds and compatible successors. [Version differences](../../docs/maintenance/2026-12-28-echo.md) include unmatched addons.
- New players board their ship. Existing characters opt in. The ship is safe for recharging. A survey transfers the player and preserves physical navigation. Separate it from the Emergency panel and its cooldown. Inventory uses normal death rules.
- Use the installed Pufferfish’s Skills and Adventurer Skills with seven new expedition skills. Progress grants personal points. Keep the existing quest IDs and gate later routes with the previous survey and an alloy. The sample check verifies the location and item at sealing time. It cannot prove where the raw item was mined.

## Changes

- `Expedition.java`, `ChapterOne.java`, patch manifest and build script. New spawn, bridge binding, one-time starting energy, compass menu, recall, skill grants, sample checks and archive calibration.
- `tools/chapter1`, FTB chapters and both locales, KubeJS data, scripts and sprites. 72 main and 28 optional quests, 100 advancements, five single-biome destinations, seven skills, alloys and research. Updated README, changelog, vision and implementation docs, roadmap, handoff and mod list.
- Manifest, lock, two custom JARs, PneumaticCraft compatibility, two obsolete Botania recipe overrides and profile validation. Added 28 pinned mods and upgraded Sodium to 0.8.15. Doctor resource patch retains all 200 EMC entries. No other Doctor JAR entry changed.
- Before changing the live profile, verified 5,609 backed-up files including five worlds in Minecraft root `Backups/NewWorld-echo-20261228`. Retired .76 (`35afc2d4582868da4751622456ac568eeb488004ec07a787a067cc35db9b3326`), Doctor .19 (`66c1c5e272ccb8e9c54fd879d16da75045a4c9ea07cebbf65fab455a99e38356`) and the previous Sodium. No personal world was opened.

## Verification

### Passed

- `tools/build-newworldcore-geology-patch.ps1` on Java 21, 21 smoke checks. `python -B -X utf8 tools/chapter1/check.py --export dist/playable/s77k/audit` checked 100 quests and advancements, 281 unique IDs, three rooms, 156 project items, 33 gated outputs and starter material closure.
- Isolated client and integrated server on 21.1.268 with the pack and a test-only probe. New normal terrain, seed 881122, Survival, Peaceful. On board with one compass and one initial point, 500 WE out of 1,000, all three controllers linked. Placed three connected ARS rooms with prepared controllers. Laboratory converted one copper into four circuits for 1,000 FE. KubeJS loaded 4 startup, 5 server and 2 client scripts. The test exported 192 shaped recipes and loaded 100 FTB quests.
- With supplied ingots, later research flags and energy, verified locked and insufficient-energy refusals, single debit and re-entry. 500 WE per planet and 2,500 WE for the first crossing. Dry land on all five destinations. Rejected nearby samples, accepted matching items at 110 blocks with simulated grounded player and returned from each destination. Compass opened the menu.
- Restarted a copy of the final test save. Same single ship, seven earned points, one spent and 540 seconds. Re-entered Yankı and returned. Inspected both the skill tree and FTB book. Left for the Overworld, shortened remaining timer to two seconds, observed automatic return aboard and recharge to 32 seconds.
- `tools/test-newworld-instance.ps1` with `-PendingCurseForgeScan` verified disk files, 320 locked entries, 313 active JARs, quests and KubeJS. `tools/build-curseforge-package.ps1 -OutputDirectory .\dist\echo` produced a ZIP checked for CRC, paths, manifest and exactly three override JARs. No personal files or probe in the ZIP.

### Failed

- Earlier candidates exposed a Sodium incompatibility, invalid old Botania recipes, a Doctor EMC resource still loaded under an override, unsafe terrain and a bridge link that updated too late. Repaired and retested those cases. Some external model, tag and EMI/JEI recipe errors remain in the log.
- The CurseForge catalogue still held 295 records including local files from the previous set. Normal metadata verification is outstanding. Do not refresh the lock from that catalogue.

### Not tested

- Full unassisted completion of all 100 quests, balance on different seeds, all external recipes and machines, old-world migration, death, multiplayer, protected areas, laptop import or launching through the user's actual CurseForge UI.

## Next executable step

Restart CurseForge, avoid Update All, and run the regular profile check in [installation notes](../../docs/maintenance/2026-12-28-echo.md). For a stale laptop use a full backed-up import. In a new Survival world take Nabız, collect wood, return, and time the path to Köz using ordinary materials.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Expeditions](../../docs/21_Tanik_Sefer.md) · [Chapter 1](../../docs/20_Chapter_1_Kurtarma.md) · [Previous session](2026-12-27_desktop_chapter1.md)
