# 2026-12-31 — REDDRAGON07 — Tanık instruments .96

Status • Verified in an isolated client, desktop installed, player acceptance open
Branch • main, starting at `59b9a9df9608acdaa4ad699c28cec5c688823b6f`

- `NewWorldCore-1.21.1-NeoForge-0.5.96.0-alpha-instruments.jar` (4297323 bytes) SHA-256 `acd98133b716e33e801f1a2c2bb308ff5e04ea77fa8611653eec28f13e3a0fd6`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` (4775735 bytes) SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Use the Tanık home screen style and size across the pictured panels and subpages. Split the route computer, manage upgrades at the corresponding machine and fix the disappearing radar sweep close to the navigation wall. Offer modular ship decoration ideas before building.

## Starting state

Desktop on .95 with native walls. Keep existing ship layouts, old test world name and laptop hold. No ComputerCraft dependency.

## Decisions and changes

- `src-patches/newworldcore` now builds five instrument screen adapters through `InstrumentScreen`, `Tanik` and `TabletFrame`. The two inventory-dependent legacy ASM hooks remain. Ship overview shows separate FE and WE meters. Radar contains structure, geology, filter and upgrade tabs. The route CPU separates flight plan and jump list. The transmitted hop preview has six entries. Radar access is checked against the exact menu and block. The bridge and lower deck share ship state.
- `DeckMenu`, `DeckScreen`, `MachinePanel`, `MachineParts` and `Auxiliary` separate overview and service functions. Keep the existing matrix banks, mining state and research-based 2,000–100,000 FE/t reactor. As initial balancing, each shield or gravity regulator accepts three permanent efficiency coils for a maximum 30% reduction. The wall renderer now uses opaque depth-tested faces and hands. The earlier translucent sort could cover part of the sweep.
- [Panel gallery](../../docs/Gemi_Donanimi.md#tanık-panelleri) and [18 decor ideas](../../docs/Kopru_Dekor.md) distinguish game captures from generated concepts. No new decor blocks, world changes or laptop sync.
- Desktop backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-instruments96-20261231-142243` verified 5,403 files covering 12 saves, 29 schematics and both project JARs. Only NewWorldCore was replaced. Repository updates include the lock, mod list, checks, release docs and roadmap.

## Verification

### Passed

- Java 21 `tools/build-newworldcore-geology-patch.ps1` from the pinned .57 baseline and its smoke tests. Embedded patch manifest matches source. `tools/chapter1/check.py` and `check_compat.py` with the final client audit checked 231 quests, 42 skills, 149 locks, 30 active and 15 optional compatibility entries, and 23 book categories.
- Three offline NeoForge 21.1.268 test runs against copies, final run using the previous test save. Client exited normally. The final run opened 13 physical controls plus the tablet. The radar and bridge both reported R0 → R1 → R0. Mining reported 1×1 → 3×3 → 1×1. The two-hop fixture returned 511 + 338 blocks at 512 range. Reopened shield and gravity pages retained one coil each and showed 900 and 450 FE/t. Creative mode covered the UI, navigation data used a seeded destination.
- A pixel check of the bright leading line on the final navigation wall found it in all 26 front and 13 oblique frames across all eight angular sectors at both viewpoints. Screenshots are from a 1600 × 900 client.
- `tools/build-curseforge-package.ps1` produced `dist/community96/New-World-development.zip`, SHA-256 `71f5798f1d750aae1f3e94acaaa0961d34befb7f17c4e31e91cb7369d28ac99e`. CRC, manifest, two hashes, 27 layouts and exclusions passed. Full `tools/test-newworld-instance.ps1` passed including launcher checks, 316 pinned add-ons, 308 active JARs and shared files. Separately matched the 27 desktop schematic hashes.

### Issues found and resolved

- Initial smoke checks caught gauge bounds and missing link header details. The first UI build left empty base mining values and raw route states. Corrected and retested. Updated the JAR assertions to exercise the five new adapters and guard against double scaling.
- FTB saved a four-page order permutation on the desktop. Each page was identical to its canonical game rewrite except for `order_index`. `tools/test-newworld-instance.ps1` and `tools/chapter1/ftb-order-variant.json` accept only the complete observed alternative set with the original source hashes. No quest file was changed.

### Not tested

Survival inventory payments, maximum-tuning balance, custom shader packs, all UI scale settings, multiplayer and a full planetary flight remain open. Other station inventories and room travel screens keep their existing layouts.

## Next executable step

Use **New World - Köprü Ekranları .95 [TEST]** with core .96 on desktop. Evaluate the new pages at the player's scale. Record the chosen decor codes before editing any bridge template.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Previous bridge work](2026-12-31_desktop_bridge.md)
