# 2027-01-01 — REDDRAGON07 desktop — Matrix diagnostics and Station 11

Status: `verified` within the single-player checks below. Stage 12 remains partial.
Branch/commit: `main` / base `c7c9c967608a66a58c50937d8b747a30d7754d1b`. Resolve this revision with `git log -1 -- .codex/conversations/2027-01-01_desktop_diagnostics.md`.

- `NewWorldCore-1.21.1-NeoForge-0.5.111.0-alpha-diagnostics.jar` (9180928 bytes) SHA-256 `fc4f860752a32c8a95bd0482ef7e336f3bf966f742c914d362fd5edf16009760`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` (4775735 bytes) SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Continue the remaining ship warning checks, then connect the first Yeryüzü field trip to actual research.

## Starting state

Clean desktop main, fetch and fast-forward pull. Strict profile check passed on .110, NeoForge 21.1.268. Recovery and expedition tiers already covered. Preserve the original ship and keep the laptop paused.

## Decisions

- The existing in-game matrix menu owns the inspection and the two-step, timed motor test. Only the owner in the landed ship with the brake engaged can start it. No permanent disconnect button or controller removal.
- Station 11 uses a personal surface signal. Keep terrain and player builds untouched. Require a sample of the signal for a new laboratory. Preserve previous lab access on board.
- Align ME crafting, pattern encoding and player-submitted crafting jobs with the AStages recipe rules. Keep processing patterns and machine-only sources unchanged.

## Changes

- NewWorldCore player code in MatrixService, MatrixBank, DeckMenu, DeckScreen, MachinePanel, Voyage and HudText handles the maintenance controls and flight interlock.
- EchoSurvey, EchoPanel, Expedition, PlayerShipScreen, HelmPanel and the ChapterOne, ShipConstruction and Station classes handle the receiver and first study.
- MeResearch and three mixins check the recipe ID when showing an output, encoding or submitting a plan. Registered in newworldcore.mixins.json.
- Updated patch manifest, core JAR, pack-lock, tools/chapter1, two FTB pages, two languages, horizon and echo_data advancements, player guides, screenshots and roadmap.
- Desktop .111 passed the strict profile check on NeoForge 21.1.268 with 320 pins and 312 active JARs. Backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-drive111-20270101-182609` verified 5,410 files across the two builds, changed files, 12 saves and 31 personal schematics. All 5,404 protected file hashes matched after installation. Only the core, two FTB pages, both languages and two advancement files changed.

## Verification

### Passed

