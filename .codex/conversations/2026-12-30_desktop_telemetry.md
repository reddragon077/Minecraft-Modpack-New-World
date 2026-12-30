# 2026-12-30 — desktop — Engine telemetry .91.1

Status: verified for the cases below
Branch/commit: main, starting at 83577e64a6ad91fa2ce63701622008d22ca39f10
Build: `NewWorldCore-1.21.1-NeoForge-0.5.91.1-alpha-telemetry.jar` (4264207 bytes) SHA-256 `f2dd11c2fd7da80bcd8752fcdd88e96647826cdcf1027d0fbdb519cc386476bf`
Doctor: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.21-Voyage.jar` (4781299 bytes) SHA-256 `cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc`

## User goal

Restore the bridge monitor after the engine matrix conversion without losing the ship or its upgrades.

## Starting state

REDDRAGON07, New World, `NewWorldCore-1.21.1-NeoForge-0.5.91.0-alpha-matrices.jar`, SHA-256 `196018d213105ac09898d72a9d873de88a53188d86fc6d6301687393b5f174cb`. ENGINE DISPLAY LINK MISSING appeared in the player's .91 test world. Read-only inspection of the saved chunk and a separate .91 test vessel found air at (−10,113,−14) and a disabled `north_off` modem at (−10,113,−13) retaining `newworld_ship` ID 3. The starter template still contained the display and shared modem. The .91.0 conversion cleared this endpoint on the old south wall. The motor controller at (−5,112,−20) remained in place.

## Decisions

Preserve that specific display as part of the wired network. Leave other removed wall blocks out. For existing .91.0 ships, require a loaded, integrated matching motor matrix, the original modem type, orientation and peripheral ID, its cable and an empty endpoint. Keep existing block entities and ask CC to refresh its neighbor. Record completion in the controller data to respect subsequent changes. No world editor, force loading, second controller or new ticker.

## Changes

- MatrixBank.java and ChapterOne.java, patch manifest, owned core, pack lock, mod list, READMEs, changelog, equipment guide, in-game image, roadmap and handoff notes.
- Backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-telemetry-20261230-202111` includes all ten desktop saves (5128 files checked against SHA-256) and the previous core. Installed the new core only, no save edits.

## Verification

### Passed

- Ran tools/build-newworldcore-geology-patch.ps1 with the pinned .57 baseline. The only changed archive entries versus .91.0 were ChapterOne.class, MatrixBank.class and two metadata files. tools/chapter1/check.py and check_compat.py passed with the .91 runtime export. Verified the tools/build-curseforge-package.ps1 ZIP CRC and new core SHA. No saves or test mod in the ZIP.
- Isolated NeoForge 21.1.268, full modpack, copy of a previously saved .91.0 survival test ship. The modem shared `newworld_ship` ID 3 again. The CC capability returned online and the correct ship ID. The actual 7×6 CC monitor terminal showed live FE, 300 WE, five range coils, both drives and a ready engine. Confirmed by two terminal reads and an in-game screenshot. After shutdown the saved chunk retained the display, north_off_peripheral state and controller migration flag.
- A separate fresh creative starter ship from the blank Matrisler .91 test level showed online and READY, 300 WE, a 512-block range, no extra coils and no drives on the live CC monitor. Both runtime terminal checks passed.
- tools/test-newworld-instance.ps1 -PendingCurseForgeScan verified NeoForge 21.1.268, 317 pinned add-ons, 310 active JARs and profile settings. Launcher metadata refresh remains separate.

### Failed

The .91.0 ship registration, upgrade and tour checks did not cover the CC monitor. The display link was missing on the generated .91.0 test save. Retain an end-to-end monitor check in future bridge edits.

### Not tested

The player's actual world was inspected read-only and never launched by the agent. Custom wiring, co-op and laptop were not tested. No flight retest.

## Next executable step

Open the existing Matrisler .91 test world on desktop. Stay on the bridge for about ten seconds. Confirm the main screen shows a live power value, Warp and engine status. Preserve the three positions above in WorldEdit.

## References

[Layout and screenshot](../../docs/Gemi_Donanimi.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Previous](2026-12-30_desktop_matrices.md) · [Handoff](../HANDOFF.md)
