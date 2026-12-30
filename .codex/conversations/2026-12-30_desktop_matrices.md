# 2026-12-30 — desktop — Bridge matrices .91

Status: verified for the checks below
Branch/commit: main, starting at fadf3cec405e4cd727a69dd39d98be29168c69df
Build: `NewWorldCore-1.21.1-NeoForge-0.5.91.0-alpha-matrices.jar` (4262755 bytes) SHA-256 `196018d213105ac09898d72a9d873de88a53188d86fc6d6301687393b5f174cb`
Doctor: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.21-Voyage.jar` (4781299 bytes) SHA-256 `cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc`

## User goal

Free space around the bridge with three working multiblock machines. Install upgrades inside their casings and show them in the model. Leave the remaining WorldEdit layout to the player.

## Starting state

REDDRAGON07 ran .90 with three full-size rooms. Laptop last confirmed at .89. Original desktop core `NewWorldCore-1.21.1-NeoForge-0.5.90.0-alpha-industrial.jar` SHA-256 `d07b6efa2e0bf98217356767f8944c9246f1e9a544e6fb1dc6038fc0488196fe`.

## Decisions

- Commission only at creation of a fresh starter ship. Check all three original shells, controllers and expected components before replacing them. Keep the upper bridge, the reactor, lift, emergency reserve, electrical links, flight rules and controller coordinates. No conversion on world load.
- The machines occupy 25 + 25 + 35 blocks of floor instead of 121 + 81 + 63. The 180-block gain includes walkways. Keep the fixed footprints clear of later WorldEdit work.
- Use the existing item and research chains. Slot states live in base blocks. Preserve the three controllers and their protection, storage and flight services. No per-part block entities, new ticker or CelesTech dependency.

## Changes

- NewWorldCore player MatrixBank, MatrixRenderer and MatrixBankMixin, connected through Expedition, BridgeTraining and DeckBlocks/Menu/Screen. Updated mixin config and patch manifest. Added atlas generation and validation to tools/chapter1/{finishes,hardware,industrial}.py.
- Updated quests.py, voyage.py, both FTB language files and three chapter1 advancement descriptions (fe_tour, engine_tour, drive_install). No new quest IDs. Updated core JAR, lock, mod list, guides, roadmap, screenshots and handoff.
- REDDRAGON07 backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-matrices-20261230-140616` includes 4899 hash-verified files from nine worlds plus the old JAR and affected files. Installed one .91 core and five quest files. Added only a fresh creative level.dat to a separate NW-Matrisler-91-TEST directory, SHA-256 `63742ef90d71151e9f90033688c720f1b22dc5891117137ae059770b63e54cdd`. The player's ship generates on first join.

## Verification

### Passed

- Built with tools/build-newworldcore-geology-patch.ps1 and the verified baseline. Packaged with tools/build-curseforge-package.ps1. ZIP CRC clean, core SHA matched, ten schematics, no saves or test harness.
- NeoForge 21.1.268, isolated copies. In a fresh survival world the probe found 422 casing blocks, three linked controllers, zero gaps in the sampled floor and the expected protection boundaries. It granted the first six lessons and research prerequisites for targeted checks. FE interaction at the base and both other stops counted in order. Returning to the entrance awarded clearance.
- FE lock, insert, remove, upgrade, 2250000 → 6250000 capacity, full-store removal rejected. Warp briefly reached 2000 WE capacity. Both drives rejected early installation and accepted it after the appropriate milestones. Five range coils, one stabilizer and one efficiency module registered.
- On a copy of the blank creative test level, before final casing-click and inventory guards, normal proximity completed the three stops. Six cells fit, a seventh stayed in hand. MK8 required research and returned the old part. Six capacitors gave 6000 WE capacity. Screenshots in docs/Gemi_Donanimi.md.
- Reopened a copy of the final .91 survival test. Upgrades and energy persisted, the FE panel opened and all three controllers rescanned successfully.
- A copy of the .89 test save kept all three controller links, original FE bounds, display and RoomControllerMenu. No automatic conversion.
- tools/test-newworld-instance.ps1 -PendingCurseForgeScan verified NeoForge 21.1.268, 317 pinned add-ons, 310 active JARs, quests, KubeJS, JEI preferences and portals on desktop.
- Ran tools/chapter1/check.py and check_compat.py against the final runtime export. 231 quests, 600 unique IDs, 77 crafting locks resolved and compatibility checks passed.

### Failed

- An earlier layout left eight floor gaps. The corrected layout passed the floor check. The first tour probe stood outside the proximity radius. Moving closer verified the proximity path, then an explicit casing visit was added and tested. No unresolved matrix failure in the final targeted checks.

- The .89 copy logged three removed recipe book entries (power_gauge, drive_rotor, warp_lens_unit) retired in .90. No missing controller or matrix connection on this load. Unrelated Patchouli icon warnings and JEI registration delays remain.

### Not tested

- No actual interplanetary trip, co-op, full progression playthrough, long-term FPS measurements, launcher catalog refresh or laptop update. No personal world loaded.

## Next executable step

Open `New World - Matrisler .91 [TEST]` on REDDRAGON07. Crouch twice on the lift at X 0 Z −20, releasing at Y 124. Inspect the walkways and all three panels at Y 110 before planning the rest of the bridge. Later take a disposable ship on a return flight and compare installed modules and energy.

## References

[Guide](../../docs/Gemi_Donanimi.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md) · [.90](2026-12-30_desktop_industrial.md)
