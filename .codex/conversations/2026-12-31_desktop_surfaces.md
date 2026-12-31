# 2026-12-31 — REDDRAGON07 — connected ship surfaces

Status: verified on desktop in an isolated game and installed in the closed desktop profile
Branch/commit: `main`, following `7d40d19f043e2119812e0bca42c4d6425143a198`
Build: `NewWorldCore-1.21.1-NeoForge-0.5.99.0-alpha-surfaces.jar` (8,904,723 bytes) SHA-256 `a72a04ec407c0314c4cd39e4deb5af96e39d6215c0c02f4c9e09e9116573d301`
Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Remove repeated square borders in the Ayaz lab and Yörünge bridge, improve close-up finish quality and carry the treatment through the ship construction kit.

## Starting state

Clean main on .98. The desktop profile contained NewWorldCore .98 (`6735375e5141ea29b4d22abf6d6ab228fa11107233a2ed0d1ff97080a8a51815`), Bridge and 29 shared WorldEdit layouts. The player's ship layout stays under their control.

## Decisions

- Join identical coplanar surfaces on the client when preparing chunk meshes. Keep block IDs, existing shapes, recipes, saved states and light levels. No extra mod, resource pack or server tick is needed.
- Use thin trim on outer edges, inside corners and changes in depth. B1 becomes a copper-edged plane. Keep individual drawer fronts, stairs, fixtures and signs legible. Preserve distinct engineering, bridge and life support palettes.
- C2 connects on the same axis. D2 requires the same finish and attachment plane. D3 requires the same finish and half. Different block IDs retain borders.

## Changes

- Added `ShipSurfaces.java` and shared sprite remapping in `InstrumentFaces.java`. The six new kit blocks and 20 older hull, glass and matrix blocks use 18 finishes. Each has 16 edge sprites plus one inner return covering 47 layouts. Only re-entrant corners require splitting a face.
- Added the JDK generator `tools/chapter1/ShipFinishes.java` to `tools/build-newworldcore-geology-patch.ps1`. Updated decor, outfit, hardware, industrial and finish checks. Main panels are 256 × 256. Redrew lighting, glass, furniture, wall art, machine and matrix finishes. Refreshed the patch manifest, lock, mod list, documentation, gallery and handoff.
- Backed up the closed desktop instance at `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-finish99-20261231-161341`. Verified 12 saves, 31 schematics and the two original custom JARs. Swapped only NewWorldCore. The local probe, temporary profiles, backups and ZIP stay outside Git.

## Verification

### Passed

- Built with JDK 21 and the geology patch script. Generator seam checks and build smoke tests passed. Compared 285 data entries against .98. All matched.
- Ran the isolated 1.21.1 NeoForge 21.1.268 client with the full pack. Both galleries loaded. The second placed 1,003 cells. Exercised 648 placements, 750 states with rotations and mirrors, 54 creative entries, drops and pickaxe coverage, manual and automatic styles, signals, hatches, furniture and fittings.
- A local test probe supplied neighbours to actual baked models for 68,096 face patterns across 26 block IDs. Tested wall edits across x=15/16 in the game, removing a diagonal, removing a side and restoring both. Inspected the kitchen and bridge, LED turns and legacy door and window scene. The final run exited cleanly. No new project model errors. The block atlas remained 16384 × 8192 with four mip levels.
- KubeJS startup 5/5, client 2/2 and server 6/6. Ran `tools/chapter1/check.py` and `check_compat.py` on the final runtime export. Verified 231 quests, 600 unique IDs, 203 recipe locks, 236 project items, 30 active and 15 optional integrations, 306 connected sprites and 138 D1–S6 models.
- Ran `tools/update-mod-list.ps1` and `tools/build-curseforge-package.ps1`. Verified ZIP CRCs, manifest, 29 layout files, both custom JAR hashes and exclusions. Local ZIP SHA-256 `f8e2138f74e91a632c995a2f2143734c3b7fba279d864261e6eba300432e96a6`.
- After installation, all other 5,404 backed-up files matched. Verified the two active custom JARs, all 29 shared layouts and the desktop profile with `tools/test-newworld-instance.ps1`, including the launcher catalogue, 316 pinned add-ons and 308 active JARs.

### Failed

- A seam check caught a small-radius mismatch while developing the generator. Corrected before packaging. The first client pass needed trim at steps and cleaner LED turns. The second pass exposed a need to preserve older matrix colours. Updated and retested in the final build.
- The first profile check during the CurseForge scan reported a catalogue count mismatch. The full check passed after the scan without bypassing it. Pre-existing third-party model and guide messages remain in the client log.

### Not tested

Long-session memory, shader packs, the laptop and personal saves. No desktop player world was opened.

## Next executable step

Review the [in-game captures](../../docs/Kopru_Dekor.md). In a disposable creative copy, compare A1, B1 and C1 at a doorway, then check the two sides of a C2 window and mixed D2/D3 styles. Leave laptop sync paused.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md) · [Previous kit](2026-12-31_desktop_outfit.md) · [Build notes](../../tools/chapter1/README.md)
