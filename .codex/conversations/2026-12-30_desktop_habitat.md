# 2026-12-30 · REDDRAGON07 · Life deck preview

Status • Creative placement and reload verified on main from `0d435564f6f48bca6b1d7480ed15da814440725d`. Player review pending.

## User goal

Try a kitchen, a small hydroponics bay, decontamination and an infirmary using existing mod blocks. Drop sleep and fatigue for the partly bionic character.

## Starting state

The desktop retained the two Casting .87 profile binaries. SHA-256 values verified with Get-FileHash.

- `NewWorldCore-1.21.1-NeoForge-0.5.87.0-alpha-casting.jar` · `62acbd3ecf4c12d5a2a29abe1eea6012ebaeaf4045d0f67305ad05d9a59989ef`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.21-Voyage.jar` · `cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc`

## Decisions

Keep a three-block aisle, four growing trays, two wash positions and an operating table. No bunks. No new mod dependency. Keep the preview separate from the ship.

## Changes

- Optional data pack in `structures/nw_yasam`, [creative setup](../../docs/Yasam_Guvertesi_Test.md), document index, roadmap, memory and handoff. No pins or installation scripts changed.
- Added a separate creative save to the closed desktop profile using a new folder and exclusive file copies. All six files matched their source hashes. No old save, settings or JAR changed. World, captures, logs and test harness stay local.

## Verification

### Passed

- Minecraft 1.21.1 with NeoForge 21.1.268, the 310 profile JARs and a temporary test harness in an isolated client. Ran `PlaceCommand.placeTemplate` and compared block IDs to template entries. Reopened a clean save copy in creative at 7 81 13, resolved all five templates from the pack and placed an extra combined deck only on the test copy.
- Verified twice after reload with no mismatched IDs across 748 combined positions and 168 kitchen, 166 decontamination, 171 hydroponics and 164 infirmary positions. Reviewed five in-game screenshots. Combined template SHA-256 `ebf444be4199ffbb089e9373698111f3baac971dc03c72100bfe16a48f0df039`.
- The survey code reports no owned ship in this standalone test world. No ship is required to view the rooms.

### Failed

Early cabinets disappeared and some vent textures were missing. Switched to crates, lockers and technical vents before the passing run.

### Not tested

Co-op clearance, actual bridge fit and survival balance. The layout provides no custom treatments, suit cleaning or connected growing system.

## Next executable step

Enter the separate desktop test world and walk the aisle, then check access to all four trays and both wash positions. Wait for layout approval before touching live ship structures.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Casting](2026-12-29_desktop_casting.md) · [Handoff](../HANDOFF.md)
