# 2027-01-02 — REDDRAGON07 — Doorway and electronics

Status • Verified for the scope below. Separate Survival checks on two copies. Stage 12 partial.

Branch • `main` from `9b6e18d36f91dadbcb87429de22afd1aa9fb9613`

| Build | Bytes | SHA-256 |
| --- | ---: | --- |
| NewWorldCore-1.21.1-NeoForge-0.5.115.0-alpha-doorway.jar | 9222307 | `4800a38daeee4b979bf010d039f43d59f1465f7c53e7e38a53064f18291243d6` |
| DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar | 4775735 | `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048` |
| Previous NewWorldCore-1.21.1-NeoForge-0.5.114.0-alpha-lifedeck.jar | 9219563 | `4dfb45c5682c8725b084279d8f8085ba3052770cadfad9465bef0c589168a36b` |

## User goal

Continue from the first pours through electronics and prepare for the first Köz flight. Keep the original pacing. Skip crew management and naming.

## Starting state

Desktop New World .114 passed the strict instance check. Clean main, fetched and pulled fast-forward only. The laptop is paused. The [previous field test](2027-01-02_desktop_field.md) found the excavated exit. The desktop game directory is `C:/Users/suley/curseforge/minecraft/Instances/New World`.

## Decisions

- Only transit and the initial placement may search for terrain or create a platform. Leaving a landed ship checks nearby floors at the actual door altitude first, then one step up or down. It rejects an unusable exit before moving the player or marking them away.
- Preserve the tour, life deck access, recipes, quest IDs, dependencies, payouts, time and FE budgets. Keep the three optional tour stops deferred until the player finishes the layout.

## Changes

- Updated Expedition, Voyage, Doorway, the patch manifest and core, pack-lock, DoorwaySmokeTest and the core build script. Preserved the .114 repository binary in ignored `dist/playable/land115/repo114.jar`.
- Updated the industry, voyage, quests and preflight generators and checks in `tools/chapter1`. Regenerated both FTB language files and 14 advancement descriptions. Added power routing, casing allocation, installed ME component checks and AE2 press guidance. Revised installation, player guides and handoff.
- With the game closed, verified 5,421 files in `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-door115-20270102-125148`. Replaced the desktop core and 16 text files only. All 5,403 hashes across 12 personal saves and 31 WorldEdit schematics still matched. Verified all 16 installed text hashes. Strict `tools/test-newworld-instance.ps1` passed with NeoForge 21.1.268, 320 pins, 312 active JARs, FTB, KubeJS, JEI and portal settings.

## Verification

### Passed

All in-game tests below used the separate `dist/playable/Field115` client, Normal Survival, commands disabled and 20 ticks/s. An input driver used movement, the game menus, regular tools and allowed expedition actions. No item grants, advancement grants or time changes. Both copies reuse previous progress. Earlier testing included terrain inspection and a backup restore. These timings do not estimate an unaided first playthrough.

| Save | Result |
| --- | --- |
| Field114B • seed 270102114 | Identical door at (216,67,88). Two .115 exits at (217,67,88), both followed by a return. Örüntü ran for 5 minutes and produced four boards. Two lava-powered runs in the installed PMW setup took the iron ingot count from two to six. |
| Bench115 • seed 881122 | Separate [earlier checkpoint](2027-01-01_desktop_pace.md) with metals. Switched the FE node to output, reconnected the cable and ran the Powah orb. Two energized steel unlocked Yoğunlaştırma. Received two phase crystals in 8 minutes, then six ME boards in 5 minutes. |
| Bench115 • AE2 | Crafted the Inscriber and both presses. Ground Certus and smelted the dust. Printed five gold circuits and five silicon pieces, combined with redstone into five logic processors. One processor yielded six automation boards in 10 minutes. Verified the stored advancements, FTB tasks and quests for the acceptor, cable, drive, terminal and electronics. |
| Bench115 • protections | Returned with ten coal after a four-minute sortie, crafted the coal block, then completed the thermal liner (one dielectric paste, 3 min), gravity anchor (compass, 5 min) and carbon filter (coal block, 2 min). The pre-equip save contained all three, four remaining processors, six automation boards and two phase crystals. The four equipment goals were still incomplete. |

Reopened Bench115 with the final 16 text files. Used the Curios menu to quick-move all three items. Verified the saved slots `nw_air`, `nw_climate` and `nw_field` and the advancement, FTB task and quest flags for `suit_air`, `suit_heat`, `suit_gravity` and `suit_check`. Cleared the workbench after equipping. [Live checklist](../../docs/gorseller/tanik/koz-koruma-115.png) showed 60 seconds of dense gas protection, both other protections ready, 4/4 water, 300 WE, no pearl credit, 14 pearls missing, no drive, no ship meal and no chip. Stored FE was 2,250,000. All 13 KubeJS scripts loaded and the recipe phase had zero failures. Existing AE2 Useful Utilities bookmark mixin and third-party guide warnings persisted.

[.114 shaft](../../docs/gorseller/tanik/kapida-kuyu-114.png) · [.115 same door](../../docs/gorseller/tanik/kapida-zemin-115.png) · [Press screenshots](../../docs/20_Chapter_1_Kurtarma.md#ilk-mantık-işlemcisi)

- `tools/build-newworldcore-geology-patch.ps1` passed including the new smoke test for door priority, negative altitude, a deep shaft, steps, and all 144 positions blocked.
- Ran `python -B -X utf8 tools/chapter1/quests.py` followed by `check.py` against the built core and exported audit, and `check_compat.py` against the export. 261 quests, 695 IDs, 203 locks and 34 gated outputs checked.
- `tools/build-curseforge-package.ps1` produced `dist/playable/land115/package/New-World-development.zip`, 13,192,170 bytes, SHA-256 `0ce20d042bf2d601a0cf2509746496a10c475e07f9e000269dfcb47b9294303b`. Checked CRCs across 1,152 entries, both fork hashes and all 16 revised text files.

### Failed

Reproduced .114 exit at (218,10,90), 57 blocks below the door. It reused terrain search in an excavated column. See the corrected runs above.

### Not tested

Uninterrupted new-player route, blocked exit on a live ship, cold ore-first PMW startup, first jump and return on this save, dedicated server, laptop and manual import of the ZIP remain open.

## Next executable step

Continue on a disposable copy of Bench115. Use one phase crystal for Warp stability and keep the second for the chip. Verify propulsion, installed drive, reserve, first Köz journey and return. Record the ship and energy state after each leg.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Preflight](2027-01-02_desktop_preflight.md) · [Handoff](../HANDOFF.md)
