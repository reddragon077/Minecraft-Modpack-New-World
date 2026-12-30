# 2026-12-30 · REDDRAGON07 · Ship hardware concepts

Planning only on `main` from `4a2dc5c0ba42fd8bf08cc893d2459fa6da5495fe`. [Casting .87 build hashes](2026-12-30_desktop_habitat.md#starting-state) remain current.

## User goal and decisions

Own ship-specific blocks, models, panels and behavior in NewWorldCore. Explore a multiblock research scanner and a tool refit bench. Separate optional technology from ship infrastructure. Visual direction and changes to existing quest gates remain proposals.

## Changes

Documented the [room layout and constraints](../../docs/Yasam_Guvertesi_Test.md#araştırma-ve-geliştirme) and updated the [roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md#gemi-donanımı), project memory, handoff and index. The local concept gallery is separate from the pack.

## Verification

- Read the compressed ARS laboratory template and compared it to the generator and desktop file. The 15 × 6 × 13 layout has 11 free positions plus the console in the proposed scanner and 12 free positions for the bench. Neither footprint enters the central aisle.
- Checked the installed core with Get-FileHash and javap. The two relevant desktop FTB chapter files match Git. Trace the dependencies in `tools/chapter1/quests.py`, `05_signal.snbt`, `25_celestech.snbt`, `chapter_one.js`, `ChapterOne.archive`, `ResearchStages` and `Expedition.chart`. Stellar Fabricator gates chapter completion and thus the fifth chart. The first chart uses jump_calc.
- No builds, saves, mod removals, model conversions, recipe edits or gameplay tests. Room fit is a static check only.

## Next design step

Prototype the scanner with the old console as its anchor in a disposable copy. Check the starting bay separately from the ARS laboratory. Verify room recognition and safe handling of upgrades in existing saves before changing shipped templates.
