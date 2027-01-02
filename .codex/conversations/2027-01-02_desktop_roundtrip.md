# 2027-01-02 — REDDRAGON07 — Warp and Köz

Branch • `main` from `9139506b9a6308edba3fa211c0b6af940a0d892a` • Stage 12 partial

| Build | Bytes | SHA-256 |
| --- | ---: | --- |
| NewWorldCore-1.21.1-NeoForge-0.5.116.0-alpha-roundtrip.jar | 9223001 | `e4421ed0974ddd309ef8f131475749060ed8eaa6950d0a3ec870f191d5433f89` |
| DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar | 4775735 | `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048` |
| Previous NewWorldCore-1.21.1-NeoForge-0.5.115.0-alpha-doorway.jar | 9222307 | `4800a38daeee4b979bf010d039f43d59f1465f7c53e7e38a53064f18291243d6` |

## User goal

Continue the existing electronics run into Warp, the first planetary drive, Köz and the flight home. Keep standard costs and timing. Leave crew, naming and laptop sync out.

## Starting state

Clean desktop main. The installed .115 profile passed strict verification. Preserved the project and installed .115 cores under ignored `dist/playable/voyage115`. Continued [Bench115](2027-01-02_desktop_doorway.md), seed 881122, in the isolated Field115 profile. The old interior predates the life deck. Field114B remains a separate world.

## Decisions

- Keep research, chip, travel, survival, rewards and structure rules intact. Use the live converter ceiling to calculate minimum production time. Round up the intervals below and above 300 WE separately. A loaded credit is different from a pearl still in the inventory.
- A full energy bank only covers one normal planetary jump. Keep the optional food warning and the option to fly unprepared. No automatic modifications to older interiors.

## Changes

- Updated Preflight, ExpeditionStatus, PlayerShipScreen, MatrixBank and HudText, the two smoke suites, patch manifest, core and pack lock. Show WE per second, localized Turkish destination names and the next action or minimum production time.
- Updated player guides, installation and sync notes, version headers, changelog, roadmap and handoff. Added screenshots of the drive, the return estimate and the sealed sample.
- With Java closed, backed up 5,404 files including the .115 JAR in `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-flight116-20270102-153847`. Replaced only NewWorldCore. Rechecked 5,403 personal file hashes across 12 saves and 31 WorldEdit schematics. The first check caught the launcher catalogue still refreshing. After the new entry appeared, strict `tools/test-newworld-instance.ps1` passed on NeoForge 21.1.268 with 320 pins, 312 active JARs, FTB, KubeJS, JEI and portal checks.

## Verification

### Passed

Normal Survival with commands disabled and default 20 TPS. A local test driver used assisted pathfinding, crafting, menus, simulated keys and permitted player actions. No grants, time changes or edited quest flags. These timings apply only to the tested checkpoints.

