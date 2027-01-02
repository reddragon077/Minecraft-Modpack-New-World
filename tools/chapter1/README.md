# Chapter 1 development

## Compare a solo Survival save with the quest book

Wait for the last turn-in to sync, then save and quit. Run this read-only check on a disposable solo test world from the same pack revision as the checkout.

```powershell
python -B -X utf8 tools/chapter1/check_progress.py "<world-directory>" --require metals kiln pmw_cast casting iron copper red patterns
```

The checker expects one advancement file and one matching personal FTB Quests file in the pinned save format. It checks the main task ID, required quantity, task completion and quest completion against the Minecraft advancement. It ignores optional JEI links and reward claims. A partial stack by itself is not a completion.

- `WAIT` means the player earned the advancement while a parent quest is still locked or unfinished. For example, a redstone pickup before the first iron ingot can be stored for later.
- `FAIL` reports a mismatch. Check the prerequisites and allow the server a few seconds to apply saved evidence before investigating.
- `--require` fails the run for any named objective that has not passed, including a waiting or unstarted step. Without this option the check only reports discrepancies in existing progress. A clean comparison alone does not demonstrate a complete playthrough.

Run `python -B -X utf8 tools/chapter1/test_progress.py` for synthetic checks without a world.

## Ship surfaces (.99)

The PowerShell build runs `ShipFinishes.java` on the JDK after `hardware.py`. Only the resulting PNG files go into the resource tree. Keep `finishes.py` in sync with both material lists. It checks image dimensions and the 17 source sprites for each finish. The generator verifies adjoining pixels before packaging.

`ShipSurfaces.java` uses the four face edges in top, right, bottom, left order. A missing diagonal between connected edges selects an inner return on that quadrant. The 16 straight variants and the return cover 47 layouts. Keep standard cube UVs and lock them on rotated cladding. For a visual check, build a 3 × 3 panel across a chunk boundary, remove a corner, remove the next edge and replace both. Also check the reverse side of glass and a differently styled slab.

## Ship kit (.98)

`decor.py` generates A1–C6 and calls `outfit.py` for D1–S6. Match the style counts and placement properties in `InteriorKit.java`. `ShipLights.java` groups loaded lights per interior. `shipkit.py --write` exports both opt-in galleries. Run `check.py --core <jar> --export <audit-folder>` for the recipe locks, generated block states, textures, axis-aligned face overlaps, paired furniture and gallery connections. Check new shapes in a disposable WorldEdit paste.

## Native bridge displays (.95)

The core build consumes its usual verified baseline. `hardware.py` calls `wall.py` for the instruments and `decor.py` for the 18 original fittings and recipes. Keep the block IDs aligned with `ShipDecor.java` and the grid unlocks in `ResearchStages.java`. `bridge.py` strips peripheral classes and Lua after the ASM pass. Regenerate and check the furniture with `python -B -X utf8 tools/chapter1/shipkit.py --write`. Keep the old FTB task IDs when editing the display quests.

To rebuild the second fork in an empty work folder, use Java 21 and a classpath containing the built core, Minecraft and its runtime libraries. Keep `Doctor-5.8.21.jar` as the verified Voyage baseline, with the SHA-256 in `bridge.py`. From the repository root, use the following commands with local working paths.

```powershell
python -B tools/chapter1/bridge.py $voyage "$work/old.nbt"
javac -proc:none -encoding UTF-8 -cp $cp -d $work tools/chapter1/BridgeTemplate.java tools/chapter1/BridgeMigrationTest.java
java -cp "$work;$cp" BridgeMigrationTest
java -cp "$work;$cp" BridgeTemplate "$work/old.nbt" "$work/new.nbt"
python -B tools/chapter1/bridge.py $voyage "$work/Doctor-Bridge.jar" "$work/new.nbt"
```

Check for three anchors and 79 tiles, then load a fresh template and a disposable stock .94 ship. Test all three tablet targets, offline state, brake release, schematic placement and a second login. Never test the migration on the only copy of a player save.

## Previous equipment

Tanık tablet graphics are original. Run `./tools/chapter1/tablet-sprite.ps1` to regenerate the 16 px item from the project root. Check the assembled core with `python -B tools/chapter1/check.py --core path/to/NewWorldCore.jar`. Keep the KubeJS item, recipe and tooltip together. For station changes verify input, card and output transfer, closure and cancellation against a copy of an existing world. Use a visited, surveyed structure without a favourite flag for the archive. Preserve the 600 FTB IDs.

The .88 core build also needs Python 3.12 to stage the five lab blocks, models, names, drops, pickaxe tag and two structure templates. Run `python -B -X utf8 tools/chapter1/hardware.py --worldedit` after a layout change. Commit the two machine-only schematics in [structures/nw_lab](../../structures/nw_lab/README.md). The packaging script copies them into the WorldEdit schematic folder. Check both origins in the installed WorldEdit reader. Validate all rotations, menu invalidation after removal, the single console, tool components and archive prerequisites on a disposable client.

