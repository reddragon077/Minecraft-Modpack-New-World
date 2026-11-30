# 2026-11-30 — laptop — Portal range accepted

The user asked for a longer view through the two ship room portals. The new Immersive Portals CE 6.1.3.1 settings turn off reduced rendering and raise the destination chunk loading cap from 3 to 6. The reduced mode limits ordinary portal drawing to 16 blocks and renders the destination at one-third of the effective distance. Actual loading also depends on distance to the portal and client performance. [Release source](https://github.com/UpperMoon0/ImmersivePortals/tree/v6.1.3.1).

The original config is hash-verified in `backups/config-tests/portal-range-20261130-01`. The laptop config differs from the previous canonical config in exactly those two fields. Minecraft's view and simulation distances are both 12 in the test profile.

The user confirmed the new range works and reported a slight FPS decrease without a benchmark. The 10:32 log shows the mod loaded its config. From 10:37 to 10:39, the log shows both internal room links (arm destinations near 1000 and 2000) traversed in both directions and the exterior entrance traversed in both directions. The earlier black screen was absent from the user's post-fix corridor screenshots. This evidence covers the laptop single-player session. The local test copy prepared for an automated check was archived after the user completed the in-game check.

For future FPS tuning, compare the current cap of 6 with a smaller cap at the same corridor position. The user plans to keep see-through portals for the two ship room arms. Review the role of the exterior entrance and identify the other portal paths before changing their behavior.
