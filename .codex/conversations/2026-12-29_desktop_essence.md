# 2026-12-29 — REDDRAGON07 — Foundry, JEI and Replication matter

Status • Desktop integration verified. Survival and laptop playtest open.
Branch • main from `046766afebe542f9efe34f9f25903b6f1d74c22b`

- `NewWorldCore-1.21.1-NeoForge-0.5.86.0-alpha-essence.jar` (3923094 bytes) SHA-256 `e1f299d90f25e01a151e31da454fb62fa58b1e8e1860f278eebccdda085e2272`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.21-Voyage.jar` (4781299 bytes) SHA-256 `cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc`
- [Void Miners Remastered 2.0.3](https://www.curseforge.com/minecraft/mc-mods/void-miners-remastered/files/9335344) · project 1418153 · `VoidMinersRemastered-1.21.1-2.0.3-NeoForge.jar` · SHA-1 `8be21e4cc732c14d6300e2a20c3dcb7765c6e5a2`. Keep third-party binaries out of Git.

## User goal

Make Productive Metalworks selectable in Multi Builder Tool, expose recipes from FTB Quests and add a Void Miner whose output supplies the Replication economy. Desktop builds, laptop tests. The user approved a backed-up laptop update with the game closed after desktop verification.

## Starting state

Voyage .85 had only a direct floor shortcut for the ship foundry. Inventory checks were exposed as advancement objectives. The post-flight branch had no Void Miner. Existing saves and the .85 launcher settings must survive.

## Decisions

- Keep the compact seven-block foundry and controller upgrade path. The dedicated native plan takes the same server-side payment and research checks in all four rotations. Other plans keep native behavior.
- Keep the primary task IDs and old advancement evidence. A material icon must be an FTB ItemTask. A ship visit, research or an installed machine still needs an event. Optional ingredient links never charge the player.
- Use the 2.0.3 extractor on surfaces after Köz with IE steel, a PneumaticCraft PCB and a pattern board. Disable solar recipes and replace the entire mining table. Eight solids unlock in stages. Keep ore and crystal drops out. Craft the crystals and last storage upgrade component from earlier output. Grant no new route around research or the scanner allowlist.

## Changes

- `tools/chapter1/{workshop,quests,pages,voyage,check}.py`, observed FTB rewrite pairs, generated SNBT and advancement JSON, `kubejs/assets/mbtool/lang` and both `void_matter.js` scripts. The pack manifest, lock, mod list and two-pin build instructions follow the new core.
- `BridgeWorkshop`, `FoundryPlanMixin`, `WorkshopEvidence` and `ResearchStages`, the mixin and patch manifests, native NBT, inventory evidence and build script. The new core is the only replacement fork. Preserved the old binary separately before switching.
- README, changelog, docs 08, 12, 19, 20, Known Issues and handoff files. Worlds, helper probes, credentials, local launcher and third-party mod files stay outside Git.
- Closed-game desktop backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-vein-20261229-143411`. Seven save folders verified byte-for-byte. Zero conflicts, 16 additions, 1 removal and 34 replacements in the test profile. No player world opened.

## Verification

### Passed

- `tools/build-newworldcore-geology-patch.ps1` with the pinned baseline, Java 21 and ASM 9.8 passed its smoke tests. Separate NeoForge 21.1.268 test worlds used a local test harness and supplied prerequisites. The last run exited normally. KubeJS startup, client and server had zero errors, 402 recipes added, 441 removed and zero failed.
- The Turkish native chooser showed Productive Metalworks and Gemi Dökümhanesi as the single match among 41 blueprints for `productive`. Direct calls to the native builder refused a pre-study request and accepted four rotations with payment.
- FTB registered 192 item tasks, including 23 optional links. The crafting table task click opened JEI RecipesGui. The seven components were visible on the kiln task. Simulated saved table evidence credited progress from 0 to 1 after dependencies opened without a table in inventory. Allow the server poll to run.
- The real Rubetine controller recognized 20 frames and 9 panels over an open shaft ending in bedrock. With accelerated ticks it consumed 330,000 FE over 1,100 ticks, completing one 1,000-tick cycle. Earth and Metallic both appeared across runs. Eight real Disintegrator block entities consumed one solid each. Internal tank amounts were Earth 4, Metallic 2, Organic 3, Living 2, Precious 1, Nether 1, Ender 1 and Quantum 1. All eight were blocked from scanning and permitted for disintegration.
- `python -B -X utf8 tools/chapter1/check.py --core mods/NewWorldCore-1.21.1-NeoForge-0.5.86.0-alpha-essence.jar --export dist/playable/s86e/audit` and `tools/chapter1/check_compat.py --export dist/playable/s86e/audit` verified 231 quests, 600 IDs, 64 exclusive drops, 72 crafting outputs in nine tiers, 62 named recipe locks and the 30 + 15 compatibility checks and 23 guide categories.
- `tools/test-newworld-instance.ps1 -InstanceRoot <profile> -PendingCurseForgeScan` passed 317 pins, 310 active JARs, JEI, portal and script checks. `tools/build-curseforge-package.ps1 -ExternalModsDirectory <mods> -OutputDirectory dist/vein/release` produced a local zip with SHA-256 `b6f6d5f0b60fbeb33b3b2e7365af76dea8b560b63d7ab799bb279b81414d825c`. CRC, exact manifest pairs, custom hashes, 33 chapters, both scripts and disabled web config verified.

### Failed

- First probe used a nested output. The 2.0.3 codec rejected it even though the recipe summary showed zero failures. Top-level item, count and weight corrected all 64 records. Check actual KubeJS errors and exported output IDs.
- Early synthetic chooser checks ran without a synchronized tool in the selected slot. Retested after the inventory settled in the final isolated world. A short dependency wait also missed an evidence poll. The longer test succeeded.

### Not tested

Human placement in a furnished survival ship, an existing player save, network transfer to external matter tanks, upper-tier sustained throughput, full campaign and multiplayer remain open. Launcher catalogue refresh is independent of verified disk files. Unrelated third-party resource warnings remain.

## Next executable step

After publication sync only a closed laptop profile using the prior FTB rewrite pairs and a verified rollback. In a copy, click an item under Görevler and test the tool chooser after Metalürji. Carry seven parts, place at X 3 Y 109 Z −30 and pour. After Köz, run the first surface miner at 300 FE/t and send its solids to the ship.

## References

[Previous record](2026-12-29_desktop_voyage.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Handoff](../HANDOFF.md)
