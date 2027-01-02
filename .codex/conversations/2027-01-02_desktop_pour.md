# 2027-01-02 — desktop — First pour

Status: in progress

Branch/commit: `main` / base `e6a636c9760f6ed704d6e5ae88e8a5e510797eb9`

Build: `NewWorldCore-1.21.1-NeoForge-0.5.117.0-alpha-approach.jar` · 9,225,133 bytes · SHA-256 `57b05e2abdd4e8897aa7cde4f301412af7a5f41405fde66ba3bd5dbde9b53a3a`

Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` · 4,775,735 bytes · SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Continue the second Survival start in order. Preserve research and expedition times, the player's interior design and the laptop pause.

## Starting state

REDDRAGON07. Clean main matched origin after fetch and fast-forward pull. .117 on NeoForge 21.1.268. The isolated Field115 world Voyager116 had a working foundry and mold, no lava and a sandwich reserved for the return. The earlier flight fixture and Bench115 stayed separate.

## Decisions

- Budget 15 clay blocks for the foundry and first paste together. Fourteen yield 56 balls, 55 of which go to mortar. Take two buckets for separate lava sources. Use early Patterns completion while exploring.
- Keep all recipes, timers, quest IDs, rewards, binaries and lock unchanged. The chapter save check is for the pinned individual FTB format only. Incomplete progress and prerequisites are distinct from divergent completion records.

## Changes

- Updated `tools/chapter1/industry.py` and `voyage.py`, both FTB language files (Turkish content in both as before) and Chapter 1 descriptions `clay_mix.json`, `pmw_base.json` and `patterns.json`. Added `tools/chapter1/check_progress.py`, `test_progress.py` and usage to the tools README.
- Updated the foundry and recovery guides, including two actual in-game photos of residue and cleanup in `docs/gorseller/tanik/dokum-*.png`. Updated the roadmap, install and workspace instructions, memory, handoff, laptop prompt and index.
- After the game closed, checked old and new hashes and backed up those five texts in `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-pour117-20270102-201929`. Copied only those five files to `C:/Users/suley/curseforge/minecraft/Instances/New World`. No saves, test driver or other mods deployed.

## Verification

### Passed

Two separate, cleanly closed .117 sessions of the same save, seed 270102116. The isolated input driver used game interactions, visible targets and the pack’s player-level `/sefer` commands in Normal Survival. Cheats were disabled and the tick rate was set to 20/s. No item grants, terrain files, time changes or world restores. Tick numbers restart on relaunch.

- First session. Started Patterns at tick 535 and saw credit at 6520 outside the ship. Four boards were available. After two wet approaches, the third lava trip ran from tick 16380 to the return request at 30944, about 12 min 8 s with a 15 min allowance. Collected both lava sources at (534,−55,386) and (533,−55,387). The 12 min figure covers only the successful trip.
- Fueled the tank (2,111,−30) and put raw iron in the controller (4,111,−30). Used the tap (3,111,−32) after warm-up. Cooling alone did not award credit. Picked up the ingot at (3,110,−32) at tick 32769. Both casting and iron showed at 32780. One raw iron yielded two ingots and one raw copper also yielded two. Prior redstone and Patterns counted without fetching them from the barrel. A later honey treatment raised health from 10.94 to 14.94, returned the bottle and earned the medical objective. After shutdown 50 objectives matched, four were waiting.
- Second session after loading revised text. Verified previous progress persisted. Cleared 10 mB of foreign liquid by sneaking and using an empty bucket on the casting table. Cast another four iron ingots with the same mold and original fuel. Made 16 bars. Returned with clay and four barley. Used the second lava bucket, three coal and two clay balls for 24 dielectric paste and retrieved the empty bucket. Crafted eight horizontal and eight vertical dielectric rods with six bars and 12 paste. Four barley cooked into four bread. Kept the original sandwich.
- Ran `python -B -X utf8 tools/chapter1/check_progress.py dist/playable/Field115/saves/Voyager116 --require metals kiln pmw_cast patterns casting iron copper red med_scan med_heal paste`. All 11 requirements passed, 51 total matched, zero mismatches. Four expected waits remain (recover_item → clone_ready, recycle → r_tank, terminal → drive, tablet → automation). Requiring casting before pickup and requiring casing_p at the end both correctly failed. All six synthetic tests in `python -B -X utf8 tools/chapter1/test_progress.py` passed. Tested four evidence mismatches, four invalid map inputs and an empty map in memory.
- Regenerated the 37 pages separately and compared 302 generated text outputs. `check.py --export dist/playable/Field115/audit --core dist/playable/pour117/core.jar` and `check_compat.py --export dist/playable/Field115/audit` passed with 261 quests, 695 IDs and 203 custom crafting locks. `tools/test-newworld-instance.ps1` passed with 320 pinned addons and 312 active JARs.
- Ran `tools/build-curseforge-package.ps1` with the verified desktop mods as the local cache. `dist/playable/pour117/release/New-World-development.zip`, 13,195,261 bytes, SHA-256 `f2b776a01cc6fbff331c944ed5cc6a477093ee3cf17a9f98d4a675519d1bfd39`. Both ZIPs passed CRC checks. All 1,101 file paths match the first .117 ZIP. Only the five expected text hashes changed.

### Failed

- Floods and low breath interrupted early lava trips. A clay pickup near hostile fish did not replenish the supply. On reopening, the casting table held 10 mB of Meat and would not pour iron until cleaned. The existing cleanup action worked. The source of that liquid is unconfirmed.
- The logs were not clean. The two sessions had 39 and 38 error-level lines including third-party guide, icon, loot and recipe integrations. A single ItemStack missing an id (`{Slot:0b}`) appeared during the first surface trip for clay at 20:01:25. Its origin is unresolved and it did not recur on the second run. Both game processes exited with code zero.

### Not tested

Casings, orb, starter rod, electronics, protection, supplies and Köz flight remain open on this world. Casing material counts come from the installed recipe. Dedicated server Stage 12 is still partial. No personal save, laptop launch, new pack import or multiplayer save comparison.

## Next executable step

From `dist/playable` on this desktop run `python -B -X utf8 pour117.py run` with the private harness. Resume only `Field115/saves/Voyager116`. Last observation inside (−1.50,124,−20.70), health 19.48, food 20, water 100, air 900 s, 2,250,000 FE, 300 WE. Exterior (424,75,408), brake released. Keep two bread for the field. Main barrel (−4,124,−21) has 10 iron bars, eight of each dielectric rod and the sandwich in slot 6. Spare barrel (−4,124,−20) has 12 paste, 13 coal, four pattern boards and 10 redstone. Reserve one paste and one board. Seek iron and gold via ordinary exploration. Budget 12 ingots for three casings alone. Assemble the orb and starter rod, then verify powered steel and progression. Preserve the world and timers. Keep the laptop paused.

## References

[Previous](2027-01-02_desktop_approach.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md) · [Foundry](../../docs/08_Production_Chamber.md) · [Powah](../../docs/20_Chapter_1_Kurtarma.md#küreye-güç-verme)
