# 2027-01-01 — REDDRAGON07 desktop — Clone deck and recovery

Status: `verified` for the single-player fixture below
Branch/commit: `main` / base `7473a637a9d86134d470829b2eea52b6533f8e6f`. Use `git log -1 -- .codex/conversations/2027-01-01_desktop_clone.md` to resolve this change.

- `NewWorldCore-1.21.1-NeoForge-0.5.110.0-alpha-recovery.jar` (9162132 bytes) SHA-256 `812abefed6b30448cc682f637a13a86b34d5c107f6516f64179bb49fb305b052`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` (4775735 bytes) SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Teach the existing deck cloning devices, respawn in a clone, and take the TARDIS back to the last death to retrieve dropped equipment.

## Starting state

Clean fast-forward main. Desktop .109 passed the strict check on NeoForge 21.1.268. The supplied ship already has three powered NeoSync 1.7.8 constructors at X −1, 0 and 1 / Y 124 / Z 14. Natural bodies did not request automatic transfer. Original sample damage was 19.5 health.

## Decisions

- Keep NeoSync responsible for the actual transfer. Arm only personal ready bodies on the crew deck for ordinary survival with keepInventory off. Sample damage now uses 2 health before armor and the low-health warning is on.
- Record the last death per crew member. Tag dropped entities with a unique loss ID and give them at least 18,000 loaded ticks. Pickup of one matching item earns the optional lesson. Items remain vulnerable to lava, the void, and other players.
- The player controls the trip. Review the landing spot, WE and brake, then confirm within 15 seconds. Preserve the old flight target on preview. Check the server-side record, ship, origin, price, chapter and pad again. Use normal flight and engine validation. Do not move drops, build a platform or force a character death during play.

## Changes

- NewWorldCore player sources CloneRecovery, Expedition, DeckMenu, DeckScreen, HelmPanel, PlayerShipScreen and Voyage. Patch manifest, build classpath, tracked build and pack lock updated. No extra third-party JAR.
- NeoSync config, chapter1 generator, checks, accepted FTB save rewrite, bridge page, two language files and three advancement files. Earlier quest IDs preserved. Player docs include an actual test capture.
- Before updating the closed profile, verified 5,409 files in `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-recovery110-20270101-163515`. After deployment, verified all seven changed runtime files and 5,404 unchanged hashes across 12 saves, 31 personal WorldEdit schematics and DoctorWhoMod. The launcher briefly reported an old catalogue count. After its refresh, `tools/test-newworld-instance.ps1 -InstanceRoot "C:/Users/suley/curseforge/minecraft/Instances/New World"` passed without exceptions, 320 pins and 312 active JARs.

## Verification

### Passed

- Built with Java 21 using `tools/build-newworldcore-geology-patch.ps1` and the approved .57 baseline. `python -B -X utf8 tools/chapter1/check.py --core <locked jar> --export dist/playable/clone110b/audit` and `check_compat.py --export dist/playable/clone110b/audit` passed. 234 quest/advancement pairs, 606 IDs, 95 optional quests. Community ZIP built by `tools/build-curseforge-package.ps1 -OutputDirectory dist/community110`. CRC, 320 manifest entries, 29 schematics, both locked JARs and seven changed overrides verified.
- Separate instrumented single-player survival copies. Constructor use invoked the installed block entity handler. At 1 HP it stayed empty. At 20 HP with the suit, 19.575758 remained just after sampling. The middle capsule finished from ship power and auto-sync armed. Controlled death in Köz consumed the body. Player woke at 0 124 14 with all four bound suit parts.
- Final JAR in clone110b. On a temporary flat test site, death at −211 72 6, old target unchanged until the tablet confirmation click, landing at −207 72 6. WE dropped from a supplied 1,000 to 890. The probe released the brake, invoked the exterior door action and moved the last steps to test pickup. Three Nether Stars recovered. The second death with no spare led to ordinary Overworld respawn, updated the loss ID and retained the suit. Same connection and previous alert entry survived both deaths.
- clone110d supplied only the missing briefing and suit tutorial prerequisites in the test harness. The three new quest IDs and their task IDs appeared under completed in the saved FTB team file. No tour clearance quest was awarded by this branch. Inventory after recovery included three stars and the dose meter. The canteen and carbon filter still lay on the ground. All 272 generator outputs matched the tree after normalizing line endings.

### Failed

- In the first candidate an unloaded quoted chunk blocked valid confirmation. Flight did not start and WE stayed put. Reacquiring and checking the selected column at confirmation fixed it in subsequent runs.
- The initial source audit caught duplicate legacy graph positions. Assigned unique coordinates and reran checks. Generated book positions already used the separate page layout.
- In clone110c pickup completed the one-item condition without all three stars being in the inventory at the checkpoint. Do not infer full recovery from quest completion. The first attempts used a developer save without the helmet prerequisite and could only verify advancements.
- Existing third-party recipe, resource and JEI warnings remain outside this change.

### Not tested

Physical mouse interaction with the capsule itself, the optional F1 tab in a furnished bridge, natural terrain variations and cross-dimension flight, multiple players, hardcore, changed game rules, long-term item survival and real player saves.

## Next executable step

On a separate survival copy, try the capsule by hand and compare the F1 and tablet recovery views. Continue Stage 12 using a real destination with a missing required drive. Leave laptop sync paused.

## References

[Player guide](../../docs/21_Tanik_Sefer.md#klon-ve-kurtarma) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Previous test](2027-01-01_desktop_expedition.md)
