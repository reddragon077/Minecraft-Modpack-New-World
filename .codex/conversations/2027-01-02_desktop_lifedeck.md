# 2027-01-02 — REDDRAGON07 — Starter life deck

Status: `verified` for the solo checks below • Stage 12 partial
Branch/commit: `main` / base `34fcb979443dfd4e693c1d0b8c9ba6cf2cc0a9d0`. Find the release with `git log -1 -- .codex/conversations/2027-01-02_desktop_lifedeck.md`.

- `NewWorldCore-1.21.1-NeoForge-0.5.114.0-alpha-lifedeck.jar` (9,219,563 bytes) SHA-256 `4dfb45c5682c8725b084279d8f8085ba3052770cadfad9465bef0c589168a36b`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` (4,775,735 bytes, unchanged) SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Start with the galley, infirmary and decontamination facilities on board. Teach basic use through quests. Add the actual tour stops after the player finishes the interior design.

## Starting state

Clean synced .113 desktop with a passing profile check. Manual cooking already worked on a placed hob. The unmodified starting bridge had no stations. The book awarded a hob after the first expedition, tied bottled water to Power and taught washing during Köz preparation.

## Decisions

- Use the existing personal İkinci deri lesson (N → Sefer → Kask) for access to all three stations. Keep manual use independent of research, first return and the remainder of the tour. Keep Creative access for builders.
- Keep duplicate machine production, automated cooking, hydroponics and advanced recipe progression intact. Preserve the entire main path, research and life support times. Do not mandate injury, contamination or a room visit.
- Keep the water reward ID and replace the spare stove with one honey bottle. No repeat claim. Keep the rinse task ID when moving it to the new care page.

## Changes

- `LifeDeck` checks the stock floor and free space before the one-time installation during new ship commissioning. Stations face the central aisle at Y 124. The interaction and quest checks follow the blocks when moved. A changed footprint skips the installation. Existing ships keep their layouts.
- The deck menu and item port check access on the server, including panel validity and machine operation. A working chair and diagnostic arm or a complete rinse cabin allow free checks. Positive healing and actual washing have separate goals. JEI describes the requirements.
- Updated chapter generator, checks, FTB pages, translations, advancements, build lock and player guides. Gemi Mutfağı and Revir ve Arındırma open together. The three optional tutorial chapters suppress early chapter completion messages while leaving individual quest notices on.
- Verified a 5,448 file backup at `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-life114-20270102-023040` before deployment with Minecraft closed. Installed the new core, 35 chapter files, both language files and 11 advancements. Left the old JAR outside mods.

## Verification

### Passed

- Java 21 build and smoke tests. Generated 37 pages, 261 quests and 695 unique IDs. All 682 previous chapter, quest, task and reward IDs retained. The 113 side quests include the 3 new lessons. There are 169 item and 92 action goals.
- Isolated Normal Survival, seed 881123, real server menu calls with automated movement. Before İkinci deri all four primary blocks rejected normal and Shift access. After the helmet step the starter ingredients yielded a 450 FE sandwich before clearance, first return or Power. Two water reward attempts gave one honey bottle. Filled a glass bottle, checked a healthy player and a clean suit, healed 10 → 14 and washed 55 → 0 dust. Verified the port opens. The hob held ingredients until Power was enabled, then produced a sandwich. Eight advancement, FTB task and quest triples persisted. The probe supplied glass and water, set health, dust and finally the Power flag. No time acceleration.
- A copy of the .113 test save kept the three installation areas clear. An added hob worked immediately. Reclaiming the old reward gave no honey. All six kitchen goals and the moved washing goal survived in the advancement and FTB records.
- CurseForge development ZIP passed CRC checks. Both locked project JARs and all 48 changed or added profile files matched their source hashes. No probe or personal saves in the archive.
- Final isolated run confirmed the FTB chapter setting on all three pages, the saved eight triples and both automation states. Captured FTB rewrites for all 37 chapters, groups and data. Six of six KubeJS server scripts loaded with zero errors and warnings. JEI probe returned 205.
- `tools/chapter1/check.py --core dist/playable/life114/core.jar --export dist/playable/life114c/audit` and `tools/chapter1/check_compat.py --export dist/playable/life114c/audit` passed with 132 galley recipes, 203 locks and 31 active, 14 optional and 23 book categories.
- Rechecked all 5,403 files from 12 saves and 31 schematics after install. All matched, as did 48 deployed profile files and both project JARs. Strict `tools/test-newworld-instance.ps1` passed after launcher indexing. NeoForge 21.1.268, 320 pinned addons, 312 active JARs.

### Failed

- The first probe assumed an empty hotbar slot. The starter bread occupied it. The corrected probe makes space before interacting. The first complete run exposed an early chapter toast because FTB counts optional-only chapters as complete after one task.
- Initial strict check reported a stale catalogue. The file checks and subsequent strict run passed. The Ecologics pale moss loot error and Curios unregistered example slot also appear in the .113 log and remain outside this change.

### Not tested

- Unassisted second seed, final WorldEdit interior, co-op, dedicated server and a new end-to-end Köz round trip. Laptop sync remains paused.

## Next executable step

Walk the player's final deck, update the directions and add tour stops for the three stations. Check that the tour can finish while healthy and clean.

## References

[Previous record](2027-01-02_desktop_preflight.md) · [Player guide](../../docs/Gemi_Mutfagi.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md).