- Built with `tools/build-newworldcore-geology-patch.ps1` from the .57 base under Java 21 with ASM 9.8. All 26 smoke groups passed. Ran `python -B -X utf8 tools/chapter1/quests.py`. Old quest and task IDs remain. Added one quest and one task. Ran `tools/chapter1/check.py --core dist/playable/drive111/core.jar --export dist/playable/drive111e/audit` and `tools/chapter1/check_compat.py --export dist/playable/drive111e/audit` with Python. 235 quests, 608 unique IDs, 203 recipe restrictions.
- Launched isolated full-pack game copies with a local test mod. The pre-ME candidate (`82015ed3323cb9fe44570a6ee1cf5589ec84dc12625d782437af1ed96d3bedcf`) and final JAR had identical class bytes for every common class. Only the four ME classes were added, with mixin registration. On the candidate, set Köz targets directly, then called the real flight gate. Both missing drive types rejected, 300 WE remained. Same-world target cleared the warning. Used physical matrix controllers and panel clicks. Confirmed intact cases, no unarmed start, brake requirement, 240 ticks offline with panel closed, manual early reconnect and alert history. See [times](../../docs/18_Ship_Alerts_Runtime_Kabul.md).
- On that candidate the previous lab save received the record on board. Reset the progress in the copy. Supplied field pack, glass and power milestones and a test door position on Yeryüzü. Used sefer inis and don, moved the player to test platforms, observed the 32 and 96 block milestones. The lab refused twice without consuming charcoal. Signal survived the return. Wrong order reset, three ordered panel clicks completed it. Started the study through ChapterOne.run. After 120 seconds of active play the player had four grid boards.
- On the final JAR, one supplied structure record yielded one discovery alert after L1, upgrades to L2 and L3, and a repeat. Multi Builder denied a prepared foundry before Metalürji, then placed it after granting the stage. Inserted one raw iron, cast and 4,000 mB lava. Activated tap programmatically. Table interaction delivered one ingot with both advancements, reusable cast and 3,964 mB remaining.
- Final build, KubeJS loaded 5/5 startup, 2/2 client and 6/6 server scripts without script errors. JEI verified 201 entries over nine station categories. Lab housing and Powah dielectric casing disappeared from JEI until grid research was granted in the fixture. Vanilla crafting and placed AE2 terminal menus gave no housing before the stage and eight afterwards. A blank pattern remained before and encoded afterwards. Oak planks worked in both states.
- Powered ME grid with a 4k CPU, drive, pattern provider and molecular assembler. Injected a previously encoded lab housing pattern, then used the real AE2 crafting calculator with a player source and the live terminal node. Both plans were complete. The first submission returned INCOMPLETE_PLAN with no stock loss. After unlock the same ingredients (4 iron, 4 stone, 1 board) became 8 lab housings in the storage cell. No manual plan fallback ran in this test.
- Final build, damaged a real upper corner of the engine in the test copy during an outage. Inspection reported a missing casing during and after the timer. Restored it and inspected again. Overview changed to ready. Releasing the brake mid-test restored local flight authorization. In the field, a correct signal attempt from eight blocks failed. Remeasurement centered the signal on the player. Adding a roof rejected tuning and input until removed.
- Normal game shutdown with 10 seconds remaining and local flight denied. Opened a copy of that save. Transient unknown telemetry cleared to ready, active room, 300/1000 WE, flight allowed at ticks 60 and 120. Built a station from real blocks in the test world. The intact remote panel closed the flight gate and restored it. Incomplete station, stale menu, out-of-range click and spectator interaction all failed to start a test.
- `tools/build-curseforge-package.ps1 -OutputDirectory dist/community111` and Python archive validation passed. Verified 320 pins, two fork hashes, 29 schematics and six changed runtime files. Ran `tools/test-newworld-instance.ps1 -InstanceRoot <desktop profile>` after installation and compared player files with the verified backup.

### Failed

- The earlier candidate allowed ME crafting and encoding despite a locked workbench recipe. Corrected before release and repeated on the powered network. An initial fixture lacked a CPU. A subsequent calculator call lacked the terminal node so it returned empty simulation plans. The final test supplied both.
- A first attempt at a casing fault used an air block in the old room footprint. The same-tick confirmation was refused by the normal input cooldown. Discarded this run for damage evidence.
- A leftover JEI watcher in the isolated damage test reported a missing field in the test mod. Removed the stale test class before reload. The earlier isolated JEI checks passed independently. The distributed archive contains no probe classes.
- The first strict comparison saw the previous CurseForge catalogue. After the launcher refreshed, the same strict command passed without modifying its metadata or skipping any checks.
- The existing AE2 Useful Utilities / JEI bookmark mixin incompatibility was still logged. Other unrelated loot and model warnings persist. See [known issues](../../docs/Known%20Issues.md).

### Not tested

- No complete fresh survival trip from the original exterior door through scouting, mining, research and first pour. No generated ruin, fully equipped interplanetary flight, other player, dedicated server, force kill or long-run performance acceptance.
- The powered network test used server menu and crafting APIs. It did not exercise every UI shortcut, all intermediate recipes or unattended machine-initiated orders. No old save was opened in the personal profile.

## Next executable step

Continue Stage 12 on a disposable server with a second player. Check non-owner access to both matrix interfaces and spectator access to the main controller, then compare the two personal warning histories. On a fresh solo ship follow the exterior door, 32 and 96 blocks, Station 11, Power, deposit analysis, Metallurgy and first pour without supplied flags or material. Keep the laptop paused.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Station 11](../../docs/21_Tanik_Sefer.md#istasyon-11) · [Previous session](2027-01-01_desktop_clone.md)
