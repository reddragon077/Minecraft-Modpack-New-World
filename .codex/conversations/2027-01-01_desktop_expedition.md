# 2027-01-01 — desktop — Expedition duration and Stage 12

Status: verified for timer and listed single-player checks. Stage 12 remains partial.
Branch: main, started at ca619d4d1b6b01b159ca8b55d4ff51889173e30f
Build: `NewWorldCore-1.21.1-NeoForge-0.5.109.0-alpha-expedition.jar` (9,147,116 bytes), SHA-256 `4f88feded7964d0df645e04cee33f2109877ccef194d1e4217f84e438f6a29ff`
Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` (4,775,735 bytes), SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Allow more exploration before returning to the ship. Start at 15 minutes and add three five-minute upgrades. Continue the first open item on the roadmap.

## Starting state

REDDRAGON07, NeoForge 21.1.268. Clean fast-forward check and strict .108 profile check passed before work. The previous build used 480 seconds with increments of 60, 120 and 180. Its ten-bit seconds field could represent at most 1,023.

## Decisions

- Reuse the Sefer skill IDs pulse, air, tank and charge. Keep saved seconds, access conditions, rescue cooldown, warning thresholds and environmental effects. Refill the entire capacity in one minute at any tier, half a minute with charge. No new room or hardware.
- Allocate 11 bits to seconds and 2 to the four capacities in the same 13-bit space. The higher fields, including the ten-step tour and its replay flag, stay in place. Match client and server versions.
- Work from copies. Leave laptop synchronization paused.

## Changes

- Expedition, ExpeditionStatus, PlayerShipScreen, manifest, build script and standalone ExpeditionStatusSmokeTest. Updated tools/chapter1/echo.py and check.py, `kubejs/data/newworldcore/puffish_skills/categories/sefer/definitions.json`, the owned JAR and pack-lock.json. Updated installation notes, both introductions, player guides, roadmap, evidence and handoff.
- Prior NewWorldCore SHA-256 `b3220fde9ba22450e0442955fa0db12debc33f29a62e7d2c0b6d60541c406304` was preserved before replacement. Desktop backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-support109-20270101-155718` verified all 5,406 files, including both JARs, previous skill descriptions, 12 saves and 31 WorldEdit schematics. Replaced NewWorldCore and Sefer definitions only.

## Verification

### Passed

- Ran `tools/build-newworldcore-geology-patch.ps1` with JDK 21 and ASM 9.8. All build checks passed, including 10,808 legal timer round trips across eight skill combinations, invalid values, flag preservation, recharge and alert tests.
- Ran `tools/chapter1/check.py` and `check_compat.py` with the .109 registry export. 231 quests, 600 IDs, 42 skills, 203 custom recipe locks, 34 gated outputs and 31 active compatibility records. Built `dist/community109/New-World-development.zip`. CRC, two owned JAR hashes, exact skill definitions, 320 pins and 29 bundled schematics verified. The temporary test mod, saves and logs are absent.
- In two isolated single-player copies of the earlier survival test save, the first observed 585 seconds aboard matched 480 plus seven 15-second refills. The activation method on an empty test tag returned 900 seconds. In the first copy the probe granted points, unlocked each skill via Puffish and set the meter one second short of each cap. Tablet readings after ticking were 900, 1,200, 1,500 and 1,800 with all five route bits still present. The final 62 seconds ran at normal speed, with both chat warnings and automatic recall.
- The old RoomControllerMenu at (-5,112,-20) handled separate, scan and integrate. ENGINE_MATRIX emitted sequence 4 severity 1 and sequence 5 severity 0. One HUD notice, no repeat after travel. The current in-world panel has no equivalent off switch.
- A separate test consumed WE using WarpEnergySystem. 190/1,000 and 40/1,000 produced warning and critical events in the closed HUD and history. Holding 40 caused no repeats.
- Minecraft tick sprint on an exposed stationary Yeryüzü platform in survival. Checked the clock every active server second. Both complete timers warned at 60 and 15 remaining, then returned to the ship at exactly 900 and 1,800 seconds. Full capacity recharged from zero in 60 seconds, then in 30 seconds with charge. Started each run at 100 water, 50 per nutrient and no meal effects. First run returned at 40 water and 30 nutrients. Second used Canteen.change at 35 water, consumed three sips and returned with 36 water and 10 per nutrient. The probe supplied no water during either trip except those sips.
- Third single-player copy. At 35 WE with fuel harvesting off the level stayed constant. Enabled harvesting and observed 45 WE. The probe then topped up to 300 WE to test recovery. WARP went from severity 2 to 0 with one resolution. This was a controlled recovery, not a full production test.
- Tested Collection with a temporary buffer and transfer delay. At 205 and 256 of 256 types, saw warning and critical alerts. A repeat item was accepted, a new type refused. In Köz the probe supplied one iron ore, a matching known-resource cache and target, then enabled mining with the handbrake locked. BUFFER_FULL left the ore untouched. Removed 70 types. Actual machine processing mined once, delivered one raw iron, and sent two separate resolutions. This isolates extraction from natural research and ore generation.
- The probe moved the player to temporary platforms in the same dimension as the exterior, from 240 to 5,206 blocks. Outside 5,000 blocks the client received no events. Returning aboard restored the sequence ending at 10 without replaying old HUD notices. Leaving and rejoining the save in the same client produced a new sequence with only DRIVE severity 2 as event 1. Remaining air was 900.
- `tools/test-newworld-instance.ps1` verified the deployed desktop profile on NeoForge 21.1.268 with 320 pins, 312 active JARs, quests, KubeJS, JEI preferences and portal settings. Matched the new JAR and skill file against the tested build. Rechecked the 5,404 unchanged file hashes against the backup.

### Failed

- The temporary observer first compiled with a package-private overlay counter. Made it public in the observer and rebuilt. No observer code ships.
- Initial local installer stopped before staging files because a parent DirectoryInfo lacked the provider property PSIsContainer. Checked the unchanged .108 profile, corrected the local type check and reran successfully.
- Existing AE2 Useful Utilities JEI bookmark mixin and optional third-party resource warnings still appear during client startup. A transient matrix data notice can also appear while the initial ship data loads. These are separate from the tested offline and low-WE events.

### Not tested

Co-op, protection plugins, player-operated matrix maintenance, natural research and landing progression, every planet and the balance of a full walking or running route. Single-player fixtures used temporary platforms, test points and prepared conditions.

## Next executable step

Test death and respawn on the same connection, then the actual drive gate in the [Stage 12 checklist](../../docs/18_Ship_Alerts_Runtime_Kabul.md) before the Yeryüzü route. Leave the player's WorldEdit layouts unchanged.

## References

[Previous sortie](2027-01-01_desktop_alerts.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Player guide](../../docs/21_Tanik_Sefer.md)
