# 2027-01-02 — desktop — First approach

Status: in progress

Branch/commit: `main` / base `55d9d4cba0c0633c64d7e76fe16cbcab72d46a11`

Build: `NewWorldCore-1.21.1-NeoForge-0.5.117.0-alpha-approach.jar` · 9,225,133 bytes · SHA-256 `57b05e2abdd4e8897aa7cde4f301412af7a5f41405fde66ba3bd5dbde9b53a3a`

Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` · 4,775,735 bytes · SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Continue the roadmap. Check a second, independent Survival start and profile first travel to Köz. Preserve timers, ship layout and laptop pause.

## Starting state

REDDRAGON07, clean main matched origin after fetch and fast-forward pull. Desktop profile `C:/Users/suley/curseforge/minecraft/Instances/New World`, NeoForge 21.1.268. Prior `NewWorldCore-1.21.1-NeoForge-0.5.116.0-alpha-roundtrip.jar` · 9,223,001 bytes · SHA-256 `e4421ed0974ddd309ef8f131475749060ed8eaa6950d0a3ec870f191d5433f89` preserved locally. The prior round trip crossed several play sessions and saves.

## Decisions

- Keep actual Survival and a reproducible performance experiment separate. Only the latter sets up route, charge and brake state. Keep WE consumption, research, quest IDs and the 15/20/25/30 minute limits.
- Let the server's chunk scheduler prepare the landing. A 600-tick ticket starts near the exterior when the first Earth-to-Köz trip is unlocked, the drive is ready, charge reaches 990 WE and cooldown is at most 200 ticks. Remember just the last chunk per player with weak keys. On accepted flight, cover the actual landing and the three-chunk radius visited by DWM. A long delay before clicking can still cause synchronous work.
- Restrict the Cursed Mark workaround to the exact unnamed Born in Chaos pursuer in real ship interiors. No planet-wide spawn change. Do not remove the mod or rewrite a saved world.

## Changes

- `src-patches/newworldcore/java/net/newworld/player/` contains the flight changes in `Voyage`, `Helm`, `Preflight` and `PlayerShipScreen`. `EchoSurvey` and `Expedition` use the same dry-eye and sky predicate. `Expedition` also checks incoming entities on the server. Updated the patch manifest, core and `pack-lock.json`.
- `tools/chapter1/voyage.py`, both FTB quest language files and `kubejs/data/newworldcore/advancement/chapter1/locker.json` explain the inventory check. Both generated languages retain Turkish text.
- Updated both READMEs, setup, changelog, docs index, installation, technical summary, sync, known issues, foundry, Warp, player and expedition guides, galley guide and [meal screenshot](../../docs/gorseller/tanik/ilk-ogun-116.png), roadmap, memory, handoff, index and laptop prompt.

## Verification

### Passed

**Survival.** A local input driver used the isolated `dist/playable/Field115/saves/Voyager116` world, seed 270102116, Normal, Survival, permission level below 2, 20 TPS target. No items granted, terrain edits outside play, saved flags set by the driver, time changes or restored backups in this run. The game was closed and reopened for patch checks. Tick counts restart each session.

- .116. Toured the bridge, ME, radar, mining and all three matrices. Fed the installed Powah Starter eight uraninite, a bucket of water, two coal and two redstone. Observed 190.14 FE/t. Recycled, made a sandwich on the hob at tick 2080, checked water, infirmary and rinse, then clearance at 2500. Stowed the sandwich in the barrel at (−4,124,−21). Returned, assembled the field pack, crossed 32 and 96 blocks, decoded the signal from shore, made glass and completed Power at 14620 after 2,400 ticks. Travelled locally to (424,75,408) and confirmed an iron deposit at (424,−24,408).
- .117 flight build. Took the Multi Builder Tool once and returned it. Compared 12 saved advancements to both task and completion entries in FTB, including galley_meal, echo_data and grid. All matched. At (417,61,406) submersion failed the live surface predicate. At eye level above water with feet still submerged it passed. The two distance objectives had already been earned. Mined two raw iron and two raw copper near (400,69,377). One raw iron started Metallurgy at tick 8082. The prepared 55 clay balls and 44 sand still had no crafting output at 16 seconds.

**Cold flight.** Used separate disposable copies of the same preflight ship with no generated Köz region and a local instrumentation mod. Set the route flag and 1,000 WE in the fixture and released the brake. Opened the checklist, clicked at tick 441, observed the same ship at (−840,104,−600), 1,000 WE spent and arrived_koz by tick 900. Times end on the first 20-tick polling observation. One sample each.

| Build | Click to observation | Departure tick interval | Arrival scan |
| --- | ---: | ---: | ---: |
| .116 | 34.953 s | 4,246 ms | 7,976 ms |
| .117 intermediate | 27.153 s | below 116 ms | 4,308 ms |
| .117 flight build | 22.944 s | below 116 ms | below 116 ms |

JFR and local bytecode traced the second stall to the DWM research structure scan around the landing. The .116 GC pauses totalled about 87 ms in that ten-second arrival window. The .117 flight build prepared 729 loaded chunks, reached 841 during flight and fell to zero by tick 1050. The largest interval logged from preparation to the click was 165 ms. Startup overload warnings still occurred. The measured flight build SHA-256 was `9c21765626480717c312710f47ba0617292778e3b983daa63062979ab28fb0ee`. The subsequent change only added the pursuer guard and manifest entry.

- `tools/build-newworldcore-geology-patch.ps1` passed. `tools/build-curseforge-package.ps1` produced `dist/playable/approach117/release/New-World-development.zip` (13,194,808 bytes, SHA-256 `f9098f7b779242a81c76aceb281db79f92f19bd8e107834d491979a0dd536aeb`). CRC, both custom hashes and all three text files matched across 1,152 entries. No test driver, recordings, worlds or logs.

**Final .117.** Reopened the same death state, without a rollback. Observed four canceled load events for unnamed pursuers in the saved interior. This counts events, not distinct mobs. Eight isolated event checks covered ship and Earth, pursuer and zombie, named and unnamed. Only the unnamed ship pursuer was blocked. These checks constructed events without introducing mobs into the world. The natural curse expiry was observed only on the earlier build.

- Used normal respawn on Earth, /sefer don, elevator and pickup. Tanık reported the actual lab location. Picked up the last shovel around (−6,124,−19). Confirmed all four tools, tablet, compass, canteen, materials and armor. The world retained 66 seconds of work. Metallurgy finished at tick 2420 after 114 more active seconds and gave three metal dies. No ready clone was tested.
- The same table yielded 44 fire clay. Two furnaces smelted 21 and 20 bricks with three coal each. Spent the two locker parts, five cobblestone, one glass and 41 bricks on the set. Used the Multi Builder Tool on (3,109,−30). `kiln` completed at tick 7200. All seven blocks were consumed, leaving three black brick blocks. Installed the mold on (3,110,−32). Compared 24 saved advancements with their FTB task progress and completions, including the ten item checks. `casting` is still pending on both sides.
- `tools/chapter1/check.py` and `check_compat.py` passed against the final live registry export. 261 quests and advancements, 695 unique IDs, 203 research locks, 34 gated outputs, 132 galley recipes, 31 active and 14 optional integrations, 23 categories. Six KubeJS server scripts loaded without errors or warnings.
- `tools/test-newworld-instance.ps1` passed on the closed desktop profile. Desktop .117 passed strict verification on NeoForge 21.1.268 with 320 pins and 312 active JARs. Backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-approach117-20270102-172632` verified 5,407 files. Replaced only the core, two quest language files and locker.json. All 5,403 hashes for 12 saves and 31 personal schematics matched after installation. The development ZIP is in `dist/playable/approach117/release`. No test driver or test world installed.

