# 2027-01-01 — REDDRAGON07 — Yeryüzü survival pacing

Status: `verified` • Stage 12 partial • finished 2027-01-02
Branch/commit: `main` / base `2a09defa74ec7d4d3f7d6e730632dd148cf0119e`

- `NewWorldCore-1.21.1-NeoForge-0.5.112.0-alpha-fieldwork.jar` SHA-256 `82ef3d3e01def4b3e745ded76f299f54e2c9c7f94d24ddd319fea106c9b11d92`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Measure expeditions, research cost and pacing from a fresh ship to the first Köz landing at normal speed in Survival.

## Starting state

Clean desktop main, .112. Checked the New World instance with `tools/test-newworld-instance.ps1`. Started a fresh world on seed `881122` in the ignored `dist/playable/PaceWorld` copy, separate from CurseForge saves. Normal difficulty, Survival, command permissions off, 20 ticks/s. The local test driver issued movement, normal tool breaking, inventory/menu actions, survey and crew commands. The driver checked coordinates, nearby terrain and exposed resource positions, including underground blocks out of sight. It did not grant items, edit advancements, skip timers or change game mode. This is an assisted progression test. Time includes decision pauses and travel while the world was running. It excludes startup and closed-world time. It cannot predict the pace of a first-time player.

## Decisions

Keep the original rules and timers, including after death. Count two local flights separately from the first planetary jump. Measure from player ticks with a one-second sampling interval. The lab draws FE every second, so the cost column uses the configured totals at the observed 100% rate. Other loads and generation affect the actual FE balance.

## Changes

Corrected the research budget, chip workflow and field scan guidance in `docs/20_Chapter_1_Kurtarma.md`. Added the in-game landing capture under `docs/gorseller/tanik/`. Updated `.codex/HANDOFF.md`, `.codex/project-memory.md`, `.codex/conversations/INDEX.md` and the roadmap. No release, changes to CurseForge saves, balancing edits or laptop deployment.

## Verification

### Passed

| Elapsed | Event |
|---|---|
| 00:02:09 | Tour complete, starter Powah running during the tour |
| 00:04:18 | Survival kit milestones |
| 00:10:08 | Receiver solved after moving from the water to dry land |
| 00:13:15 | Power complete |
| 00:23:38 | Pump sample after two local flights |
| 00:26:11 | Both relay tapes |
| 00:27:48 | Metallurgy |
| 00:28:06 | L2 archive |
| 00:29:48 | S1 |
| 00:32:54 | S2, clock alignment two seconds later |
| 00:37:54 | Patterns completed across a clean restart, mining milestone followed |
| 00:51:00 | Returned with a lava bucket after recovering from a death |
| 00:52:50 | First copper ingot cast with PMW |
| 00:56:11 | S3 completed outdoors at the well |
| 00:56:26 | Ventilation and uninterrupted gas reading |
| 01:01:35 | S4 completed during iron expedition |
| 01:06:18 | 33 raw iron, 8 raw gold, 6 diamonds, 24 redstone, 5 lapis |

- Signal trip 6:20, pump 2:05, relay 1:18, recovery and lava 7:11, well 2:49, iron 9:30. The iron trip started with 900 air and 89 water and ended with 330 air and 51 water. The figures include time spent choosing actions. These were separate outings with ship returns.
- Logged 23 minutes of lab work through S4 (power, metallurgy, patterns, S1–S4), nominal 525,000 FE. S1–S4 alone account for 13 minutes and 350,000 FE. The guide had only counted the nine main studies. Total mandatory time is 111 minutes and 7,425,000 FE. Synthesis and optional protection are separate.
- The controller accepted one raw iron per slot. A complete melt yielded two ingots through two pours. Allowances used by the driver include a margin and are not the recipe time.

- 01:19:57–01:28:16 geode expedition ended in a second death. 01:28:32–01:33:26 recovery brought back the equipment, 24 shards and lava. The second launch had only 655 s air and 66 water. Research milestones survived both deaths.
- The hidden local test client paused on the FE node screen at 01:44:25. Its log showed a save. Backed up the isolated world before closing that test process and reopening the save. The cable removed immediately before the pause was still present, so the action was repeated. Added a normal client-side Output button click to the local driver. The network node switched from input to output. With the Powah starter out of fuel the ship then powered the rod, and the first two energized steel arrived at 01:45:00. Density started at 01:45:11.

| Elapsed | Event |
|---|---|
| 01:53:11 | Density complete, two phase crystals. Ten raw iron produced 20 ingots. |
| 01:58:11 | ME complete after five minutes, six boards. Built the AE2 charger and inscriber. |
| 02:02:29 | Electronics running. Made five logic processors total, one spent on this study and four saved. |
| 02:08:31 | Returned from 3:29 lapis sortie with 18 lapis and water. |
| 02:10:21 | Returned with four Fluix from two charged Certus + two quartz + two redstone in water. |

- Nine crafted pearls, 18 shards, 18 lapis and nine gold ingots. Two pearls set aside for the capacitor. Seven loaded separately through the research console. At the seventh load 13 WE had been produced and 687 production credits remained. FE was still required.

- Electronics complete 02:12:28. Stability ran across two drowning deaths (the log says “boğuldu” with 730 and 774 expedition seconds left respectively) and completed at 02:27:48. Recovered the six automation boards in a current and later the tablet, compass and tools. The new propulsion study started around 02:28:10. The 15-minute study took about 15:20 of running world time including death screens.
- While outside, WE rose briefly, then stayed at 438 from session 5 tick 35155 to 37746 and at 467 from tick 40964 to 43466. After boarding the bank rose to 558 at tick 45566 and 584 at tick 46076. Research advanced while out. Do not count a long mining trip as 1 WE/s aboard.

