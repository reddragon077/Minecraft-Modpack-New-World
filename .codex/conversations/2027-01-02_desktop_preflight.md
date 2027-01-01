# 2027-01-02 — REDDRAGON07 — First return and Köz preparation

Status: `verified` for the solo checks below • Stage 12 partial
Branch/commit: `main` / base `4b174ca4842cfeb14f1d87f9ff9459582e78fe47`. Find the release with `git log -1 -- .codex/conversations/2027-01-02_desktop_preflight.md`.

- `NewWorldCore-1.21.1-NeoForge-0.5.113.0-alpha-preflight.jar` (9,215,404 bytes) SHA-256 `80eefb78a6fdb26083806e476ddb4d8d0f979333d54f4fcedadff1d233e6eec7`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` (4,775,735 bytes, unchanged) SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Address the Survival findings, teach food preparation early and help the crew pack for the landing and return without changing timers.

## Starting state

Clean synced desktop main on .112. The previous assisted run landed on Köz with one spare pearl, low nutrition and dust exposure. The player had drowned during two expeditions and had to rebuild a blocked casting table.

## Decisions

- Keep the 15 + 5 + 5 + 5 minute exploration clock, 13 required studies (111 minutes, 7,425,000 FE before discounts) and 30-minute Köz calculation. The three environmental studies remain optional at 10 minutes and 340,000 FE total.
- Keep the story path and ship layout intact. Give the first stove once through the quest book. Cooking by hand is available before Power. Automated cooking still needs Power.
- Equipment and spare supplies are recommendations. The first tablet departure opens the live checklist. Existing server flight rules still apply. Count carried pearls and paid credits. Reserve the outbound leg first. On Köz count only the journey home.

## Changes

- `tools/chapter1/preflight.py`, page definitions, generator, checks, FTB digests, book and advancements add six galley and nine preparation quests. Explained Powah power, the first orb and casting. Preserved the 243 existing quest IDs and dependencies.
- `Preflight`, voyage and bridge telemetry, player screen, workshop, visor, deck and production hooks now report real actions, active equipment, driver and supply state. Added a low breath alert and an empty-bucket shortcut for 1–10 mB of residue aboard. Updated the build manifest, lock, guides and screenshots.
- With the game closed, verified 5,450 backup files in `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-flight113-20270102-012113`. Replaced the desktop core and installed 34 FTB pages, two languages and 27 advancement files. Kept the previous build outside mods. No laptop changes.

## Verification

### Passed

- Regenerated with `python -B -X utf8 tools/chapter1/quests.py`. Compared all 626 identifiers on the original 34 pages. The book now contains 258 quests on 36 pages and 685 unique IDs. Build via `tools/build-newworldcore-geology-patch.ps1` passed the smoke suite including reserve tests.
- Used an isolated copy of the .112 test landing in Survival. A local test harness supplied blocks, materials, energy, flags and exposure, and changed the exterior state to test both sides of the trip. No timer acceleration. The harness stays out of the release.
- Two attempts to claim the first reward yielded one stove. Opening it did not award cooking. One hand-prepared sandwich cost 450 FE before Power. The sink produced clean water. The lit tray returned a harvest and seed after 2,545 ticks including the menu interaction. The rinse panel cleared 100 dust. A 10 mB water trace cleared and the ingot cast remained. 11 mB and a cooling pour were protected.
- First Köz click opened the checklist. With 1,000 WE, seven carried pearls and fitted protection the supply check passed. Removing pearls and filter showed seven missing and zero gas time. At 49 WE on Köz the panel counted seven for the return. The visor showed 29% breath with 14:49 left on the expedition.
- The final run exited cleanly. Compared the saved player advancements and FTB team data with the generated IDs. All 15 triggers, 15 tasks and 15 quests were present. Recorded the normalized hashes of the 36 chapters and two language files after FTB saved them.
- `tools/chapter1/check.py --core dist/playable/flight113/core.jar --export dist/playable/flight113c/audit` and `tools/chapter1/check_compat.py --export dist/playable/flight113c/audit` passed with 132 live galley recipes, 203 craft locks and 31 active, 14 optional and 23 book categories. KubeJS loaded all six server scripts with zero errors and warnings.
- `tools/build-curseforge-package.ps1 -OutputDirectory dist/community113-final -ExternalModsDirectory dist/vein` produced the local development ZIP (13,180,339 bytes, SHA-256 `415ca385474e70e72fbaa91e4563e7adcf8c7b5f32dedae0ec4e34301729efcc`). Checked archive integrity, both owned JARs and all 63 deployment entries.
- Verified 5,403 personal file hashes across 12 saves and 31 schematics, both custom mods and 63 installed files. Strict `tools/test-newworld-instance.ps1 -InstanceRoot <New World>` passed on NeoForge 21.1.268 with 320 pins and 312 active JARs after the launcher indexed .113.

### Failed

- Early tests exposed duplicate notifications, a second leg counted on Köz and six FTB quests blocked by an equipment tutorial the old save skipped. Suppressed the duplicate vanilla toasts, corrected the reserve calculation and exposed preparation earlier while retaining the actual research checks. Rechecked the saved completions on the final run.
- The strict profile check initially saw a stale catalogue. The launcher updated it automatically. No catalogue edits.

### Not tested

No fresh unaided .113 playthrough, live return flight, co-op reward sharing, or new measurements of first jump latency. A water fixture exercised the trace recovery code. The origin of the earlier meat contamination remains unknown.

## Next executable step

Start a separate Normal Survival world on a different seed with no terrain assistance, supplied flags or items. Collect the first meal ingredients and claim the stove after returning. Research all three protections before the calculation. Confirm the seven spare pearls at full charge, time the first landing and recharge, and complete the trip home.

## References

[Earlier pacing run](2027-01-01_desktop_pace.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Galley](../../docs/Gemi_Mutfagi.md) · [Preflight](../../docs/20_Chapter_1_Kurtarma.md#köz-hazırlığı) · [Handoff](../HANDOFF.md)
