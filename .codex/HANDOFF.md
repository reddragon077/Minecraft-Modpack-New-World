# New World current handoff

Updated: 2026-11-30
Machine: laptop
Branch: main
State: **World entry/tablet HOME observed; portal view black. CelesTech smoothing disabled as a candidate fix; restart/portal retest pending.**

## Current build

- NewWorldCore: `NewWorldCore-1.21.1-NeoForge-0.5.72.1-alpha-unified-ship-alerts.jar`
- SHA-256: `2cba0f04b92420d34cc1e66837c7a5256efd9fb96ebba5e897d05729439bf6c2`; 3701750 bytes.
- Doctor: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.19-Tall-Large-XLarge-Swap.jar`
- SHA-256: `66c1c5e272ccb8e9c54fd879d16da75045a4c9ea07cebbf65fab455a99e38356`.
- Minecraft 1.21.1 / NeoForge 21.1.268. Canonical clone: D:\Projects\Minecraft-Modpack-New-World. Runtime: C:\Users\suley\curseforge\minecraft\Instances\New World.
- GitHub main is canonical; desktop is registered, not revalidated during this closeout.

## Current maintenance

- Latest follow-up: user world/tablet HOME screenshots accepted only for those observations. Portal-facing scene goes black while HUD/held item render; Portal test FAILED. Set only CelesTech [suavizado] activo=false after game exit; backup backups/config-tests/portal-postprocess-20261130-01. Inspected community diagnostic addon performs this same bypass but was not installed. Candidate requires a fresh-launch portal retest; no resolved claim yet. Server KubeJS loaded 2/2 / 82 recipes without KubeJS errors; other EMI/JEI recipe diagnostics remain open.

- 30 Nov: 126 third-party mods updated (125 CF plus CC: Tweaked), 3 required libraries added. User-added CelesTech/Immersive Portals CE and GeckoLib/loader updates reconciled; SecurityCraft removed by user after camera/portal ChunkMap mixin collision. Exact pins in manifest/lock, full list in docs/maintenance/2026-11-30-mod-updates.md.
- Sodium 0.8.12 and Forgified Fabric API 0.116.14 held. CC: Tweaked 1.122.0 is a Modrinth externalMods pin; tools restore/download it by SHA-512, never use CF ID -1. Resource/shader versions unchanged; REMI stays disabled.
- Backup backups/mod-updates/2026-11-30-batch01 verified 5244 files including all four worlds. Custom hashes below unchanged. Client reached main menu (347 loaded mod IDs), then Quit Game without opening a world. KubeJS startup/client scripts 0 errors/warnings. JEI migrated configs with old files preserved; resource/model warnings remain.
- Open: portal visibility after smoothing bypass, portal round trip, tablet applications and basic ship interaction. World entry and tablet HOME are observed; no blanket registry/save/gameplay acceptance. No tablet integration implemented; Stage 12 status below retained.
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

Check clean main / fast-forward state and read the newest portal diagnostic record. First relaunch and look at the same portal with CelesTech smoothing off; user feedback is pending. If clear, check crossing/return and tablet usability together. If still black, record that negative result before isolating another renderer path. Retain backups; do not blanket-update Sodium/FFA or reset cooldowns. Resume **Stage 12 open scope** only when the user requests feature work; prior accepted core tests remain accepted.

Historical implementation evidence remains in project-memory, dated conversation records and Git history. Newest record: conversations/2026-11-30_laptop_portal_black_screen.md.
