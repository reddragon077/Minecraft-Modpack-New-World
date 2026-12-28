# 2026-12-28 — desktop — Seyir defteri

Status: verified on desktop
Branch: main, based on `0e50313f9e94864a4f4346360caf0d44964d2dfa`

## User goal

The laptop player confirmed ship spawn and four quests. Localize the player HUD, remove recipe pop-ups, give the route calculations distinct chip artwork, put compass actions in the HUD and make the amnesia opening slower and easier to follow.

## Starting state

Desktop .77 and laptop .77. Preserve both local profiles separately. Development and builds stay on desktop. The user authorized a backed-up laptop sync after testing.

## Decisions

- Keep the five internal item IDs and prior book IDs. Give them destination names. Preserve commands and the compass for accessibility.
- Use a remappable F6 key for Sefer skills. Hide recipe toasts only. Leave learning and quest notifications enabled.
- Require stone tools, light, storage and two distances outdoors before the first laboratory operation. An existing power research record credits the intervening field steps on board.

## Changes

- `src-patches/newworldcore` and the build tool provide a seven-tab localized ship UI, read-only expedition status and server-authoritative actions. Mining stop no longer collides with alert polling.
- `tools/chapter1`, `config/ftbquests/quests` and `kubejs` deliver 29 pages and 116 quests including 10 new optional mod experiments. The profile check recognizes only exact observed FTB rewrites.
- NewWorldCore-1.21.1-NeoForge-0.5.78.0-alpha-logbook.jar • SHA-256 `d1934c2a7c50027bbacbc491143ab21e4c59b34be88d02116ee03bf1ae099180`
- DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.20-ProjectE.jar • SHA-256 `b9354c7407fd9831e14b2c0f81925871b205e8221c9919e1af2122d32790a1b6`
- Known-good .77 archive and verified desktop rollback files in local backups. Desktop personal saves, settings and launcher metadata untouched.

## Verification

### Passed

- Java 21 patch build and smoke tests. `python -B -X utf8 tools/chapter1/quests.py` and `check.py --export` against the integrated server. 344 unique IDs including all 281 previous IDs, 156 project items, 33 gated outputs and three room templates. 192 recipe matches. KubeJS loaded 4/4 startup, 5/5 server, 2/2 client scripts.
- Fresh isolated Survival test with assisted inventory, movement and server ticks. At 110 blocks unprepared, no credit. Prepared boundaries 31/32 and 95/96 passed. Lab refused early copper without consumption, then yielded four boards. Prepared research and energy tests reached all five routes and sealed samples.
- Final JAR, isolated .77 test copy with the first four completions seeded. All four quest, task and advancement records persisted across the load. Existing ship, skill and route state remained. Turkish overview, round trip from Sefer, F6 skill tree, real recipe toast suppression and 29 loaded chapters confirmed.
- `test-newworld-instance.ps1 -PendingCurseForgeScan` verified the installed desktop profile, 320 pinned addons and 313 active JARs. CurseForge archive built and checked for integrity and current files.

### Failed

- Old six-tab hit checks required updating. Corrected before the passing build. Initial packaging guard waited for the isolated game to exit. Existing SCGuns and Phasorite tag errors remain in the logs.

### Not tested

- Actual laptop character, long unaided playthrough, active mining stop, all screen scales, launcher reindex and multiplayer. No user world loaded for testing.

## Next executable step

Verify laptop profile after backed-up sync, then check the four completed entries on the existing character. Open N → Sefer, F6 and complete the first two walks. Measure the first Köz route from raw resources.

## References

[Previous release](2026-12-28_desktop_echo.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Player guide](../../docs/21_Tanik_Sefer.md)
