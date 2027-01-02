# 2027-01-02 — desktop — Earth to first pour

Status: verified in segments • uninterrupted run open • Stage 12 partial

Branch/commit: `main` / starting commit `05540cd1cf4ad580cb69ae171b9452c2dfda6e2d`

Builds unchanged and rehashed

- `NewWorldCore-1.21.1-NeoForge-0.5.114.0-alpha-lifedeck.jar` • 9,219,563 bytes • SHA-256 `4dfb45c5682c8725b084279d8f8085ba3052770cadfad9465bef0c589168a36b`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` • 4,775,735 bytes • SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Drop the proposed crew system and naming. Continue with the next solo checkpoint on the roadmap.

## Starting state

Clean REDDRAGON07 main after fast-forward check. Local owner/visitor test already passed. The installed .114 deck was ready for a fresh Survival route. Laptop transfers remain paused.

## Decisions

- Keep the current ownership, alert recipients, saved data and existing room labels. No new membership, roles or naming step.
- Keep all expedition and research durations, prices, loot and quest identifiers. Keep both starter parts in the locker. Allow a replacement before the first ingot if one is lost.

## Changes

- In `tools/chapter1/{quests,industry,voyage}.py`, clarify the seven locker, horizon, ore, clay, brick, heat and casting instructions. Suppress duplicate vanilla evidence toasts alongside FTB Quests. Regenerated both existing language files and 64 chapter advancements. The English fallback still carries the pack's Turkish quest text. No change to ordinary vanilla advancements or FTB chapter celebrations.
- In `kubejs/server_scripts/echo.js`, preserve the ingot recipe and add `newworldcore:echo/salvage_recovery` with raw iron at the corners, raw copper at the upper and lower middle, glass at the sides and redstone at the center. In `tools/chapter1/check.py`, verify all notification flags, the actual 3×3 slots, unlocked replacement, study gates and reachability without seeding salvage.
- Updated the [field guide](../../docs/21_Tanik_Sefer.md), [casting guide](../../docs/08_Production_Chamber.md), [roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md), [permissions](../../docs/18_Ship_Alerts_Runtime_Kabul.md), handoff, memory, laptop instructions and index. Screenshots come from the isolated client.
- With the desktop profile closed, checked the old contents against main, backed up and installed only the 67 changed runtime files. Local backup under `dist/playable/field114/backup-New World-20270102-053055`. No installed saves, schematics, options or JARs changed.

## Verification

### Passed

- Isolated NeoForge 21.1.268 client on seed `270102114`, Normal Survival, commands disabled, 20 ticks/s. A local test harness automated movement, visible block searches, player interactions, menu actions and allowed Sefer commands. No item, research, advancement or teleport grants. Timings include navigation and idle time. They are test observations, not a player speed target.
- Initial session. Helmet and existing systems, galley, infirmary and rinse checks. Tour clearance at tick 2600. [First exit](../../docs/gorseller/tanik/saha-door.png) via Sefer at 2638, oak return at 3336, field pack at 5580, 32 blocks at 6400. After drowning while collecting sand, recovered gear. Saved at about tick 11550.
- Same save after restart. The 96-block objective completed on dry shore at tick 4980. [Station 11 signal](../../docs/gorseller/tanik/saha-echo.png) solved at 5480. Power gave four boards after two minutes, base cost 25,000 FE. A local engine flight from (1,73,11) to (216,67,88) used 129 WE, leaving 171. On-site survey confirmed L3 iron, 8 matches in 23 samples centered on (216,−24,88). [Ore face](../../docs/gorseller/tanik/saha-vein.png). Metallurgy completed on this branch at tick 28720.
- After a fall and a later death in lava, opened a separate copy of the same world's 05:00 automatic backup from before Metallurgy. Preserved the failed branch. A raw iron input started Metallurgy at tick 157 and it finished at 3740, three minutes at 50,000 FE base. Before completion the recovery recipe consumed four raw iron, two raw copper, two glass and one redstone for one part. Collected lava by bucket from above the flow and returned with the normal Sefer action. The furnaces still needed time aboard after the trip.
- Used 41 fire bricks, five cobblestone, one glass and two parts for the seven pieces. Three black brick blocks and one spare part remained. Multi Builder Tool quick placement over (3,109,−30) completed `kiln` at tick 13280. After the iron sat in the cold controller before fueling, removing and reinserting it in the fueled controller worked. Wait for liquid before opening the tap. Removing the empty mold gave no credit. [Cooling](../../docs/gorseller/tanik/saha-flowing.png) showed 90 mB. [First pickup](../../docs/gorseller/tanik/saha-first.png) completed `casting` at tick 16220. One raw iron and one raw copper yielded two ingots each on the same bucket of lava. Restart confirmed both stacks and completion.
- [Before](../../docs/gorseller/tanik/saha-trail.png) the fix the 32-block title appeared twice. After the fix the Station 11 signal produced one FTB notification. Different tasks, chapter completion and the vanilla iron advancement still appeared independently.
- Ran `python -B -X utf8 tools/chapter1/quests.py`. Verified 60 notification flag changes, seven instruction edits per language and no unrelated JSON changes. The final client loaded 6/6 KubeJS server scripts with zero script errors or warnings. Exported with `ChapterAudit.export` on the server thread. Ran `tools/chapter1/check.py --core <.114 JAR> --export dist/playable/FieldRun114/audit` and `tools/chapter1/check_compat.py --export dist/playable/FieldRun114/audit`. Passed 261 quests, 695 IDs, 203 custom locks, 132 kitchen recipes, 9 JEI station categories and starter reachability. The live serializer is `kubejs:shaped`.
- `tools/test-newworld-instance.ps1` passed before and after installation with 320 pins and 312 active JARs. `tools/build-curseforge-package.ps1 -OutputDirectory dist/playable/field114/package` produced a ZIP with valid CRCs, both matching JARs and byte matches for all 67 files. No saves or test mod in the ZIP.

### Failed

- The door stayed at Y 67 after mining beneath the fallback point. Sefer landed at (218,10,90) instead of the prior (218,67,90). The fallback in `Expedition.land` calls `surface` with a heightmap search that can accept the bottom of a narrow shaft. A later fall into a different shaft was fatal.
- The lava death interrupted the original attempt. The subsequent success used the backup as described above. The initial iron input remained unprocessed for over a minute when inserted before the lava. Isolate input order versus warm-up in a repeat test.

### Not tested

Uninterrupted backup-free route, three optional Station 11 sites, first planetary jump and return in this save, dedicated server, laptop, and manual import of the ZIP remain open.

## Next executable step

Use a disposable copy to compare the two door exits and a nearby surface after mining. Keep underground doors usable. On the existing first-pour save continue into ME and electronics and complete the environmental preparations before the first Köz trip.

## References

[Prior local test](2027-01-02_desktop_two_players.md) · [Life deck](2027-01-02_desktop_lifedeck.md) · [Preflight](2027-01-02_desktop_preflight.md) · [Handoff](../HANDOFF.md)