- A second gold run took 5:08, returning at 02:43:03. The matrix reached 1,000 WE by 02:44:30. Propulsion completed at 02:48:09. Crafting the drive at 02:48:13 awarded `drive_install` before installation. Confirmed actual installation separately in the motor matrix at session 5 tick 76766 (Gezegen 1/1, count3=1). The 30 minute Köz study started at 02:48:31.
- A new obstacle arose when casting gold. The controller showed melted gold and the empty-looking casting table reported 10 mB of meat (Et). Repeated taps did not produce ingots. Breaking the table with the upgraded expedition pickaxe returned the ingot cast but no table. A fresh clay and sand run took 1:39 during the final calculation. The cause of the contamination and the correct recovery method still need a separate test.

- Rebuilt the table with seven fire bricks. The same controller then yielded two gold ingots. Used one gold and the iron already in the orb. At 02:52:44 every remaining ingredient except the pending course data was in inventory. Full WE, handbrake released and at the bench by 02:53:36. No further mandatory preparation during the last ~25 minutes of calculation.
- The starting 300 WE dropped to 136 after a local flight, then to 27 after the second flight and a partial recharge. It reached 300 again without pearls. Station menu showed 100,000 FE for 10 WE, consistent with the base rate of 10,000 FE per WE. Producing 700 WE from 300 requires 7,000,000 FE in addition to the lab budget. This excludes local flights, armor, machines and other loads. No observed research pause for lack of FE.
- Optional return supplies were a separate test during the same calculation. A Baby Spider killed the player twice. Recovered the tablet, sword, axe and both canteens, but left the upgraded pick, diamond pick, shovel and compass. Used the spare iron pick. Last death updated on both deaths. At 03:03:48 the diet values after repeated bread were 77/0/0/0/0, suit dust 100, water 100. Harvested wild corn and cooked the seeds in the furnace. Popcorn helped recover to 20 HP but left multiple nutrients critically low.

### Expedition and economy findings

- Counted 34 Overworld outings by dimension transitions, including recovery trips and death screens. 24 lasted at most three minutes. Median about 1:46, longest successful trip 9:30. About 1:31:24 elapsed outside, of which ~50 minutes overlapped a running research window. The last five trips were optional return preparation and recovery. Six deaths total, four before the final calculation and two in the optional leg. No expedition ran out of life support. Current 15 minutes gives reasonable margin here. A blind route is still needed to evaluate a new player's navigation.
- The large gap between S4 at 01:01:35 and Density at 01:45:11 was mostly material acquisition, PMW, equipment recovery and supplying the Powah rod. Consider clearer hints for the first orb, breathing underwater and food variety before changing the early timers. A basic galley was not found by the nearby block scan. A high food bar did not mean the character was well nourished.
- The last three studies take 65 of 111 minutes and 6,000,000 of 7,425,000 FE. Research work tops out at ~83.3 FE/t averaged over a second. The starting ship handled that load. The last 30 minutes can be used to prepare the return, but the quest should highlight it before departure. After two more supply outings only one of the seven spare pearls was ready. No return flight attempted. Consider a visible return checklist and a second run before adjusting the 30-minute calculation.

### Flight verified

| Player tick time | Observed event |
|---|---|
| 03:18:53 | Köz calculation completed after 30:23 elapsed, including two more deaths |
| 03:19:00 | Crafted the chip and registered the route in the archive |
| 03:19:06 | Called the normal crew action `/sefer koz` with 1,000 WE |
| 03:19:18 | Sampled 0 WE, then the converter resumed |
| 03:19:29 | Ship materialized and `arrived_koz` awarded |
| 03:19:35 | Left through the exterior at X −840 Y 104 Z −602. HUD showed Köz, 1.25 g, ship 2 m away |
| 03:19:40 | Back aboard at the elevator with full health and water |

- Time to arrival was **3:19:52 of wall time with a player connected**, or 3:33:13 from first spawn including four restarts. The player tick count gives 3:19:29 at the target 20 TPS. Research progressed in parallel with other work. The single run measures feasibility and bottlenecks.
- Checked the five session logs with a local Python audit. All entered Normal Survival with command permissions disabled and 20 ticks/s. Matched the 13 study names, durations and costs in the guide against `Research.java` and `FieldStudies.java`. Observed all 13 completions. Checked the drive, route, arrival and all 13 research records in the saved advancement JSON. Client exited 0 and all dimensions were saved. The tester and save remain local only.

[Landing screenshot](../../docs/gorseller/tanik/koz-ilk-inis.png)

### Failed

- Return stock was incomplete. The ship would need six more pearls for the return using the starting converter. No automatic warning about a missing return reserve was observed before the accepted jump.
- Flight logs showed 2.75 and 7.34 s of server delay when entering the new dimension. Two local flights also coincided with 6.55 and 7.33 s warnings. Reproduce with pre-generated terrain before attributing delays to a particular mod.
- Startup logs include third-party asset, loot, Curios and EMI/JEI plugin errors. Two invalid item stack reads lacked an item ID in slot 0. Cause unknown. These messages did not stop this playthrough. The local FE screen pause and casting-table incident are described above.

### Not tested

Blind play without terrain assistance, another seed, co-op, a full return to Earth, long survival on Köz, optional protection, life support upgrades and timed recall in this run. No balance or code changes.

## Next executable step

Run a blind route with a second seed. Compare time to the first orb and first landing, time spent waiting after chip preparation, food variety and spare pearl count. Profile the first jump separately. Keep the 15-minute starting clock unchanged pending that comparison.

## References

[Player guide](../../docs/20_Chapter_1_Kurtarma.md#köz-hazırlığı) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Station 11](2027-01-01_desktop_ruins.md)
