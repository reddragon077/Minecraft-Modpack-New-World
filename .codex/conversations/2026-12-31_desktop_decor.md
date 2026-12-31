# 2026-12-31 — REDDRAGON07 — three interior sets

Status: verified on a desktop test copy

Branch/commit: main, change following `daa5ab7d75c6f67d0e9f22a457ffe436a96300e7`

## User goal

Provide every A1–C6 part from the three concept sheets for manual building. The player decides which pieces go on each deck.

## Starting state

Clean desktop .96, fast-forward only sync with GitHub main. The three concepts existed in the repository. The player’s personal bridge and the starter ship were left in place.

## Decisions

- Ayaz for the galley and infirmary, Köz (Kor on the concept sheet) for engineering and Yörünge for the bridge. Each set has six interchangeable building pieces. No layout enforcement.
- Use the existing Güç unlock for crafting. No extra energy or new block entity is required. Preserve the existing lamps, braces, stair and displays. Leave laptop sync on hold.

## Changes

- `ShipDecor.java`, `DeckBlocks.java`, `ResearchStages.java`, the patch manifest and `tools/chapter1/{decor,hardware,check,shipkit}.py` register the fittings, build their assets and check recipes, state coverage and clipboard content.
- `structures/nw_kit/nw_dekor.schem` and the package whitelist add a single optional WorldEdit gallery. Updated both readmes, the kit and interior guides, package lock, mod list and handoff.
- The .96 JARs and lock were backed up locally before replacement. The desktop profile backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-decor97-20261231-144703` verified 5,403 files, including 12 saves, 29 local schematics and the two custom JARs. Install only the new core and one additional schematic. Preserve all earlier layouts.
- `NewWorldCore-1.21.1-NeoForge-0.5.97.0-alpha-decor.jar` · 4,423,054 bytes · SHA-256 `89fe46c12f65f65ce2e2cfd361a13854eb4dc8c23cb8c26432961e75afa89c57`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` · unchanged · SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`
- `nw_dekor.schem` SHA-256 `2cfa57bf1290edffeb68266be47b102a8f742ae3d99ab6e0e8d089b81bce050a`

## Verification

### Passed

- `tools/build-newworldcore-geology-patch.ps1` from the pinned .57 baseline, `shipkit.py --write`, and `check.py --core`. The existing 27 layouts stayed byte-identical.
- `tools/build-curseforge-package.ps1` with CRC, manifest and hash checks on `dist/community97final/New-World-development.zip`. All 28 layouts matched. Both custom JARs and 316 references, no worlds, logs or probes. SHA-256 `e135685734ce98dd73a2807c3ec5634916ff9baed898cec22f8e7edace6188a5`.

- On a disposable copy the final NeoForge client loaded the actual pack with a local probe, separate from the player profile. WorldEdit pasted 636 blocks with 18 unique fittings. The creative tab contained all 18 Turkish names. All 216 placement contexts (6 faces, 2 crouch states), 122 nonempty shapes with rotation and mirror round trips, and 18 tagged pickaxe drops passed. Kept four game captures. No probe included in the package.
- Server export passed 245 shaped recipe lookups. `tools/chapter1/check.py --core ... --export ...` checked 231 quests, 200 project items, 167 custom recipe locks and ingredient closure. `check_compat.py --export ...` passed for 30 active and 15 optional integrations. Six KubeJS server scripts loaded with zero errors. Unrelated third-party resource warnings remain in the client log.
- Verified the installed profile with `tools/test-newworld-instance.ps1` after launcher refresh. 316 pinned entries, 308 active JARs, one .97 core and 28 matching public layouts. All 29 pre-existing local schematics are unchanged.

### Failed and corrected

- The first strict launcher check reported a catalogue count mismatch. The file checks passed. CurseForge then indexed the new JAR and the complete check passed without bypasses.

- Compilation first rejected a private creative tab constant. The registry key works. The first sample had an upside-down grate surface, unsupported low rails and an extra ceiling row. Updated the grate, added a low plinth and removed the row. An oblique view then exposed overlapping rib faces. Split the casing into ribs and recessed webs and added a face-intersection check.

### Not tested

- Manual survival research before and after unlock, balance of batch costs, long-term play, shaders and laptop. No personal save opened.

## Next executable step

Use a blank creative copy, face south and leave room for 29 × 7 × 7 including one layer of floor. Run `//schem load nw_dekor` and `//paste -a`. Pick the desired parts. Wait for the player’s layout before revising any ship template.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Guide and screenshots](../../docs/Kopru_Dekor.md) · [Previous instruments](2026-12-31_desktop_instruments.md)
