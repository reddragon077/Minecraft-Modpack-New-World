# 2026-12-28 — desktop — Bridge

Status: desktop tests run, laptop player acceptance pending
Branch/commit: main from b4e009a69596b758a406065601bd9546ff21c690. Locate this changeset with git log -1 -- .codex/conversations/2026-12-28_desktop_bridge.md
Build: NewWorldCore-1.21.1-NeoForge-0.5.79.0-alpha-bridge.jar (3,787,395 bytes), SHA-256 7f65cb926953e3d32612118dabb9be5326154396a3fd511952d33c00189a80de
Doctor: DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.20-ProjectE.jar, SHA-256 b9354c7407fd9831e14b2c0f81925871b205e8221c9919e1af2122d32790a1b6

## User goal

Equip the three recovery rooms, introduce AE2 and Replication aboard the ship before the first excursion and issue permanent upgradeable Quantum armor plus four interchangeable upgradeable tools.

## Starting state

The laptop player tried the .78 rooms and saw empty shells. Older automated room checks placed controllers separately. The desktop clone started clean on main. The two machines share Git history. Development and builds stay on REDDRAGON07.

## Decisions

- First-time survival players must complete the bridge lessons. A field return, bench, grid or ongoing excursion in an existing crew save preserves clearance. Offer a repeat tour without locking that player out. FTB reads the same server milestones. Reward claims are optional.
- Opening N → Sefer and the real AdvancedAE equipment menu starts the walkthrough. Visit the actual ME, Replication, structure radar and mining stations in order, then return to the entrance. Proximity counts. No item transfer or completed excavation is required.
- Bound Quantum armor uses the normal armor slots. Preserve existing equipment by delaying delivery until enough slots are free. The four unbreakable tools can be replaced by crafted items. The laboratory takes one matching research board in the off hand for each step from stone to iron, diamond and netherite. Tool loss follows normal death rules.
- Install one 1k cell only in the empty bridge drive. A first-run test exposed 163 diamonds and 136 coal in the original template. Only the exact six-slot stock of a newly created starter ship is cleared before inserting the cell. Existing networks are never cleaned.
- Keep the Doctor build and mod pins. Operate legacy ARS equipment placement only for nearby, loaded, recognizable empty stations. Skip occupied positions. The older decorative shell stays in place.

## Changes

- Player classes under src-patches/newworldcore, build-time pinned AE2 dependencies, patch manifest, pack-lock and owned JAR. BridgeTraining, ExpeditionKit and RecoveryRooms handle the new server paths. ExpeditionStatus and PlayerShipScreen expose live steps, replay, armor controls and charging.
- KubeJS startup registrations, four panel/controller sprites, three furnished ARS templates, advancements and FTB pages. Generators and checks under tools/chapter1. Updated player guides, active roadmap and handoff.
- Preserved .78 core d1934c2a7c50027bbacbc491143ab21e4c59b34be88d02116ee03bf1ae099180 before replacement. The desktop updated 60 shared files plus one core after checking every previous file. Backup at C:\Users\suley\curseforge\minecraft\Backups\NewWorld-bridge-20261228. No player world opened.

## Verification

### Passed

- Java 21, NeoForge 21.1.268. tools/build-newworldcore-geology-patch.ps1 completed with the existing smoke suites. No test mod is in the shipped JAR. The separate test profile added a private probe to the 313 active JARs.
- quests.py and rooms.py ran twice with identical outputs. check.py --export against the server registry checked 156 project items, the 16 tool variants, armor, room equipment, 33 gated outputs and the starter material paths. FTB loaded 4 groups, 30 chapters, 124 quests. All 344 previous graph IDs remain among 361. Saved IDs and advancement references matched. Recorded the 32 observed FTB rewrite pairs.
- Fresh single-player survival test with Turkish UI. KubeJS loaded 4 startup, 2 client and 5 server scripts. 309 recipes added and 35 removed with zero failed recipes. An empty 1k cell, four locked equipment slots, four tools, the helmet menu, the first FTB page, denied early landing, four physical stations and entrance clearance were observed. Replaying the tour preserved unlocked doors.
- The actual ARS placement API installed all three rooms with controllers, each passing the closed-room check without injecting any furniture. Three service panel interactions were handled, including a 4,000 FE transfer. Verified the initial lab gate, field distances and five route and sample tests using scripted movement and seeded prerequisites.
- A disposable copy of a progressed .78 test world retained clearance, routes, skills and the template inventory. The test removed earlier manually added controllers to reproduce the original empty shells. An occupied panel position was skipped. Three empty bays then received matching equipment. Issuing the kit twice yielded only four tools. All four tool names survived three transitions each at one card per step. Pickaxe stone speeds reached 6, 8 and 9. Death and respawn restored four bound stacks including a named helmet. No harness failure.
- After closing Minecraft, tools/build-curseforge-package.ps1 produced dist/bridge/New-World-development.zip (SHA-256 de57d7b6d0dbabcacdf32450038792dec045bee23d4976fa8c34fde1b71255b5). CRC, 30 chapters, 60 shared files, two owned JARs and CC Tweaked verified. tools/test-newworld-instance.ps1 -PendingCurseForgeScan checked 320 pins, 313 active JARs, quests and scripts. Launcher catalogue refresh remains unverified.

### Failed

- Pre-release test exposed the template stock noted above. Retest passed. The first packaging attempt hit the running-client guard. Packaging succeeded after the test exited.
- Nonfatal third-party version check and recipe import warnings remain. They did not block startup or the checked project recipes.

### Not tested

- The player's actual world, full survival resource gathering, a complete unassisted metal casting run, all upgrade cards, other mods' equipment swaps, team progression and multiplayer protection. No test assumed creative or administrative actions are restricted.

## Next executable step

On the laptop with the game closed, back up the current profile and saves and verify the fast-forward. Check old quest progress, free inventory space and the installed room equipment. Use N → Sefer → Gemi turunu tekrarla. In a separate new survival world, try a deposit and withdrawal, examine the Replication terminal and walk the tour without commands.

## References

[Previous release](2026-12-28_desktop_logbook.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Guide](../../docs/21_Tanik_Sefer.md)