| Step | Observation |
| --- | --- |
| .115 research | One phase crystal to Warp lens in 900 s. Lens to propulsion key in 1,200 s. Damaged navigation card to Köz calculation in 1,800 s. Total 65 active minutes and 6 million FE, excluding pauses. The last study resumed across saves and a death. The second phase crystal went into the chip. |
| Motor and reserve | Installed one drive in the engine matrix at (−5, 112, −20). Planet slot 1/1, overall occupancy 5%. Two pearls went into the capacitor. Crafted 14 more from 28 lapis, 28 shards and 14 gold. Loaded two batches of seven during propulsion. Observed 529 WE with 1,171 credit, 619 with 1,081 and 1,000 with 700. |
| Old interior | Crafted and placed the hob and sink at (−8, 124, −1) and (−8, 124, 1). Water and station quests completed. The old save lacked a ready clone. Recovered the three protections and canteen on foot after death. N opened the ship screen without the lost compass. |
| First flight | Recorded the chip once. Launched from N → Sefer → Köz hazırlığı with a full canteen, 60 s of dense gas protection, anchor, liner, no qualifying galley meal, brake released and fuel on. Selected Eksiklerle uç at 15:11:46.524. Observed 1,000 → 0 WE. Same ship at (−840, 104, −600) in Köz. Arrival advancement at 15:12:19.977 after 446 server ticks, 33.45 s elapsed. Door exit at (−840, 104, −602), HUD 1.12 g. Saved aboard at 42 WE. |
| .116 reload | Reopened on Köz. At 57 WE the panel showed 700 credit and 15 min 43 s. At 459 WE it showed 541 credit, no missing pearls and 9 min 1 s. Base converter 1 WE/s at 10,000 FE/WE. During two surface outings WE held at 442 and 483 away from the ship, then rose again aboard. Observed 491, 551 and 611 at one-minute intervals. |
| Replication | Used the existing terminal (−12, 129, −2), exposed pipe (−13, 128, 2) and tank (−9, 125, 5). Checked persisted advancement and FTB task and quest IDs from r_terminal to arrived_koz. The book caught up without a second drive or chip. |
| Field sample | Dug one red sand at (−884, 63, −616). A 45-block attempt and an underground attempt 98 blocks away both kept the sand. Dense gas exhausted the filter below Y 69. Returned, left again and sealed the same sand at (−740, 101, −595), 100 blocks from the door. Received one sealed sample and two blaze powder. FTB completed Köz. |
| Flight home | At 1,000 WE and zero credit the panel enabled Yeryüzü’ne dön. Clicked at 15:37:37.479 with brake off and harvesting on. Observed 0 WE at 15:37:50.181 and the original ship on Earth at (−840, 104, −600) at 15:37:51.680. Sampled FE stayed at 2.25 million. Exited to (−840, 104, −601) at 15:38:04, returned aboard and confirmed 29 WE, the sample and both blaze powder. Clean exit. FTB persisted sample_koz, drive_ready, suit_check, return_stock and warp_ready. |
| Return timing | JDK Flight Recorder on the isolated client from before departure through shutdown. Between 15:37:37 and 15:38:13 one GC pause of 21.19 ms, no server delay warning and no sampled server monitor or park event above the configured 100/150 ms thresholds. The home terrain already existed. This does not reproduce the first cold jump. |

Build and packaging checks

- `tools/build-newworldcore-geology-patch.ps1` passed including converter edge cases, 0–1,000 at base rate, Turkish destination tokens and the English fallback.
- `tools/chapter1/check.py` and `tools/chapter1/check_compat.py` passed against the .116 export. Checked 261 quests, 695 IDs, 203 locks, 34 outputs, nine JEI categories, 16 catalyst links, 132 live recipes, 11 galley preparations and 13 crops. Six KubeJS server scripts loaded.
- `tools/build-curseforge-package.ps1` produced `dist/playable/voyage115/release/New-World-development.zip` (13,192,683 bytes, SHA-256 `aee1febba75b7e6779ea7b22c5844ece42ec701ae9d1e9a78822880cd1ac90e8`). Verified all 1,152 ZIP entries and both custom JAR hashes. No test driver.

### Failed

- The old .115 return hint still requested pearls with 700 WE credit, and the matrix displayed WE/t. Corrected in .116.
- The first jump logged server delays of 3,591 and 7,594 ms. A separate .116 surface exit logged 2,649 ms. These observations do not identify a single cause. Third-party startup diagnostics remain.
- Earlier meals consumed ingredients needed by the galley. Bread alone did not count. The meal and return supplies tasks remain open. After death, item recovery was recorded by the advancement but still required clone_ready in FTB. No claim of a complete inventory recovery.

### Not tested

An uninterrupted fresh-seed route with a ship meal, a complete trip entirely on .116, dedicated server, manual ZIP import and laptop are open.

## Next executable step

Use a different seed for the [independent Survival test](2027-01-02_desktop_preflight.md#next-executable-step). Reserve the first meal ingredients before leaving, verify galley_meal and return_supplies and profile the first cold Köz landing. Keep Stage 12 partial. Tour stops wait for the final interior.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Warp](../../docs/11_Warp.md) · [First chip and field sample](../../docs/21_Tanik_Sefer.md#ilk-sıçrama-hesabı) · [Handoff](../HANDOFF.md)