The tablet client uses the pinned FTB Library and EMI JARs beside the skills JAR. The build verifies both against pack-lock. During screen checks keep the inventory sidebar enabled, open the FE controller and a station at GUI scales 2 and 3, and confirm the sidebar stays in the inventory and the recipe control clears the tablet key.

Run from the repository root with Python 3.12. All generated paths are repository relative. The checked-in files go directly into a pack, so players need no Python installation.

```powershell
python -B -X utf8 tools/chapter1/echo.py
python -B -X utf8 tools/chapter1/quests.py
python -B -X utf8 tools/chapter1/rooms.py
python -B -X utf8 tools/chapter1/check.py
```

- Edit the graph in `quests.py` and `journey.py`. Place each key once in `pages.py`. Run the generator twice to check stability. Compare previous FTB IDs before publishing. Keep keys and chapter ID stable. Each key names an advancement and generates stable FTB quest, task and reward IDs. The first parent determines the advancement display. FTB dependencies enforce **all** parents. Optional branches must stay outside the ancestors of `sample_yanki`. A leading `!` on an icon requires an event in `ChapterOne`, `Expedition`, `ProductionChamber`, `BridgeTraining`, `ExpeditionKit` or `RecoveryRooms`. The two locale files intentionally carry the same Turkish story for Turkish and fallback clients.
- Generate five crew pages via echo.py and skills.py. Preserve the original Sefer IDs and point source. Keep the category order consistent with SkillJournal, CrewSkills and the player screen. Verify the upgrade with a .79 save copy, including door permission, Sefer allocations and old consoles. Check a new survival start separately.
- Edit the ARS rooms in `rooms.py`. The two buttons share a solid backing beside the iron door. Each template must have an ARS entry, onward panel and an installed controller on the illuminated center block. Keep a straight passage between the entrance and the next socket. The wall panel faces the controller 11 blocks away and one block lower. Keep the three working blocks against the panel wall. The foundry includes its first blast furnace. Keep the .78 anchor geometry for RecoveryRooms.checkLegacy. No saved-world data belongs here.
- Generate new sprites only when changing artwork with `tools/chapter1/sprites.ps1` on Windows. For route chips use `tools/chapter1/echo-sprites.ps1`. Keep the generated PNGs. Avoid changing binary files when editing text.
- KubeJS startup registration, assets, data, recipes, quests and the custom JAR form one release. Close the game before updating the instance. A data reload alone cannot replace the startup items or the server classes.

## Maintenance regression checks

Use an isolated test profile and the locked CTOV 3.6.4 and PneumaticCraft 8.2.24 builds. On the server thread load the 21 templates matching `ctov:village/*/jobsite/mechanic` through the structure manager. Check `filterBlocks` for both `pneumaticcraft:display_table` and `pneumaticcraft:display_shelf`. Expect 78 tables and two shelves with empty `Item` compounds, all using the display table entity ID. Put a diamond stack into a test tag, reapply `VillageTables.repair`, compare the full tag, and restore the test tag. Never run this on personal saves. Repeat the five test routes on seed 881122 through Yankı (1202, 73, -989) and check for invalid air stacks.

Run `MatrixOriginCheck.java` with Java 21, the built core and the NeoForge client compile classpath to check signed and partial changes in the four extra values. For a matrix change, check FE, engine and Warp on the module page. Verify the normal display fallback separately from a client fixture with the actual room bounds. On .82.1 and later compare the three live menu origins and dimensions with server bounds before placing Mk1 and Mk8 in the interior of the FE and Warp rooms. Do not inject bounds into the menu for this check. Compare all four families and eight tiers against the reference. Keep both test probes and profiler output outside the release.

## Test the AE2 order

Compile `MachineOrderAudit.java` with Java 21 in a separate test client against AE2 19.2.20 and the full pack. Use a disposable copy of a commissioned ship. Supply ship power and keep the owner in the interior. Start with none of the four food items in the player's inventory.

