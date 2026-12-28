# 2026-12-28 — desktop — Matrix

Status: verified in disposable desktop profiles, player acceptance pending
Branch/commit: main, change following f94a167bac8d169a18aeece86c863e2128338c6c
Build: NewWorldCore-1.21.1-NeoForge-0.5.82.1-alpha-maintenance.jar (3855869 bytes)
SHA-256 c6f881dde32431e78b6d7262d2e7dfe814339cb90fdfa0173a1755384d2fe74d
DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.20-ProjectE.jar unchanged, SHA-256 b9354c7407fd9831e14b2c0f81925871b205e8221c9919e1af2122d32790a1b6

## User goal

Prepare the optimized desktop build for the main evening playtest.

## Starting state

The .82.0 controller lookup was faster, but the raw client counts in .81 and .82.0 were zero. The visible values could come from the fallback based on weighted totals. The isolated test confirmed mismatched room bounds on the client and correct bounds on the server.

## Decisions

- Send only the packed scan origin as four 16-bit values through the current room menu, after the original 22 slots. Use existing sizes, valid outer lengths 5 to 17 and only loaded interior blocks. No new save format or per-tick block polling. Use the same client and server version.
- The nearest-controller lookup stays available for missing menu information. The established fallback still governs unavailable data. Do not change power, crafting, quest completion, ownership or progression.

## Changes

MatrixOrigin, MatrixMenuMixin, MatrixDisplayScan and mixin registration. Added the menu hook check to tools/chapter1/check.py and MatrixOriginCheck.java. Changed only the active core on the closed desktop. Verified the .82.0 archive in Backups/NewWorld-matrix-20261228 and rechecked 4,393 save file hashes against Backups/NewWorld-maintenance-20261228. No personal world opened. No laptop change.

## Verification

### Passed

- tools/build-newworldcore-geology-patch.ps1 and smoke tests, embedded/source manifest match and the 245 signed and partial updates in MatrixOriginCheck. tools/chapter1/check.py --core and --export on both assisted game runs. 193 shaped crafting samples, 156 project items, 33 gated outputs, 367 FTB IDs across 30 chapters and 127 quests. Unchanged FTB rewrite hashes.
- GUI 3 on a copy of an older test world. Menu minimum and maximum matched the server on all three real controllers. Normal FE storage, transfer and reserve counts were one Mk1 each. Warp capacitor and converter each had one Mk1. Temporary client-side Mk8 blocks inside the rooms gave separate Mk1 and Mk8 counts for FE and Warp, without injecting bounds. Medians of seven direct calls were 0.369 and 0.105 ms in this fixture. Eight tablet applications, legacy renderers, home buttons, press, archive, foundry, cancellation and output tests passed. All 21 CTOV templates loaded with 80 valid empty stacks and a real diamond preserved on repair.
- GUI 2 on a fresh peaceful survival world with seed 881122. Matched all five arrivals of the .81 route, including Yankı. No raw air parse or invalid item errors. The separate test mod handled assisted setup and jumps. No test tools shipped. Using the previous JFR profile method on the final build, the sum of allocation sample weights for stacks containing net.newworld was 894 MiB compared to 2,490 MiB for .81. Whole-process samples were 194,709 vs 196,736 MiB. A single scripted comparison includes startup and world generation. It cannot establish peak RAM use or FPS gains.
- tools/test-newworld-instance.ps1 -PendingCurseForgeScan verified 319 pinned entries and 312 active JARs, quests and KubeJS. Verified dist/matrix/New-World-development.zip, SHA-256 417a2b1bcf6568d416df139d3bca05007b2b5131e868db6ad8a446420aa12e27. The desktop already has the update.

### Failed

- The baseline, maintenance and follow-up tests report the same 45 third-party recipe IDs that failed parsing. 25 SC Guns, 14 EMI JEI Compat and 6 Just Enough Breeding. SC Guns and GeodeJEI tag references, EMI aliases and the external version-check warnings remain. These are separate from the project crafting samples. The previous session describes the rapid-teleport diagnostic.

### Not tested

Long-session frame rate, personal campaigns, physical high-tier progression, dedicated servers, multiplayer, laptop and catalogue refresh.

## Next executable step

In the desktop player's normal session check the FE and Warp module tabs, the tablet home key, a foundry batch and a normal portal crossing. Preserve personal worlds. Do not sync the laptop until requested.

## References

[Maintenance .82.0](2026-12-28_desktop_maintenance.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md)
