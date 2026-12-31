# 2026-12-31 — REDDRAGON07 — Native bridge displays .95

Status • desktop verified, player review pending. Started from `main` at `71482c7e3fc74ea3fb431ba5421cba33655eaa1d`.

## User goal

Implement the [three bridge concepts](2026-12-31_desktop_displays.md), remove ComputerCraft and let the player plan the new geometry inside the game. Keep laptop sync paused.

## Changes

- [In-game screenshots](../../docs/Gemi_Donanimi.md#köprü-ekranları) and [27 public layouts](../../structures/nw_kit/README.md). Existing walls retain 7×6 and 5×4 footprints. Added `nw_wall_ship`, `nw_wall_nav`, `nw_wall_mine`, `nw_walls`, `nw_lights` and optional `nw_bridge_demo` with lights, stairs and sloped braces. No automatic remodel.
- `BridgeWall`, `BridgeFeed`, `BridgeRenderer`, `BridgeArt`, `BridgeUpgrade` and `BridgeLoadMixin` under src-patches/newworldcore. One block entity per panel. One shared owner snapshot per second when nearby, heartbeat every 60 ticks, no per-tile tickers. Right-click opens existing tablet pages. No new machine authority.
- [Build instructions](../../tools/chapter1/README.md). Patched the stock template, removed Lua and peripheral registration, retired CC and Advanced Peripherals, disabled their optional integrations and removed the two JEI sort labels. Updated pack-lock, manifest, tools, KubeJS and the five FTB tasks, retaining IDs for continuity.
- `NewWorldCore-1.21.1-NeoForge-0.5.95.0-alpha-bridge.jar` (4283024 bytes) SHA-256 `fac16615a0402ae5e5d4b62482b38b94778e4c4a9e1462714363a6550f3b88a7`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` (4775735 bytes) SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## Verification

- Ran `tools/build-newworldcore-geology-patch.ps1` and smoke tests, `BridgeTemplate` (3 anchors, 79 panes, 80 retired blocks) and `BridgeMigrationTest` (12 stock and edited chunk cases including missing anchors, preserved block entity data, packed indices and idempotent reload).
- Isolated NeoForge 21.1.268 clients without either retired mod. Fresh and copied .94 test ship loaded the three anchors. The old test copy logged discarded cable entities and recipe book entries. The first render clipped the WE label. Adjusted sizing and verified the final image. An early test harness queried a disconnected player during teardown. The two final client runs exited cleanly.
- Final fresh .95 seed and relog verified tablet Overview, Navigation and Mining by clicking the display glass. Selected a synthetic Campsite by test fixture for the 849-block bearing check. Observed actual scanning, brake release clearing the switch, all six WorldEdit pastes, persistent demo panel and blanked readings in spectator mode. No synthetic discovery, probe or staged player state shipped. Unrelated third-party resource warnings remain.
- `check.py --core … --export …` verified 231 quests, 600 unique IDs, 42 skills, 182 project items, 149 recipe locks and starter closure. The first check lacked Quark's charcoal-to-black-dye path, then passed with that specific registered recipe. `check_compat.py --export …` verified 30 active recipes, 15 optional exclusions and 23 categories. All six KubeJS server scripts loaded with zero errors and zero warnings.
- Verified package CRC, both fork hashes, 316 pins, 27 schematic byte matches, no retired folders or bundled saves. Desktop ZIP `dist/community95/New-World-development.zip` SHA-256 `c9922ec704c26626ee358c9935b1f4a77e96a14e58649a7c83428fe8275bb07c`.
- Game closed. Verified 5,175 source and backup hashes including 11 saves, 23 schematic-folder files, previous mods and affected settings at `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-bridge95-20261231-130847`. Backed up the JEI order separately there. Archived four previous JARs and retired configs. Installed the two forks, support files, six schematics and a blank `NW-Kopru-Ekranlari-95-TEST` seed. `tools/test-newworld-instance.ps1 -PendingCurseForgeScan` passed with 316 pins, 308 active JARs and matching script/quest data. Verified all 27 profile layouts. No personal world was opened.

## Next executable step

Open **New World - Köprü Ekranları .95 [TEST]** on desktop and check viewing distance and placement. For the combined wall, use a clear 21×3×8 area in the ship, face south, load `nw_bridge_demo` and paste with `-a`. The player decides the final layout. Launcher catalogue scan, nonstandard wall sizes and rotations, real travel/loaded-route costs, co-op and laptop sync were not tested. Other CC and Advanced Peripherals items can disappear when old worlds are opened. Preserve offline backups.