### Failed

- On .116 the signal rejected a swimmer with full breath two blocks from the river target. The shore worked. A tool left in the locker also prevented downstream FTB completion despite the Power advancement.
- Three flooded shafts led to a surface ore search. During Metallurgy a Scarlet Persecutor killed the player in the laboratory at (−2,124,−23), tick 9420. Verified the installed Cursed Mark expiry procedure summons this exact mob directly. Saved with drops on the deck and work at 66 seconds.

### Not tested

No full uninterrupted second-seed round trip yet. Pending are lava, the first pour, electronics, protection, return_supplies, first launch on this seed and dedicated-server acceptance. No claim for the live cooldown UI during an active cooldown, immediate departure, long waits, a repeat timing sample on the final guard build or new natural Cursed Mark expiry. The user's own worlds were never opened.

## Next executable step

Continue only `dist/playable/Field115/saves/Voyager116`, locally via `dist/playable/play117.py run` with the private input harness. Clean shutdown on the reactor deck, (4,110,−34), health 20, 900 s air, 2,250,000 FE, 300 WE. Exterior (424,75,408). Store the builder, one raw iron and two raw copper before searching for a lava source. Keep the sandwich in barrel slot 6, (−4,124,−21). Two empty buckets are available. Fill the tank at (2,111,−30) before inserting raw iron into (4,111,−30). Check warm-up, drain and casting, then compare FTB. Do not read terrain files, accelerate time or restore a backup. Bench115 and the flight fixture remain separate.

## References

[Warp and Köz](2027-01-02_desktop_roundtrip.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md) · [Foundry](../../docs/08_Production_Chamber.md)
