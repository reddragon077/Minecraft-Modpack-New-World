# New World current handoff

Updated: 2026-12-27
Machine: desktop
Branch: main
State: **Desktop files and profile verified against 66513f5. Desktop launch is pending. The laptop portal range acceptance stands and FPS tuning remains open.**

## Current build

- NewWorldCore: `NewWorldCore-1.21.1-NeoForge-0.5.72.1-alpha-unified-ship-alerts.jar`
- SHA-256: `2cba0f04b92420d34cc1e66837c7a5256efd9fb96ebba5e897d05729439bf6c2`; 3701750 bytes.
- Doctor: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.19-Tall-Large-XLarge-Swap.jar`
- SHA-256: `66c1c5e272ccb8e9c54fd879d16da75045a4c9ea07cebbf65fab455a99e38356`.
- Minecraft 1.21.1 / NeoForge 21.1.268. GitHub main is canonical. The two local clone and instance paths are in `machines/`.

## Desktop sync, 27 December

- Fast-forwarded from `3a3f35e` to `66513f5`. Verified 279 CurseForge pins, 273 active root JARs, the loader and 628 shared files. No new build or gameplay changes.
- Local backup under the Minecraft root at `Backups/NewWorld-desktop-sync-66513f5/original`. All 4,229 files in the four desktop worlds, options.txt and 162 local-only files retained their hashes. Worlds stay local to each machine.
- CurseForge was in the background during the folder swap. The profile on disk passed repeat checks. Check the selected loader before first launch.

## Laptop maintenance, 30 November

- User screenshots show the corridor rendering after CelesTech smoothing was disabled. User accepted the increased portal range and reported a small FPS drop. Log 10:37–10:39 records travel both ways for each internal room link and the normal exterior entrance. Settings in config/immersive_portals.json are reducedPortalRendering=false and indirectLoadingRadiusCap=6, with pre-change backup at backups/config-tests/portal-range-20261130-01.
- CelesTech tablet HOME was observed. Server KubeJS loaded 2/2 scripts and added 82 recipes without KubeJS errors. Other EMI/JEI recipe diagnostics remain open.

- 30 Nov: 126 third-party mods updated (125 CF plus CC: Tweaked), 3 required libraries added. User-added CelesTech/Immersive Portals CE and GeckoLib/loader updates reconciled; SecurityCraft removed by user after camera/portal ChunkMap mixin collision. Exact pins in manifest/lock, full list in docs/maintenance/2026-11-30-mod-updates.md.
- Sodium 0.8.12 and Forgified Fabric API 0.116.14 held. CC: Tweaked 1.122.0 is a Modrinth externalMods pin; tools restore/download it by SHA-512, never use CF ID -1. Resource/shader versions unchanged; REMI stays disabled.
- Backup backups/mod-updates/2026-11-30-batch01 verified 5244 files including all four worlds. Custom hashes below unchanged. Client reached main menu (347 loaded mod IDs), then Quit Game without opening a world. KubeJS startup/client scripts 0 errors/warnings. JEI migrated configs with old files preserved; resource/model warnings remain.
- Open: portal performance tuning, tablet applications and basic ship interaction. Single-player portal acceptance covers the links in the laptop test world. The user plans to reserve see-through portals for the two room arms. Review the normal ship entrance and other portal paths separately before applying that policy.
- Post-startup 4216 protected files matched backup hashes. PowerShell syntax/external pin checks and package generation/content/hash verification passed; no world/account/options/log data packaged.

## Accepted versus open

- Overview/Ship Link basic single-player acceptance retained, including loss/recovery.
- Discoveries actions accepted. Navigation view/reopen, favorite selection, current-location dedup/persistence, SEND TO SHIP preserving old route, physical terminal/manual final Y and distance accepted.
- Mining basic status/scan/extraction, resource counts, confirmed STOP, same-area persistence and physical restart accepted. Counts are mined blocks, not drops or deposit remaining.
- Emergency .71.4 normal portal arrival **inside main entrance**, successful 30-real-minute cooldown, countdown and world re-entry persistence accepted by user/screenshots/log. Beacon is canceled; separate Teleporter Room destination superseded. No automatic cooldown reset.
- Ship Alerts .72.1 **basic FE/history/recovery accepted** by screenshot: FE LOW and telemetry/matrix warnings appear RESOLVED, 0 ACTIVE / 0 UNKNOWN, history pagination. User subsequently confirmed HUD notification and GUI close/reopen were fixed. Do not request these basic tests again.
- Last build passed 16 suites plus actual Doctor entrance portal/WE fixture. This documentation turn did not rebuild.
- Stage 12 remains partial: new Structure/Geological discovery notices not implemented; all warning kinds, full-buffer/drive, alerts link/logout, multiplayer/protection/load tests are not newly accepted. Earlier Navigation/Mining/Emergency extended tests and Emergency target/route/WE in-game comparison remain open. Automated/source proof is not runtime acceptance.
- Stage 13 advanced deposit variations and Stage 14 actual reserve/depletion ledger remain later work; no Remaining % inferred from scan leftovers.

## Behavior to preserve

All raw Overview warnings feed bounded session history/HUD; FE/WE thresholds only in overview.properties (20%/5%). Unknown data does not resolve old faults. Collection type slots and current flight destination drive checks remain. History defaults to 16 transitions / 5 rows, survives GUI reopen, clears on logout; HUD is vanilla action-bar with dedup.

SAVE CURRENT LOCATION only saves a favorite; SEND TO SHIP only selects shared target; neither changes route/flight/WE. Emergency also leaves target/route/flight/WE untouched; confirmed STOP only turns Mining Shield OFF. Physical terminals retain detailed controls.

Structure Field Survey shared default is **20 tick / 1 second**, not historical 80; Geological remains 80 tick / 4 seconds.

## Preservation / handoff

Historical JAR backups remain under runtime backups/custom-mods, including pre-unified-alerts-20260929-01. The current 30 November maintenance backup is backups/mod-updates/2026-11-30-batch01 and contains all four worlds plus old mods/configs; third-party JARs and migrated config schemas changed, custom forks/worlds/cooldowns did not. Older documentation-only claims describe the September closeout, not this maintenance turn.

Current human documentation: README, CHANGELOG, docs/19_Oyuncu_Rehberi.md; acceptance scope docs/15–18 and canonical roadmap docs/12.

## Next executable step

On desktop, select the original **New World** profile in CurseForge. Confirm NeoForge 21.1.268 before launching to the main menu. Avoid Update All so the Sodium and Forgified Fabric API pins stay in place.

When tuning portal performance, compare the accepted cap of 6 against a lower cap from the same viewing position. Check corridor visibility and measure FPS before choosing the cap. For the portal scope change, identify the two ship room links and confirm the desired ship entrance behavior before disabling other portal paths. Resume **Stage 12 open scope** when the user requests feature work.

Historical evidence remains in project-memory, dated conversation records and Git history. The latest record is [desktop sync](conversations/2026-12-27_desktop_github_sync.md).
