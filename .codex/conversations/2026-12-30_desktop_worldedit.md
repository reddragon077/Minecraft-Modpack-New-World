# 2026-12-30 — desktop — WorldEdit stations and interior kits .92

Status: verified for the tests below
Branch/commit: main, starting at 1586d39fc363c1c6dbe93275c81f928ff82c144d
Build: `NewWorldCore-1.21.1-NeoForge-0.5.92.0-alpha-worldedit.jar` (4275995 bytes) SHA-256 `f621ee36f75b2bd34fd5bb756ec67b6a6fa89a060b10e33a5afa4aedadf8c730`
Doctor: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.21-Voyage.jar` (4781299 bytes) SHA-256 `cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc`

## User goal

Polish the equipment and supply paste-ready WorldEdit schematics. The player will design and place the rooms and bridge.

## Starting state

REDDRAGON07. The player confirmed the bridge monitor repair on `NewWorldCore-1.21.1-NeoForge-0.5.91.1-alpha-telemetry.jar` SHA-256 `f2dd11c2fd7da80bcd8752fcdd88e96647826cdcf1027d0fbdb519cc386476bf`. Eight single templates and two local bridge templates in the desktop profile.

## Decisions

- Preserve the three lower-deck machines and the CC endpoint. Pasted stations in the same ship operate their existing module inventories. Keep the original controllers, shells, modem and cables loaded and intact. Outside a ship, use the models to plan.
- Keep the eight original offsets. The seven new schematics face north, two blocks south of the player. The decontamination grate replaces four floor blocks. No automatic placement in an existing world.
- Only publish the 15 named equipment schematics in the distribution. Keep the player's own WorldEdit files unchanged.

## Changes

- MatrixStation, MatrixRenderer, MatrixBank, DeckBlocks and DeckMenu implement rotatable station rendering, shell checks and linked upgrades. Hardware, industrial art and patch build scripts add service details, equipment indicators and adaptive CC label widths.
- tools/chapter1/shipkit.py, structures/nw_kit, package script, mod list, lock, manifest, gallery, installation and player guides updated.
- Closed desktop backup at `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-worldedit-20261230-205752`. Verified all 5130 save files across ten worlds. Backed up the previous core and schematics, installed a single .92 core and seven new files. All ten existing schematics remained byte-identical.

## Verification

### Passed

- tools/build-newworldcore-geology-patch.ps1 on the pinned .57 base and navigation smoke test passed. shipkit.py byte-checked all 15 templates. check.py and check_compat.py on the prior .91 registry export passed, including 231 quests, 42 skills and 77 crafting locks.
- Isolated NeoForge 21.1.268 client, WorldEdit 7.3.8. Tested 15 templates at four rotations with actual paste, state and undo checks. In a test ship, opened FE, engine and Warp. Inserting a cell changed the original FE count from five to six. Removal restored five.
- After adjusting monitor label widths, relaunched a copy of that save with the final core. Repeated the FE cycle, opened all three stations, a rotated engine, the galley hob and medical chair. Verified the wired modem ID 3, ship ID, READY state and actual CC screen contents twice. Turkish monitor showed the full FE capacity, WE and estimated cost.
- tools/test-newworld-instance.ps1 -PendingCurseForgeScan verified the desktop with 317 pinned addons and 310 active JARs. The profile core hash and 15 distributed templates match the repository. Verified both ZIPs under dist/community92 with CRC and matching schematic bytes. Full package has all other config files and the pinned .92 core, without saves or private schematics.

### Failed

- First rotated panel probe clicked east of the origin instead of west. Corrected the test coordinate to (−13,201,−6). The same saved motor opened after reload.
- First trial package inherited two bridge drafts through the config copy. Changed staging to exclude the source schematics directory and verified exactly 15 curated files after rebuilding.

### Not tested

- Personal saves, laptop, launcher catalogue refresh, final player-designed bridge, planetary round trip and multiplayer. Existing survival builds were left alone.

## Next executable step

After the player selects a layout, check panel reach, bridge monitor, module persistence and tour access in a separate copy before considering any relocation of the controllers.

## References

[15 templates](../../structures/nw_kit/README.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Telemetry repair](2026-12-30_desktop_telemetry.md)
