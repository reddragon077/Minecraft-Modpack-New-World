# 2026-12-27 — desktop — GitHub and CurseForge sync

Status: `verified` for files and profile on disk
Branch/commit: `main` / `66513f51e9e475406f6dfb7e00c5a34f5414da1f` before recording this handoff

## User goal

Bring the desktop clone and the local New World profile up to the laptop revision published on GitHub.

## Starting state

Desktop main was clean at `3a3f35e`. The profile used NeoForge 21.1.235 and NewWorldCore 0.5.59.10. Minecraft was closed. CurseForge was running in the background.

## Decisions

- Keep laptop gameplay acceptance and the partial Stage 12 status unchanged. Use the published binaries without rebuilding.
- Keep the four desktop worlds, personal settings and local-only files. Preserve REMI disabled and the Sodium 0.8.12 and Forgified Fabric API 0.116.14 pins.

## Changes

- `git fetch origin main` and `git merge --ff-only origin/main` advanced the clone by 44 commits.
- Verified a 5,257-file local backup under the Minecraft root in `Backups/NewWorld-desktop-sync-66513f5/original`. The original profile file has a `.bak` suffix. The previous mod and settings directories are also in `previous-folders/`.
- Staged the 126 changed CurseForge versions and five additions against the lock. Retired SecurityCraft, updated CC: Tweaked to 1.122.0 and installed NewWorldCore 0.5.72.1. Used `tools/apply-to-instance.ps1` on a staging copy. Applied 79 changed and 36 new shared files.
- Reconciled the local launcher profile with the installed NeoForge 21.1.268 loader and the pinned file IDs. Swapped the prepared folders and replaced the profile with the original identity intact. Updated `machines/desktop.json` and the handoff records.

## Verification

### Passed

- Verified all 279 CurseForge files by SHA-1, the manifest and installed records by ID and enabled state, CC: Tweaked by SHA-512 via `tools/restore-external-mods.ps1 -VerifyOnly`, both forks by size and SHA-256, and all 628 shared files. Counted 273 active root JARs. Repeated the checks on the installed profile.
- `NewWorldCore-1.21.1-NeoForge-0.5.72.1-alpha-unified-ship-alerts.jar` SHA-256 `2cba0f04b92420d34cc1e66837c7a5256efd9fb96ebba5e897d05729439bf6c2`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.19-Tall-Large-XLarge-Swap.jar` SHA-256 `66c1c5e272ccb8e9c54fd879d16da75045a4c9ea07cebbf65fab455a99e38356`
- All 4,229 save files, options.txt and 162 local-only files matched their pre-sync hashes. The loader matches the local version file and its client and universal archives opened successfully.

### Failed and recovered

- CurseForge detected the initial backup copy under the instance as another profile. Moved the backup outside the instances directory, restored the original metadata copy with a backup suffix and rechecked all hashes. Only the original profile remains at the registered path.

### Not tested

CurseForge display after restart, desktop startup, world load, portal behavior and FPS. The laptop observations remain scoped to that machine.

## Next executable step

Check that **New World** shows NeoForge 21.1.268 after reopening CurseForge. Launch to the main menu without using Update All.

## References

- [Desktop registration](../../machines/desktop.json)
- [Laptop maintenance](2026-11-30_laptop_mod_updates.md)
- [Portal acceptance](2026-11-30_laptop_portal_range.md)
