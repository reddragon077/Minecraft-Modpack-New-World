# 2026-11-30 — laptop — Bulk mod maintenance

Status: `verified startup; world-level acceptance pending`
Branch: `main`
Build: NewWorldCore .72.1 and DoctorWhoMod v5.8.19 unchanged.

## User goal

After adding CelesTech and Immersive Portals CE, user updated NeoForge/GeckoLib and reported a startup crash. They removed SecurityCraft after diagnosis, then authorized checking and installing compatible mod updates in bulk.

## Starting state / decisions

- Canonical main was clean at 1a6de8c55000c56a68e83a8638678b1ae8fdfab0; fast-forward pull was already current.
- Original crash 09:30:59: SecurityCraft camera ChunkMapMixin and ImmPtl MixinChunkMap_C collide at priority 1100. AllTheLeaks triggers class loading but is not the root cause. User removal retained; no SecurityCraft reinstallation.
- Minecraft 1.21.1 / NeoForge 21.1.268; CelesTech 0.1.12-alpha requires GeckoLib >=4.9.3 and loader >=21.1.264, satisfied by 4.9.5/21.1.268. Its embedded mod version is 0.601.5. NewWorldCore integration with its tablet is not implemented.
- 127 compatible enabled CF update offers audited; Sodium/FFA held, 125 installed. Advanced Peripherals additionally requires CC: Tweaked >=1.119.0; official Modrinth 1.122.0 replaces unmanaged 1.116.1. Three necessary libraries installed, no unrelated new mod additions.

## Changes / preservation

- 126 upgrades total plus MezzConfig 0.7.1, Iskandert's Library 1.14.0.2.0 and Another Config Manager 1.1.0.0.0.
- Hash-verified 5244-file backup (1261498016 bytes) at runtime backups/mod-updates/2026-11-30-batch01, containing original mods/config/defaultconfigs/kubejs, all four worlds, metadata/options. Old replaced JARs also preserved in retired/. Download size/SHA-1 checked for CF; CC public SHA-512 checked. No save edits or cooldown reset.
- CurseForge background scan briefly locked Nature's Spirit during replacement. The transaction stopped, original JAR remained; scanner metadata snapshot preserved, CurseForge closed, idempotent installation resumed from the journal. Final files and metadata reconciled without losing original backups.
- Core SHA-256 2cba0f04b92420d34cc1e66837c7a5256efd9fb96ebba5e897d05729439bf6c2; Doctor SHA-256 66c1c5e272ccb8e9c54fd879d16da75045a4c9ea07cebbf65fab455a99e38356 retained.
- manifest/lock/readable inventory and migrated config schemas refreshed. CC: Tweaked's Modrinth pin and restore/package support prevent missing external mods or invalid CF -1 IDs on other machines.

## Verification

### Passed

- Main menu observed 30 Nov 09:54: NeoForge 21.1.268 / 347 loaded IDs (nested mods included), startup took 96.512 s. Quit Game 09:54:39, no world opened. The old SecurityCraft/ImmPtl startup failure did not recur.
- KubeJS startup/client scripts each loaded 1/1 with 0 errors / 0 warnings.
- Archive metadata dependency audit, old/new hashes, preserved custom fork hashes and verified backup.
- Post-startup hashes: all 4216 protected save/Core-config/custom-JAR files unchanged. PowerShell syntax and external-pin verification passed. Package builder downloaded CC independently, produced import ZIP; manifest IDs and all three packaged JAR hashes checked, no runtime metadata/worlds/logs/options included.

### Observations / not tested

- First startup imports JEI legacy settings into config/jei/client. Removed keys generate import diagnostics; originals and migration backups preserved. Resource/model warnings (including existing Born in Chaos missing models), entity-icon messages and Replication texture path warnings remain; startup success does not mean an empty log.
- No world/server loaded: actual portal crossing, tablet, custom ship interaction, updated server recipes and registry/save compatibility remain open. No repeat/extension of prior gameplay acceptance claimed.
- Keep Sodium 0.8.12 and FFA 0.116.14 for the next world test; FFA update changes embedded networking 4.3.1+30a980d919 to 4.3.1+204211bf19. Retaining the existing version is not a claim that every Portal path is already compatible.

## Next executable step

One grouped session: world entry, CelesTech tablet, portal round trip, ship UI/basic interaction. Backups retained. Then resume the previously partial Stage 12 only on user request. See docs/maintenance/2026-11-30-mod-updates.md for exact changed files/pins.
