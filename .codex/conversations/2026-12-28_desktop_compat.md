# 2026-12-28 — desktop — Recipes and portal transitions

Status: verified in isolated single-player tests. Main desktop player test pending.
Branch: main, based on 3d6f232316abc0b0c9a80383579a524480c885d0
Build: `NewWorldCore-1.21.1-NeoForge-0.5.83.0-alpha-compat.jar` (3864908 bytes)
SHA-256: `9c0113db98a54ed9ff457a1af458ccdfc113ccd3973398cb28e4ccbc37aae572`
Doctor: unchanged 5.8.20-ProjectE, SHA-256 `b9354c7407fd9831e14b2c0f81925871b205e8221c9919e1af2122d32790a1b6`

## User goal

Fix the 45 third-party recipe failures and portal warnings before the desktop play session. REDDRAGON07 owns builds and is the next player test machine. No laptop update or broadcast.

## Starting state

.82.1 on Minecraft 1.21.1, NeoForge 21.1.268, Java 21. The desktop profile and the pinned core matched. The controlled .82.1 run reported 30,181 recipes, 45 parse failures and four broken tags. Jade used the bridge camera at the recovery room after teleport. The client animation timer could advance well beyond the first authoritative world time. Immersive Portals posted two generic chat notices.

## Decisions

- Preserve the 319 pins, 312 active JARs, progression, advancement IDs, room data and radius cap 6. No Create dependency. No changes to vendor JARs.
- The two SC Guns presses now take one Ars Nouveau experience gem to restore one depleted diamond steel ingot. This balance choice needs player feedback.
- Only the existing many_mods and entityculling reminders are dismissed in the portal config. Keep global and shader warnings, cross-portal interaction and ordinary camera culling. No log filtering.

## Changes

- The four directories under kubejs/data contain 68 recipe overrides at their original IDs. 15 Mekanism conversions retain ore counts, yields and chemical quantities. Seven IE crushers use the new output representation. Two presses and six Alex’s Mobs guides complete the 30 active repairs. The two food lists are representative examples. The 14 EMI JEI Compat entries and knife upgrade require absent integrations. 21 SC Guns and two AEAllPattern recipe book categories are fixed separately.
- OptionalTagMixin changes just the named contributions from SC Guns and GeodeJEI. Other packs retain their tool entries. Empty optional sets remain valid. JEMI slot alignment, generator chemical registration, empty KubeJEI operations and missing smithing preview inputs are handled in four client mixins. The incomplete Quark rune_smithing_blank preview is skipped locally. No smithing recipe is removed.
- Jade falls back to the current eye for large camera discontinuities. Portal block targeting waits for the camera after clearing stale remote hits. Portal animation reinitializes on a backwards jump over 80 ticks. Entity and block entity culling is bypassed only inside portal render layers on the render thread.
- Recheck these adaptors on version changes. tools/build-newworldcore-geology-patch.ps1 checks the additional compiler classpath against the lock. tools/chapter1/ChapterAudit.java records recipe IDs, serializers and item tag counts. tools/test-newworld-instance.ps1 tolerates the portal mod reordering the warning set.

- Desktop backup under Minecraft root `Backups/NewWorld-compat-20261228` has the prior core, prior portal preferences and verified file list. Rechecked 4,393 save files against `Backups/NewWorld-maintenance-20261228`. Old core SHA-256 `c6f881dde32431e78b6d7262d2e7dfe814339cb90fdfa0173a1755384d2fe74d`.

## Verification

### Passed

- Built with the pinned baseline, Java 21 and ASM. All 22 smoke checks passed. In the .82.1 diagnostic run, data changes alone raised the load total by 30 and the distant camera error persisted. Two final .83 runs used the same core bytes and isolated profile copies with an unshipped test driver, Turkish client and English JVM locale.
- Both runs logged 30,211 loaded recipes and zero KubeJS failures. Ran `python -B tools/chapter1/check_compat.py --export <audit>` and `python -B tools/chapter1/check.py --core <core> --export <audit>` against both server exports. Confirmed the individual 30 active, 15 absent and 23 category-corrected IDs. Tool tag sizes were 457 common and 476 toolbox. The four original tag failures were gone.
- The previous 296 Chipped and nine generator recipe viewer exceptions disappeared. The client registry contained 296 Chipped workbench, 13 generator displays and 37 trim previews. Both KubeJEI empty-list calls were checked. No global JEI or EMI switch was disabled.
- Reloaded an older test save at GUI scale 3. Checked eight legacy panels, eight tablet apps, eight station interactions, three synchronized matrix bounds and mixed Mk1/Mk8 cases. Tested forced culling outside, inside two nested portal layers and after exit with a chest and an armor stand. Set up a real same-dimension portal. Both objects were visible through it and walking across moved Z from -2.5 to 43.78. Neither portal runtime error nor either startup chat notice appeared.
- Fresh assisted survival run checked 193 shaped crafts, five expedition samples, starter gear, three controllers and station products. Both exports matched 367 IDs, 127 tasks, 30 chapters, four groups, six crew pages, 42 skills and 33 gated outputs. Both runs retained the expected 32 FTB rewrite pairs. Clock tests included an injected 160 tick rewind. With a forced Jade camera offset of 1436.21 blocks and 4.5 block reach, the block clip began at the player eye and covered 4.5045 blocks, including Jade’s 1.001 edge allowance.

- Verified the 70 changed desktop files byte for byte, 319 pins, 312 active JARs and shared quest and script data with the launcher scan pending. Checked ZIP contents and CRC for `dist/compat/New-World-development.zip`. SHA-256 `267e5fd82b1a84568783b665a72e079764c13396a0c53a55ff79f5cf69172089`. No probe, logs or saves shipped.

### Failed during development

- A temporary portal probe called client render code from the server thread with uninitialized portal axes. That diagnostic instance crashed. Moved the probe to the render thread and initialized its portal before repeating on a fresh copy. The next real portal test exposed a separate first-frame Immersive Portals targeting ray. Added the targeted camera check and repeated the same crossing.
- The first synthetic Jade check assumed that air had a hit result. The test probe caught a null target. Switched the probe to measure the actual clip segment including misses and repeated the fresh run.
- Packaging refuses to stage external mods while Minecraft is running. Repeated after the final game had exited. The remaining unrelated warnings are tracked in [Known Issues](../../docs/Known%20Issues.md).

### Not tested

No personal saves opened, no multiplayer, no FPS claim and no full unaided playthrough. The actual player ship door on this release still needs the scheduled desktop play test. Optional mods were absent. Machine registrations and ingredients were checked, without running every industrial production cycle.

## Next executable step

Use the desktop profile, try the player’s normal ship door and look through it at an entity or container. Check a Chipped workbench and both SC Guns presses. Then follow the existing tablet and matrix acceptance list.

## References

[Canonical roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Matrix](2026-12-28_desktop_matrix.md) · [Handoff](../HANDOFF.md) · [Sync](../../docs/WORKSPACE_SYNC.md)
