# 2026-12-29 — desktop — İlk uçuş

Branch `main` • base `50d1d4fc57f5e0abde4a5ed0827c6e5ee4c81930`. Changes and tests ran on REDDRAGON07. Laptop unchanged.

## Goal and decisions

The player starts inside the existing ship, learns its actual machines and works in a confined space. Local engine rules apply before the first jump and after landing. Register each route once, then use native flight for every trip. Keep the three old structure NBTs readable. Remove their ARS catalogue entries. Future interiors and the Mekanism reactor room await the player’s designs.

## Builds

- `NewWorldCore-1.21.1-NeoForge-0.5.85.0-alpha-voyage.jar` (3910718 bytes)
  SHA-256 `4ed8e1208cc78b2ccae8545432cb067ca5e501d30f88545c62219b279c6a6f9b`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.21-Voyage.jar` (4781299 bytes)
  SHA-256 `cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc`

Use the verified .57 baseline from commit `6253b28` with `tools/build-newworldcore-geology-patch.ps1`. The owned Doctor fork is identical to .20 except for removal of its sole unused EMC conversion entry. Use `python tools/chapter1/doctor_voyage.py <verified-5.8.20> <new-output>`. The script checks all other entries.

## Changes

- `Voyage`, `Expedition`, flight mixins and the Sefer panel move the exterior, retain the linked interior, separate disembarkation from flight and count a visit after materialization. The research console tracks prepaid catalyst quotas in ship data. Fuel harvesting, FE reserve, I/O, capacity, cooldown and engine checks remain.
- `Research`, `ResearchStages`, `BridgeWorkshop`, `ShipConstruction` and the station UI implement ten timed studies, staged recipes, starter locker, installation and vertical upgrades. No ARS expansion before Electronics and Köz. Installed-device objectives credit interactions. Item transfers, actual recipe completion and research have separate checks.
- `tools/chapter1/quests.py` and `voyage.py` regenerate 222 tasks across 32 pages. KubeJS covers the five jump chips, metal processing, early PMW bootstrap, Powah, later mod links and loot compatibility. ProjectE, ProjectExtended, Project Expansion and AppliedE removed. Multi Builder Tool 1.1.34 pinned to CurseForge 827020/10555953. The ship uses its own server-side construction handler. Upgrades extend the core in place.
- Installed OmniSequence Transfinite 21.3.1.3 retains its own structures. Its in-game guide lists the Event Horizon Singularity Hub as 97×97×129. The server settings use batches of 1,000 at intervals of 20 ticks. The guide and config were inspected. No throughput benchmark. Recipe stage targets arrival at Yankı.
- `config/astages/astages-client.toml` selects JEI. EMI stays installed. The distribution writes only a disabled KubeJS web server setting. Local credentials never enter the package. Renderer instances retain their own resettable meshes. The unbound guide key is ignored before polling GLFW.

## Verification

- The build script completed its smoke tests and `python -B -X utf8 tools/chapter1/quests.py` regenerated the book. `tools/chapter1/check.py --core <jar> --export <audit>` and `check_compat.py --export <audit>` checked 558 IDs, six skill pages, 42 skills, 156 project outputs, 56 custom locks, 33 material gates, 30 active compatibility recipes, 15 optional exclusions and 23 book categories. The model grants documented machine products. It does not simulate all machine mechanics.
- Disposable client profiles under ignored `dist/playable/s85*`, survival, peaceful, 10 GiB heap. No personal worlds opened. KubeJS loaded 5 server scripts, 317 recipe additions, 296 removals, no failed recipes. 20 residual GeOre shard recipes found during development were removed by ID. Final export has zero smelting/blasting outputs with ingot IDs.
- s85c/d verified the starter locker, PMW missing-parts and occupied-space rejection, formation and expansion to volumes 1, 2 and 3. A test-only probe initially read the controller before PMW initialized. A guarded recheck confirmed formation. The server kept the chip and Mekanism locked after a 120-second Grid study unlocked the Powah orb. UI inspected at 1440×900. No hourly leak or multiplayer claim.
- JFR sampled allocation over the final 72 s, including shutdown, fell from 10,823 MiB (s85a) to 3,338 MiB (s85d). This measures allocation churn. Exit full GC still showed about 5.6 GiB. s85c isolated EMI rebuilding Ars enchantment recipes after each research sync. s85d used JEI and did not trigger that rebuild. Memory still fluctuates.
- s85e/f denied a missing drive, linked the Köz door, returned the crew member to the same ship and moved 64 blocks locally for 108 WE. s85f traversed Overworld → Köz → Kırağı → Arşiv → Yarık → Yankı → Overworld. Costs at launch were 1,000 per planet and 2,500 each way across the universe boundary. Test code supplied route permissions, module counts, bank balances and reset cooldowns. A mock matrix capacity was overwritten by the real periodic matrix scan mid-flight. Resource production and vessel upgrades in ordinary play still need acceptance.
- `tools/build-curseforge-package.ps1 -ExternalModsDirectory <verified-cache>` built the local import ZIP. CRC, manifest, three embedded JARs, fork hashes and disabled web config verified. No personal profile, options, logs or credentials included.

- s85g started with harvesting off. With harvesting on, the initial 300 WE stayed capped until an Ender pearl was inserted. It rose to 302 WE in the next reading. In the field, an airborne attempt had been refused. A controlled open-air test over red sandstone at 102 blocks from the Köz exterior registered the red sand sample on the ground and granted exploration credit. The test supplied the material and a temporary landing pad.

## Desktop installation

- Closed-game backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-voyage-20261229-002954`. All seven save folders (691,850,106 bytes) verified file by file. Checked previous binaries and normalized text against the previous lock and observed FTB rewrites. No conflict with local edits. Updated 149 paths and then backed up and refreshed one additional unchanged chapter whose old FTB sort index failed validation (`35_apoth.snbt`, separate from the inventory JSON). Original saves were never launched or modified. Server config changed only the local enabled flag.
- `tools/test-newworld-instance.ps1 -InstanceRoot <New World> -PendingCurseForgeScan` passed after that correction. 316 pinned add-ons, 309 active mod JARs, NeoForge 21.1.268, scripts, FTB, JEI and portal preferences verified on disk. The launcher catalogue has not been rescanned. No laptop update requested for this build.
- Local ZIP `dist/voyage/release/New-World-development.zip` SHA-256 `37ceccf6be133ac8c9ba197a8832fb0b406b468fa06c8a54fcf0b99099d60fcd`. Personal saves and local test harnesses are outside Git.

## Remaining acceptance

Start a separate survival world. Complete the tour, visit the surface, collect the locker, power the existing Powah reactor, study charcoal, build PMW, cast iron, inspect both installed networks, upgrade the engine, register Köz and fly under normal power and cooldown rules. Check old-world migration on a copy, all late automation bypasses, long-play RAM, multiplayer permissions and the AE2 Useful Utilities bookmark button. See [Known issues](../../docs/Known%20Issues.md) for remaining third-party diagnostics.

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Prior release](2026-12-28_desktop_industry.md) · [Player guide](../../docs/20_Chapter_1_Kurtarma.md)
