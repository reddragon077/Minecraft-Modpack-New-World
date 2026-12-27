# 2026-12-27 — desktop — playable alpha

Status: verified desktop install, partial game acceptance

Branch: main from `9ab6da7`

Build: `NewWorldCore-1.21.1-NeoForge-0.5.75.0-alpha-deposit-reserves.jar` • SHA-256 `e35c4e41d5b436596fb258ce1f01086bdf0bf5d97a3063d01cfe8f3f68988e0a` • 3720809 bytes

Doctor: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.19-Tall-Large-XLarge-Swap.jar` • SHA-256 `66c1c5e272ccb8e9c54fd879d16da75045a4c9ea07cebbf65fab455a99e38356`

## User goal

Continue the roadmap, restore survival play, remove Create and three add-ons, and bring compatible AE2 extras from Project Infinity without other large systems.

## Starting state

Desktop files matched the previous lock. The open launcher restored old profile metadata, 275 entries and NeoForge 21.1.238. The authoritative pack requires 21.1.268.

## Decisions

Use a verified separate backup and fresh disposable survival worlds. Keep the original saves local and unchanged. Exclude ProjectE, Botania, Blood Magic, Extended Crafting bridges and Sky Logistics. Preserve zinc via KubeJS. Keep REMI disabled and retain the accepted portal settings.

## Changes

- Refreshed manifest, pack-lock, mod list, Create configs, KubeJS zinc/loot/recipes, NewWorldCore patch sources, patcher, tests, build tool, alert config, guides and roadmap.
- The patch build now resolves compile-time client libraries from MinecraftInstall. The baseline is the verified .57.0 artifact from commit 6253b28. Only the project-owned build belongs in Git.
- Backup under Minecraft root `Backups/NewWorld-playable-20261227`. All 5301 files verified. After deployment, all four worlds (4229 files) and options matched. No user save opened. The local profile override is 10 GiB, English JVM locale. The app was closed, its remaining background process stopped, and CurseForge restarted after deployment.

## Verification

### Passed

- `tools/build-newworldcore-geology-patch.ps1` using Java 21 + ASM 9.10.1 passed 18 suites plus the Doctor engine fixture. Distribution across 10000 seeds was 8799 regular, 1015 massive, 186 motherlode.
- Isolated NeoForge client, 285 active JARs plus temporary probe. New survival world seed 881122 and reload of a disposable copy. Physical iron center (600, -24, 584), six occupied chunks. Removing a block and invoking the extraction hook twice changed 1333 to 1332. Clearing all measured positions resulted in 0, still 0 after reload. No missing blocks from the 21 palettes.
- 102 new recipe IDs including all 93 core items, two startup and three server scripts loaded without errors, 184 total KubeJS additions. Zinc with iron pickaxe produced raw zinc. Placing capsule in test linked its owner. Shell checks 0/1/2/3, unauthorized use and missing study/energy rejected.
- Real client with a temporary test mod and staged ship, study, route and power data. The selected exhausted deposit returned DEPLETED 0%. Controller logic rejected missing research and insufficient FE without spending the ten iron inputs. With 1, 3 and 6 studies, Mk I/II/III reported 2/4/8 ingots, took 1/2/4 inputs and drew 4000/6000/8000 FE. No registered interior door blocked emergency return. With a registered capsule door the real return succeeded, selected raw_iron at (600,-24,584), encoded one-hop plan and 4321 WE all stayed unchanged. Cooldown sampled at 1799699 ms. This test seeded the plan and called the server action directly. It did not simulate user confirmation, full machine automation, or flight.
- `tools/update-mod-list.ps1`, `tools/build-curseforge-package.ps1` and ZIP validation passed. Exactly the two custom builds and pinned CC: Tweaked are bundled. After restarting CurseForge all 292 metadata pairs and file hashes matched, 285 active JARs, no Create, two custom SHA-256 checks and CC SHA-512 passed.

### Failed

- Initial Turkish JVM caused invalid FTB Stuff property. Sky Logistics generated 559872 WorldEdit states and severe memory pressure at 7 GiB. Removed from the selection. KubeJS noDrops suppressed zinc loot and textureAll was unavailable. Both fixed and retested. An isolated staging run with legacy Create files was discarded. Test-only forced stops were never applied to a user world.
- Non-fatal third party resource, GuideME and EMI/JEI diagnostics remain. Logs and temporary harness are outside Git.

### Not tested

Full survival playthrough, full automated Mining Module extraction against the selected deposit, visual HUD and percent, protection/multiplayer, portal FPS, and the full long-term research and balancing scope.

## Next executable step

Use the locked profile and a fresh world. Check a linked ship's two new discovery notices, target a fully generated deposit and run real extraction through buffer-full and last-block boundaries. Compare the GUI with the ledger. Keep legacy saves untouched.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [AE2 pins](../../docs/maintenance/2026-12-27-ae2.md) · [Previous desktop sync](2026-12-27_desktop_github_sync.md)
