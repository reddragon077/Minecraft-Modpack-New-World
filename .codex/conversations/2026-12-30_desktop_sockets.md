# 2026-12-30 — desktop — Physical matrix sockets .93

Status: verified for the cases below
Branch/commit: main, starting at 5be9b5f8af2b80ada34a01ac85d3eb05309c3d4e
Build: `NewWorldCore-1.21.1-NeoForge-0.5.93.0-alpha-sockets.jar` (4280426 bytes) SHA-256 `8c18b349ffbf4ff3f4b2a5d5c7e80480673b11bc37c59b328bd3d555b13fa579`
Doctor: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.21-Voyage.jar` (4781299 bytes) SHA-256 `cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc`

## User goal

Permanently install modules on the actual machine. Once eight of a tier have been installed and the next study is complete, let the player reuse those sockets at the next tier.

## Starting state

RedDragon07 on .92, clean main fast-forward checked. Desktop profile and previous six quest files matched before deployment. Prior core `NewWorldCore-1.21.1-NeoForge-0.5.92.0-alpha-worldedit.jar` SHA-256 `f621ee36f75b2bd34fd5bb756ec67b6a6fa89a060b10e33a5afa4aedadf8c730`.

## Decisions

- Four independent rows each for power and warp. Keep the six legacy positions per row plus two spare shell positions. Each position keeps its highest installed MK. A separate marker on the rear roof records the accepting tier. Advancing the row does not erase module weight. Higher legacy modules count in later stages as well.
- MK1 to MK8 use Power, Metallurgy, ME network, Electronics, Köz sample, Kırağı sample, Arşiv sample and Yarık sample. Recipes follow the corresponding research. The main-hand hit must match an open physical socket. No refunds or menu commands. Engine retains three distinct five-socket rows and two one-off drives.
- Existing .92 schematics remain byte-identical. Keep the original controller and wiring. Pasted stations share the original slots. Avoid using personal worlds for automated probes.

## Changes

- MatrixBank, MatrixStation, MatrixRenderer, DeckBlocks, DeckMenu, DeckScreen, ChapterOne and ResearchStages. Updated patch manifest, core, pack lock, mod list, scripts generating the quest text and checks, both SNBT files, four advancement descriptions, guides and gallery.
- With Minecraft closed, backed up .92, all world files, schematics and affected quests under `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-sockets-20261230-220033`. Installed core plus two languages and fe_tour, warp_tour, engine_tour, drive_install. No schematics replaced.

## Verification

### Passed

- Rebuilt with tools/build-newworldcore-geology-patch.ps1 on the pinned .57 baseline. Navigation and other build smoke checks passed.
- Isolated NeoForge 21.1.268 client with a copy of the .92 test ship. Survival-mode server interactions verified out-of-order filling, invalid family, wrong MK, duplicate clicks, old removal packets, a mixed legacy row, eight emergency capacitors waiting for Metallurgy, automatic opening after granting the study, an independent IO row, the real controller, a rotated engine and a linked Warp station. Live bridge telemetry passed twice.
- Relaunched the saved test copy. Verified 20,750,000 FE capacity, 9,000 WE, MK2 and motor progress. Granted remaining studies in the fixture to test all tiers. Storage reached MK8, 131,075,750,000 total FE with the test reserve. Warp reached 64,000 WE. Extra modules rejected at max. Live monitor retained both values and connected ID.
- check.py --core dist/playable/core94.jar --export dist/playable/s94c/audit and check_compat.py passed on the current registry. 231 quests, 42 skills, 144 resolved crafting restrictions including 67 additional module recipes. Six KubeJS server scripts loaded with zero errors. Package CRC, core hash, all 15 public template files and six quest files checked in dist/community93.
- Desktop test-newworld-instance.ps1 -PendingCurseForgeScan verified 317 pinned addons and 310 active jars. Backup verified 5130 files in ten worlds. All 17 local schematics preserved.

### Failed

- First test assumed five FE weight units meant five occupied MK1 slots. The saved row held one MK2 and one MK1. Corrected the fixture and isolated later teleports. Initial labels overlapped the last socket. Adjusted the renderer and hit spacing together. Rebuilt and repeated successfully.

### Not tested

- The whole survival research campaign, all possible rotations and recipes by hand, a planetary round trip, co-op, private worlds, launcher catalogue refresh and laptop deployment.

## Next executable step

Use a test copy to review the physical socket layout with the player. Preserve controllers and cabling when they place their bridge. Verify their selected layout and flight on a separate copy.

## References

[Physical sockets](../../docs/Gemi_Donanimi.md#fiziksel-yuvalar) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [WorldEdit .92](2026-12-30_desktop_worldedit.md)
