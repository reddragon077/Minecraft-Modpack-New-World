# 2026-12-27 — desktop — Chapter 1 • Kurtarma

Status: verified within the test scope below
Branch/commit: `main` / base `d5bf35a`, changes in the commit containing this record
Build: `NewWorldCore-1.21.1-NeoForge-0.5.76.0-alpha-chapter-one.jar` (3730464 bytes), SHA-256 `35afc2d4582868da4751622456ac568eeb488004ec07a787a067cc35db9b3326`
Doctor: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.19-Tall-Large-XLarge-Swap.jar`, SHA-256 `66c1c5e272ccb8e9c54fd879d16da75045a4c9ea07cebbf65fab455a99e38356`

## User goal

Make the full first chapter playable before starting a new world. Include starter quests, a research tree, new ship rooms, missing recipes and meaningful gates between technology mods. Retain the decision to remove Create and its three dependents and limit AE2 additions to the existing systems.

## Starting state

Desktop on 1.21.1 / NeoForge 21.1.268. Clean fast-forward check. The .75.0 build had a functioning metal chamber and core recipes. A disposable integrated server exposed 63 project items without recipes outside Core, two placeholder quests and bridge controllers carrying a template ship ID.

## Decisions

- Six physical research products connect crafting to the ship. FTB Quests shows all prerequisites. Advancements retain early item acquisitions and server actions even when a quest is locked. Optional branches are outside the final dependency chain. Turkish text also serves the default fallback locale.
- The original power generation path stays accessible. Gating applies to recipes, including selected advanced machines and upgrades. It does not ban using all equipment acquired from loot, other players or commands. Stage/skill administration is unnecessary for Chapter 1.
- Keep emergency FE in reserve. ARS builds empty rooms. Players supply the controllers and blast furnaces. The final archive request keeps the 1k item cell. Portal settings and WE travel policy are unchanged.

## Changes

- `src-patches/newworldcore` contains ChapterOne, chamber checks and the build marker. Updated the custom JAR, lock and generated mod list. No third-party pin changes.
- `kubejs`, `config/ftbquests/quests` and `tools/chapter1` cover items, tooltips, textures, recipes, ARS data, quests, advancements, generators and audit utilities. Updated both instance tools, roadmap and player docs.
- Desktop backup `Backups/NewWorld-chapter1-20261227` under the Minecraft root, 5,316 files verified. Prior core, test chapter and launcher rollback preserved. Installed 92 updated paths and then adjusted only the quest graph coordinates. Verified 4,229 world files across four saves plus options unchanged. The earlier backup before Create removal is `Backups/NewWorld-playable-20261227`.
- Local import `dist/chapter-one/New-World-Chapter-1.zip` SHA-256 `4c1cbc772d4f19c2ad03fdf74a5f92a56782007ed8edaf66d77cf4632e029033`. Rebuild with `tools/build-curseforge-package.ps1`. Archive timestamps may differ.

## Verification

### Passed

- Java 21 and ASM 9.10.1 patch build with `tools/build-newworldcore-geology-patch.ps1` on the verified .57.0 baseline. Regression suites and Doctor engine fixture completed. Isolated NeoForge clients ran with the pinned mod set plus a local test harness. No personal save was loaded.
- Fresh survival world, peaceful, seed 881122. KubeJS startup 3/3, client 2/2, server 4/4, zero script errors or warnings. 298 recipes added and 32 removed across all scripts with zero failed. 216 NewWorldCore recipe IDs. `ChapterAudit.export` resolved all 183 sampled shaped grids to their expected IDs. `python -B -X utf8 tools/chapter1/check.py --export <audit>` passed 156 project outputs, 33 gate checks, 67 advancements/quests, 201 unique IDs and 3 templates.
- Capsule placement and initialized bridge, FE, Warp and engine controller ship IDs matched. 2,000,000 FE initial, 2,250,000 capacity, 250,000 reserve and one I/O. Placed the three ARS rooms in series through the mod API. Buttons on both sides opened and closed each door. Each controller yielded itself with an iron pickaxe. Open door or missing roof rejected a lab action.
- FIELD iron and structure survey. Selected meteorite L1 → L2 for 2,000 FE → L3 for 6,000 FE. Repeat paper cost zero and held item remained. Printed four power boards (1,000), three dies (3,000), four pattern boards (3,000), six network boards (5,000), six automation boards (8,000) and four synthesis boards (10,000). Incorrect raw metal and early automation did not consume input or FE. One raw iron yielded two ingots at 4,000 FE. Coal added 12,000 FE.
- Real Chip Storage with a memory chip populated through the mod API. Staged an iron deposit at one remaining block and prepared the mining queue. With 256 occupied slots, BUFFER_FULL left the block, reserve, energy and counters untouched. Clearing space yielded one raw iron for 5,000 FE, reserve 1 → 0. The next tick completed without a duplicate. The player panel reported one mined block after reload.
- Early final request refused without consuming the cell. Supplying the remaining item proofs and using the archive succeeded with the cell retained. All 67 quests completed, 16 optional. On a fresh client loading a copy of the test save all proofs, rooms, ownership, L3, FE storage and zero remaining iron persisted. Non-operator `/nw1` returned success.
- Inspected Turkish FTB book in a separate new world at 1440 × 860, GUI scale 2. The opening view now shows the workbench. A new player with the bench item completed the first task and two reward requests gave five bread in total. After layout adjustment, FTB's saved graph was identical apart from horizontal coordinates.
- Migration fixture refused an edited old chapter and backed up the original fixture on a clean migration. After restarting CurseForge, `tools/test-newworld-instance.ps1` passed 292 entries, 285 active JARs, quests and scripts. ZIP CRC and exact file set checked, 722 files with three override JARs and no personal files.

### Failed

- Initial development runs exposed a repeated Rhino declaration, stale bridge binding and a second native Digital Miner recipe. Fixed and retested. An early test harness disconnected abruptly, later runs exited normally. The first quest was initially off-screen and was moved into view.
- An open CurseForge process rewrote profile metadata to .238 after detecting changed mods. Closed the window, stopped the remaining background launcher, preserved the overwritten metadata, restored the verified .268 profile and restarted. The English JVM locale and 10,240 MB override were retained. Fully exit CurseForge **including the tray** before changing mods.
- Upstream EMI/JEI and model diagnostics remain. The pre-ship survey resolver logs that no ship is owned before a capsule exists.

### Not tested

No uninterrupted unaided survival run through every machine or every optional integration. The harness supplied items, selected locations, called server logic directly and prepared the chip and mining state. The quest graph verifies item acquisition and specific server milestones. It does not verify that every network or machine described in the text is running. Further multiplayer, claims, HUD scales and balance checks remain open.

## Next executable step

On laptop use a clean fast-forward and back up the local profile. Fully close CurseForge. Compare the loader and third-party pins first. Use the full import if the previous Create set remains. Otherwise apply the shared files and verify after restarting. Start a fresh survival world, craft a table, open 01 • Kurtarma and follow the [guide](../../docs/20_Chapter_1_Kurtarma.md). Keep the original saves untouched.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Previous deployment](2026-12-27_desktop_playable.md) · [Handoff](../HANDOFF.md) · [Development checks](../../tools/chapter1/README.md)