1. Set up the [one-sandwich processing pattern](../../docs/Gemi_Mutfagi.md#ae2-ile-64-sandviç) in an isolated powered grid. Use a 4k crafting CPU, drive, ME terminal, provider and import bus. Leave all hob faces in combined mode. Seed the cell with 64 of each ingredient, close the hob and call `check(player, terminal, hob, false)` on the server.
2. In the ME terminal call `request` once the entry appears. Wait for the quantity screen before calling `quantity`. Once the plan loads, call `start`. Return to the terminal. On the server, count successful 450 FE debits for this isolated job independently of generation.
3. Require 64 debits, `received` on the client and `check(player, terminal, hob, true)` on the server. Fail on timeout after 120 seconds. Never include test classes, credentials or worlds in the player pack.

### Repeat from raw stock

Use a fresh ship copy and the [five processing patterns](../../docs/Gemi_Mutfagi.md#hammaddeden-tek-sipariş). Reuse the four client actions above. The earlier server `check` assumes prepared food, so use these server checks for this scenario.

1. Confirm that all five outputs are craftable, all four trays are empty except one seed carrot apiece, and the controller sees 192 wheat plus 64 each of raw salmon, bone meal, water buckets and glass bottles. Require zero of all five outputs. Inspect water potion components when encoding the two linked patterns.
2. Request 64 sandwiches once. Reject a simulated plan. Keep the owner online and the ship loaded. Observe each tray every server tick and count mature to empty transitions. Sample ME stock and CPU status every 100 ticks. Stock must never exceed total harvests. Allow at least 48 minutes at 20 TPS. A disposable integrated server can sprint after the CPU starts. Do not change growth delays, inject products or advance the clock by skipping ticks.
3. Require 64 delivered on both sides, 64 fresh harvests, one seed in each tray input, empty devices otherwise, 64 empty buckets and 64 empty glass bottles in ME, no residual ingredients and an idle CPU. For this isolated layout expect 64 charges apiece of 100, 150 and 450 FE and 192 charges of 300 FE across cooking and two growth stages. Count the actual successful ship debits independently from ongoing ship loads.

### Cut power and resume the order

Repeat the raw stock setup in a disposable copy. Run as the survival owner. Power the main grid with three coal-fed vibration chambers. Use one chamber and a cell per seed loop. Keep ship FE and the four loops available. Once there is one harvest per tray, record the crafting link ID, grid stock, CPU stock and outstanding items. Close the terminal and disconnect the three main generators. Keep the drive, cables, controller and CPU in place.

Wait for zero stored power and an inactive terminal for at least 100 ticks. Save, stop the integrated server and open a copy of that save. Compare the tray stages and inventories before restoring power. Reconnect the generators, wait for the CPU to rejoin and compare the link and all three counts per item. Ignore apparent empty stock while the drive is offline. Complete the raw stock checks above without sending another request.

For an instrumented client emitting the test-only `CHAIN` events and successful `KITCHEN_FEE` debits, run `python -B tools/chapter1/check_me_restart.py before.log after.log`. The checker reads those two logs locally. It expects the four-sandwich checkpoint, one plan, matching powered snapshots, the server's final inventory checks and client receipt. The regular modpack does not emit these markers. Keep probes, logs and world copies out of the distribution.

## Audit a live registry

`ChapterAudit.java` is a development helper. Compile it with Java 21 in a NeoForge 21.1.268 test harness, adding the package declaration for the harness as needed. After the server and datapacks are ready in a disposable world, call `ChapterAudit.export(server, Path.of("audit"))` on the server thread. This returns the number of sampled shaped recipes which resolve to their own ID. Keep the helper, client harness and exports out of the player profile.

```powershell
python -B -X utf8 tools/chapter1/check.py --export <path-to-audit-directory>
```

The export records one item ID per line in `items.txt`. In `recipes.txt` each row has the result item, recipe ID and type, followed by representative slot IDs. Empty slots use `_`. The check verifies project outputs, laboratory tool IDs, quest rewards and gated recipes. It checks the early Powah and AE2 grids against their actual recipe IDs and serializers. For shapeless recipes, order can vary but ingredient counts must match. It also checks the L2, ME, Charger and Inscriber rewards used for the quartz sample, first Certus crystals and processor presses. Confirm the staged crafting result and actual output counts in Survival, since the registry export does not include stack sizes or player unlock state. Material reachability assumes natural resources and specific intermediate products from machines. Sampling the first member of a tag cannot prove every possible combination or all dynamic recipes.

After changing the quest graph, load a fresh test world. Confirm the first task is visible, a completed reward can be collected once, the archive and mining proofs still work and the saved chapter loads. FTB Quests adds calendar defaults and normalizes SNBT. If this changes a hash in `tools/test-newworld-instance.ps1`, review the differences between generated and rewritten files before recording the new LF-normalized pair. Never accept an arbitrary chapter from a runtime directory.

[Player guide](../../docs/20_Chapter_1_Kurtarma.md) · [Acceptance scope](../../.codex/conversations/2026-12-27_desktop_chapter1.md)

For .77 use journey.py for the expedition journal, echo.py for dimensions and Pufferfish data and echo-sprites.ps1 for item art. The patch builder requires the pinned Pufferfish Skills JAR (-SkillsJar to override the default New World profile). See [release procedure](../../docs/maintenance/2026-12-28-echo.md).
