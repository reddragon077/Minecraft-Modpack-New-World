# 2026-12-31 — desktop — Ship systems .94

Status • verified cases below
Branch • main, started at `5ecbf41d8b25336af631f57c125cc1049901dae5`
Build • `NewWorldCore-1.21.1-NeoForge-0.5.94.0-alpha-auxiliary.jar` (4314628 bytes) SHA-256 `96330efbb8a88874e02d26bf2dc17aa30a6e904981c0e8af5aa309546e18f16d`
Doctor • unchanged 5.8.21 Voyage SHA-256 `cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc`

## User goal

Install permanent upgrades via a separate tablet page, put five named machines on the deck, power all FE loads through the arc and keep automatic mining independent of Mining Shield. The player will lay out their own bridge.

## Starting state

Clean main on RedDragon07, checked with fetch and fast-forward only. Desktop had the .93 core, previous quest data and the Doctor fork. The earlier handoff recorded the player's verification of the repaired telemetry.

## Decisions

- Keep FE/t and one shared ship matrix. The fuel-free arc progresses automatically from 2,000 through 5,000, 10,000, 20,000, 40,000 and 65,000 to a hard ceiling of 100,000 FE/t per ship. It follows existing study milestones. Only the bound reactor can produce. The cap applies to production. Existing network limits, reserve and other energy sources stay in effect.
- Independent mining switch, initially off. The brake must be set. Releasing it clears the switch, even if locked again in the same tick. Preserve the DWM player haste shield and separate exterior field. The native radar and mining hardware continue to handle data, collection and routing. ComputerCraft mining calls now use `setMiningEnabled` and `getStatus().miningEnabled`.
- Ship owners can use the same controls at the old bridge and new mining module. Keep existing rooms, lower deck controllers, mining module, collection buffers, chip storage and CC cables. Commission only new unoccupied positions on fresh ships.

## Changes

- NewWorldCore tablet, models, saved services, version, ASM hooks and tests, quest text, 6 new schematics including a 19×3×3 grouped paste. Documentation, release and laptop instructions updated.
- Desktop backup and installation recorded in [HANDOFF](../HANDOFF.md). No laptop transfer.

## Verification

### Passed

- Build smoke suites and binary audit of all six mining consumers. The embedded manifest matches source. Gameplay export checks covered 231 quests, 144 crafting locks, 42 skills, compatibility and book entries. The community ZIP passed CRC and all 21 schematic bytes and the core matched the repository.
- Isolated NeoForge 21.1.268 client, single player. Fresh ship had all five hubs. Legacy panel opened with the DWM shield on. It started and stopped independently, the same-tick release cleared the switch and the two-step HUD stop worked. With Mining Shield off the new miner scanned 98,304 positions. With no study it waited with 1,075 unknown targets. Resource and radar pages opened. Base production was 1,986 FE/t net after loads. Field on with mining off passed.

- In the isolated previous ship copy, the same final JAR passed casing click safety, GUI installation, rejected repeat installation and old packets, the full row research lock, automatic MK3 transition, 5,000 and 100,000 FE/t measurements, live telemetry, field range, poison, fire clearing, mob displacement and gravity reset. A grouped WorldEdit paste succeeded. Rebinding with a second reactor measured 98,486 net FE/t after loads. Breaking its casing stopped production. Both game checks used offline probes only in ignored scratch directories.
- With a temporary test-only known-item cache in the isolated ship, the runtime extracted seven ilmenite blocks and reported seven AE transfers with Mining Shield off. After switching off excavation and enabling Mining Shield, the count remained at seven for another 140 ticks. No simulated research was installed in the game profile. Actual Replication output routing with a learned chip remains untested.
- Backed up 5,160 files including ten worlds and 17 schematics to `NewWorld-auxiliary-20261231-084237`. Installed one .94 core, 11 text/quest files and six new schematics. The separate creative test seed (level.dat SHA-256 `e3726f8b8c405278eaae8af1962627677289907f3950efd1f1ded5f76eb726ac`) uses the tested blank world with the new title, version and time. Installed files passed the profile verifier with pending launcher catalogue refresh.

### Failed and corrected

- Earlier fixture counted client frames as server ticks during a dimension switch. Used actual world time and independent server ticks for the repeat. Fresh generation initially skipped two mapped positions inside old matrix walls. Moving assembly after the old room conversion fixed both.
- Existing third-party log messages include an AE2 Useful Utilities JEI bookmark mixin descriptor warning and Born in Chaos models. Neither stopped these runs. No third-party JAR edits.

### Not tested

- Full manual research campaign, all mod machines or cable configurations, multi-player, all layouts and rotations, actual planet-specific gas systems, planetary round trip, personal worlds and laptop. The current field filters the vanilla poison effect. No claim of general gas integration.

## Next executable step

Review the chosen WorldEdit placement on a copy, including buffer, cables and space for the foundry. Keep the bridge monitor functioning. Keep personal builds local.

## References

[Tablet and systems](../../docs/Gemi_Donanimi.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Previous build](2026-12-30_desktop_sockets.md)
