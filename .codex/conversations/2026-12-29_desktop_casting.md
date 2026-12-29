# 2026-12-29 — REDDRAGON07 — Direct casting and community guide

Status • Desktop integration verified. Existing-world playthrough and laptop game test open.
Branch • main from `e2139f17e36818313064a523ce766a02dae50dbc`

- `NewWorldCore-1.21.1-NeoForge-0.5.87.0-alpha-casting.jar` (3919453 bytes) SHA-256 `62acbd3ecf4c12d5a2a29abe1eea6012ebaeaf4045d0f67305ad05d9a59989ef`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.21-Voyage.jar` (4781299 bytes) SHA-256 `cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc`

## User goal

Show the pack and quest book on the public repository. Remove the redundant ship casting console before the transition from Productive Metalworks to Immersive Engineering. Back up and update the closed laptop test profile after desktop checks.

## Starting state

Essence .86 and Doctor .21. Existing recipes and two advancements used the secondary console. Marketing material needed actual Turkish gameplay screenshots. No external mod changes.

## Decisions

- Keep the seven native PMW parts, the metal survey and Metallurgy prerequisite. Direct tank input and manual collection replace console transfer and its FE charge.
- Keep dormant registry IDs for existing saves. Do not rewrite worlds. Keep `kiln` and `casting` quest and skill IDs. Reassign the engineering bonuses to 90% and 80% energy costs on timed studies.
- The player shares the pack. No community publication or new GitHub release.

## Changes

- Core patches, mixin config and manifest, KubeJS, skill definitions, generated FTB data and chapter checks, lock and mod list. Build tool validates the shape and attaches the PMW inventory immediately. Table hook observes native collection on the server before the output is cleared.
- Turkish README, repository description, [setup](../../docs/Kurulum.md), [gallery](../../docs/Galeri.md) and chapter guides. Thirteen screenshots from isolated clients with staged progress. Local CurseForge and community archives under ignored `dist/community87`.
- Verified seven worlds and all changed existing files under `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-casting-20261229-152736` before applying 14 profile file changes with no conflicts.

## Verification

### Passed

- Rebuilt with Java 21 using `tools/build-newworldcore-geology-patch.ps1` against the pinned .57 baseline. Embedded smoke tests passed.
- Separate NeoForge 21.1.268 survival client with live mods, Turkish UI and an isolated test harness. The final build rejected placement before the test awarded Metallurgy. After the prerequisite it formed volume 1 with a liquid coil on the placement tick. Reinspection credited the installed structure. The new barrel held two consoles and original fuel counts. Both retired IDs absent from JEI and creative search. Lab console and PMW controller still present. Engineering rates 100, 90 and 80.
- Injected 4,000 mB of lava and one raw iron into native handlers, activated the tap and invoked the native table interaction. Empty table, unrelated inventory, mold removal and hot preview gave no credit. Cold output granted one ingot and the advancement, retaining the mold.
- `python -B -X utf8 tools/chapter1/check.py --core dist/playable/core87.jar --export dist/playable/s87c/audit` and `check_compat.py --export dist/playable/s87c/audit` passed. 231 quests, 600 IDs including groups, 42 skills, 61 research recipe locks, 64 essence drops, 23 guide categories. KubeJS reported 401 recipe additions, 441 removals and zero failed recipes.
- `tools/build-curseforge-package.ps1` archive passed CRC, pinned IDs, custom SHA-256s, all 33 pages and exclusions. `tools/test-newworld-instance.ps1 -PendingCurseForgeScan` verified 317 pins and 310 installed JARs.

### Failed

- First probe inserted metal before the controller had attached and saw no melt. A delayed run succeeded. The final patch calls native `setMultiBlockData` at construction and the early insert passed on re-test.
- Third-party JEI bookmark, model and guide warnings persist. See [known issues](../../docs/Known%20Issues.md).

### Not tested

Manual survival from a fresh start, a pre-update personal world, multiplayer, long sessions, every metal, import into a fresh launcher and a player-led laptop run.

## Next executable step

Use a copy of a pre-update world. After Metallurgy open the black controller on an existing build, add raw iron, open the tap and take a cold ingot with an empty hand. Verify the unchanged task IDs in FTB and the Electronics gate alongside the ME terminal.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md) · [Essence](2026-12-29_desktop_essence.md)
