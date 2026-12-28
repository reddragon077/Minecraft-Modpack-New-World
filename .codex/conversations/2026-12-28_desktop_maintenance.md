# 2026-12-28 — desktop — Maintenance

Status: verified in isolated desktop worlds, player test pending
Branch/commit: main, release following 97e1002ea3b539806750c9386365b98699bc7c26
Build: NewWorldCore-1.21.1-NeoForge-0.5.82.0-alpha-maintenance.jar (3853315 bytes)
SHA-256 8b720f0a223b8a5437c430fa74383e67c17b4119a47aa931aa2845e8f65f9ae8
DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.20-ProjectE.jar unchanged, SHA-256 b9354c7407fd9831e14b2c0f81925871b205e8221c9919e1af2122d32790a1b6

## User goal

Fix the invalid item messages, reduce unnecessary work in the ship interface and prepare the desktop for the player's evening test.

## Starting state

Clean desktop main with NewWorldCore-1.21.1-NeoForge-0.5.81.0-alpha-tablet.jar, SHA-256 79b863d215d0d458b379b23a1b4d28aace554397163b5cc5767bd1586508b1a7. The .81 test produced 15 invalid air stacks on the last destination. Verified the closed profile before work on the release files. The laptop was outside this maintenance test.

## Decisions

- Trace ItemStack parsing and structure placement in disposable profiles. Keep the repair specific to CTOV mechanic templates loaded from data packs. Leave saved structures, real items, loot, mod files and the logger alone.
- Keep the ship's 24-block per-axis search, nearest-controller tie order, tier counts and missing-information fallback. Never request additional chunks. Reuse method metadata per class, with the same overload and inheritance checks. Cache no player, ship, permissions or query results.
- Preserve the portal cap of six, personal settings, all quest IDs, room plans and loader version. No new content or stage change.

## Changes

- NewWorldCore patch, build and mixin registration, client matrix lookup, server navigation and four ship adapters. Method index smoke test and final JAR checks in tools/chapter1/check.py. Release lock, mod list and guides updated.
- Closed REDDRAGON07 instance. Backed up and hash checked 4,393 save files under Minecraft root Backups/NewWorld-maintenance-20261228 and archived the previous core in its mods subdirectory. Only the active NewWorldCore changed. The test mod, world copies and profiler recordings stay outside Git and the release.

## Verification

### Passed

- tools/build-newworldcore-geology-patch.ps1 with Java 21 and the pinned .57 baseline. Build smoke tests passed. Verified the embedded patch manifest, archive integrity and hashes. Repeated tools/chapter1/check.py --core with each game export. 156 project items, 33 gated outputs, starter materials, six skill pages and 42 skills. Both tests retained 367 FTB IDs and 127 quests in 30 chapters. FTB rewrite hashes matched the expected 32 files. KubeJS reported no errors in the three script logs.
- Minecraft 1.21.1, NeoForge 21.1.268, Turkish, 1440 × 900, GUI 2. Three separate fresh peaceful survival worlds with seed 881122 and scripted setup, progression and five jumps. All arrivals matched, including Yankı at (1202, 73, -989). Raw air parses and corresponding Minecraft errors went from 15 on .81 through 4 on the first candidate to 0 on the release. 193 shaped crafts matched, tablet count one, quick transfers and distant access denial passed.
- A copy of a .80 test save at GUI 3 loaded all 21 CTOV mechanic templates, 78 tables and two shelves. All 80 invalid display items were empty. A diamond placed in a test tag survived repeat repair. Negative scope checks for a different namespace and job passed. Eight tablet tiles, legacy screens, home actions, station panels and controllers, archive, press, cancellation/refund, foundry output and three matrix panels checked.
- Java Flight Recorder with profile settings on the same fresh-world script. Sum jdk.ObjectAllocationSample.weight once per stack containing a net.newworld frame. Estimate fell from 2,490 to 1,014 MiB for that subset, about 59%. Whole-process estimates were 196,736 and 193,335 MiB. Single runs include startup and forced generation. This measures sampled allocations over time. Peak memory, retained memory and frame rate were not measured by this comparison.
- Compared the isolated .81 scan method and .82 in the same client without the 500 ms display cache. After one warmup per type, the median of seven paired calls was 59.02 vs 0.057 ms for FE, 58.92 vs 0.058 ms for engine and 85.66 vs 0.032 ms for Warp. Both versions returned all-zero raw arrays on that copied client, so this times controller lookup with the existing display fallback. Matched visible FE, engine and Warp module rows between the two fresh-world captures. In a second client fixture with the true server bounds and one client-only Mk8 in FE and Warp, both scans found a Mk1 and Mk8. FE median fell from 77.94 to 0.65 ms, Warp from 10.73 to 0.13 ms. No sustained FPS claim. The standard client still only has a single point for the room bounds. Follow up with a menu-scoped bounds sync.
- tools/test-newworld-instance.ps1 -PendingCurseForgeScan verified 319 pins, 312 active JARs, quests and KubeJS after installation. tools/build-curseforge-package.ps1 -OutputDirectory dist/maintenance produced New-World-development.zip with SHA-256 4d696eed00cd3748f1ac496e7fe3debad78950963df885123625767f73924a73. Verified both custom JARs, CC Tweaked, 30 chapters and the shared tablet files. No test tools, worlds or logs shipped.

### Failed

- The first repair covered only display_table blocks. In ctov:village/mushroom/jobsite/mechanic two display_shelf blocks also use the display_table entity and legacy Item.Count. Covered both blocks in the final build.
- EMI alias errors and a third-party update check warning persist. The main log still reports missing tag references from SC Guns and GeodeJEI, also present on .81. The standalone KubeJS script logs and the recipe count are separate checks. Jade and Immersive Portals logged one Raycast too far in each rapid-jump test. At GUI 3, task pop-ups temporarily obscure the top right of the tablet. The scripted five-route sequence forces world generation in a single server tick, causing a long stall. No failure of the five arrivals or sampling checks.

### Not tested

Normal unassisted gameplay, long-session FPS, dedicated server, multiplayer, personal saves, laptop and CurseForge catalogue refresh.

## Next executable step

On the desktop use the installed profile, check the tablet and lower matrices at normal GUI scale, process one foundry batch and try a normal portal crossing. If returning to the laptop on .80 later, first back up that closed profile and confirm the file delta before installing the 24 shared changes and latest core. Keep personal worlds separate.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Tablet](2026-12-28_desktop_tablet.md) · [Handoff](../HANDOFF.md)
