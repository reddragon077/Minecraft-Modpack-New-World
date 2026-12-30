# 2026-12-30 — desktop — Gemi atölyesi

Status: verified in isolated single-player tests
Branch: main from 8de8923
Build: `NewWorldCore-1.21.1-NeoForge-0.5.90.0-alpha-industrial.jar` (4178344 bytes) SHA-256 `d07b6efa2e0bf98217356767f8944c9246f1e9a544e6fb1dc6038fc0488196fe`

## User goal

Bring the models closer to the industrial reference. Keep the original FE, Warp and drive rooms. Leave the ship layout for the player.

## Starting state

Clean REDDRAGON07 main matched origin after fetch and fast-forward check. [Deck .89](2026-12-30_desktop_deck.md) had three compact prebuilt rooms in its separate test world. The laptop received .89 and the gallery earlier. The live ship still uses the original layout.

## Decisions

- Retire the three experimental room schematics and their dedicated instruments from crafting, grid locks and the creative tab. Preserve .89 registry IDs, models and interactions in existing worlds. Leave the gallery save and all personal worlds alone. Original matrix upgrades and footprints stay in place.
- Future matrix art starts with the old parts. An integrated machine with internal upgrade slots is a deferred idea. No reclaimed floor area in the bridge plan.
- Select instrument artwork from adjacent blocks as the client builds meshes. Dynamic readings remain in the working screens. No additional runtime dependencies.

## Changes

- [Models](../../tools/chapter1/industrial.py), [materials](../../tools/chapter1/finishes.py) and InstrumentFaces, hardware and deck builders, two KubeJS chapter scripts, DeckBlocks, ResearchStages, CurseForge packaging, patch manifest, core, lock, roadmap, guides and [gallery](../../docs/Gemi_Donanimi.md).
- All eight active layouts keep their positions. Align the grow light with the tray so their rails meet. The rails are visual only. Keep the intermediate block empty as before.
- Desktop backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-industrial-20261230-125935` includes all nine saves (4,899 files hash-checked), both previous scripts, .89 core and the three unchanged .89 template files. Personal saves were never launched.

## Verification

### Passed

- Built against the pinned .57 baseline with tools/build-newworldcore-geology-patch.ps1. Smoke tests passed. Compared .89 matrix assets, FE, engine and warp block models and non-deck structures, 711 matching entries. Three old accessory models retained.
- Loaded a disposable copy of the .89 gallery on NeoForge 21.1.268 with Sodium. All eight fixtures present and all three old sample rooms scan valid. Reviewed actual screenshots after changing the repeated panels and adding lamp supports. The illustrated stages were set explicitly on the test copy. Separate test planted wheat, advanced two scheduled ticks manually and harvested it. Filled a bottle, washed off poison, healed, teleported to the original stop and toggled it.
- Both chapter1/check.py and check_compat.py passed against that client export. 44 texture assets, 16 active fittings, 3 existing terminals, 175 registered project items, 77 crafting gates, 231 quests and 64 essence results. No KubeJS startup or server script errors. Checked the eight gallery pages, 18 tabs and WorldEdit targets.
- CurseForge package CRC and byte comparisons of core and scripts passed. Eight equipment templates plus both existing bridge schematics. No test world, logs or probe bundled.

- tools/test-newworld-instance.ps1 -PendingCurseForgeScan passed for the installed .90 profile with 317 pinned add-ons and 310 active JARs. Launcher catalogue refresh is separate.

### Observations

- The saved .89 test recipe book logged the three retired recipe IDs twice during its initial load. Reopening a fresh copy of the saved .90 test result logged none of the retired IDs. All eight bays loaded and the stop toggle persisted. Born in Chaos also reports the pre-existing icysweetness model error.

### Not tested

- Performance under load, multiplayer, third-party shaders, flight, the player’s own ship and a .90 laptop launch. No cross-chat instruction or world transfer for .90.

## Next executable step

Review the game captures with the player. For a later requested laptop update protect local Worlds and WorldEdit work. Open the same Donanım Güvertesi test world after updating the JAR and both scripts. No re-paste required.
