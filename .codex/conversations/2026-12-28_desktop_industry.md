# 2026-12-28 — desktop — Workshops

Status: verified in isolated single-player tests, player acceptance pending
Branch/commit: `main` from `76da50e672d25e5d2ef92df79925e420a534e583`, release commit contains this file.
Build: `NewWorldCore-1.21.1-NeoForge-0.5.84.0-alpha-industry.jar`, 3880862 bytes, SHA-256 `978691d0537ce58d3cefba6891bd0be505812631570b5521def802f87bd42b57`.
Doctor unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.20-ProjectE.jar`, SHA-256 `b9354c7407fd9831e14b2c0f81925871b205e8221c9919e1af2122d32790a1b6`.

## User goal

Make JEI primary while keeping EMI installed. Expand the mod paths and slow progression. Check recurring memory swings. Require research, FE, WE and materials for rooms. Use the existing Powah starter and Productive Metalworks multiblock. Leave interior design to the player.

## Starting state

REDDRAGON07, CurseForge New World .83, Java 21, NeoForge 21.1.268. Verified the local core against its lock. The desktop instance had one formed but empty Powah reactor in the bridge template. No laptop changes.

## Decisions

- Survival ARS purchases go through the server apply packet. First survey uses horizon, scope, link and glass. Lab/grid records retain access. Powered archive and metal research unlock the other stations. Corridors and standard shapes use a common price table including a size fallback. The ship owner can prototype in creative. Existing structures are preserved.
- Keep native EMI registration. Skip the JEMI runtime replacement, duplicate import and hidden text search. EMI-only views are not ported. The existing installed reactor supplies the ship. No new room, re-layout or Mekanism reactor. Unlit legacy furnaces can stay.
- The panel transfers a single studied raw item for 500 FE before skill discounts. PMW processes it. The panel only retrieves cooled output from a table connected by a tap and a drain. The initial template leaves the assembly area open.

## Changes

- Core viewer mixins, ARS guard, quote, research and station logic under src-patches/newworldcore. Added pinned Powah and PMW including the embedded ProductiveLib to the compile path. Updated pack-lock, project jar and mod list. No third-party pin changes.
- tools/chapter1 generators, checks and FTB rewrite pairs, generated FTB chapters and advancements, engineering skills, foundry NBT, client tooltips and config/emi.css. Updated the profile verifier and player guides.
- With Minecraft closed, verified 4654 save files against the new backup at Minecraft root `Backups/NewWorld-industry-20261228`. Preserved 39 prior files under previous and installed 127 checked files including the core. Stored hashes in verified.json. No player options, launcher settings or personal worlds changed.

## Verification

### Passed

- Ran tools/build-newworldcore-geology-patch.ps1 against the .57 baseline with its smoke suite. Ran tools/chapter1/{rooms,echo,quests}.py, check.py --core and --export, and check_compat.py --export against a live registry dump. Verified 156 project items, 33 gated outputs, 42 crew skills, 30 active and 15 conditional integrations, 23 recipe categories. KubeJS loaded 4 startup, 2 client and 5 server scripts with zero script errors or warnings.
- Temporary probes in disposable profiles used a fresh world. Final run read 32 chapters, 213 quests (109 main, 104 optional) and 541 FTB IDs including all 367 prior IDs. Checked graph connectivity, all item tasks against recipes, old tour IDs, all 34 normalized FTB rewrites after exit. No recipe parse errors or caught plugin exceptions.
- Native JEI overlay, @powah search and crafting recipe screen observed. EMI was disabled, hidden index size zero. ARS mixin guard and tooltip present. Missing research, materials, FE and WE denied. Invalid socket refunded both energies. Lab success debited 5000 FE, 15 WE and six iron. Duplicate refused. Foundry also placed.
- Verified eight starter uraninite, running Powah production and power advancement. A redstone block plus 100000 FE added 10 WE at the initial rate. Observed the PMW console in-game. With fixture inventory, an injected surveyed iron record and a real 1-cell lava multiblock, one raw iron yielded 180 mB. Two pours returned one ingot each and no third. In a separate pass four Mekanism steel ingots yielded 360 mB. A template ingot became an ingot cast after cooling.
- JFR and G1 logging with a 10240 MiB heap, fresh profile, short scripted session. The final four young collections reduced 9555–9568 MiB to 6363–6419 MiB in 38–58 ms, spaced about 29 seconds apart. A 1876 ms explicit full GC occurred at shutdown. Leave user JVM flags unchanged. No long-session leak conclusion.
- tools/test-newworld-instance.ps1 -PendingCurseForgeScan verified 319 pins, 312 active jars, quests, KubeJS, viewer and portal settings. The launcher catalogue itself can lag. Local distribution `dist/industry/New-World-development.zip` passed CRC, changed payload and exclusions checks, SHA-256 `c889d9acbd8d49a99e0d4e04a28665c681973effad5688a9fd62dbc5ef598174`.

### Failed

- The first JEI pass hit an incomplete Smithing Template Viewer trim. Added the same validation used by the EMI adapter. The first PMW probe inserted ore before formation and did not melt. Waiting for the active controller and filling lava first resolved it. No remaining failures of these checks in the final run.
- JEI startup timer, AStages reload, legacy entity icons, GeckoLib animations and some mod loot tables still log errors. No fatal startup error. See [Known Issues](../../docs/Known%20Issues.md).

### Not tested

No personal saves opened. Multiplayer, a full unaided campaign, all PMW metals, long-session memory behavior, and every EMI-only addon in JEI remain unverified. Room design and the future Mekanism reactor are deferred by request.

## Next executable step

Play on the desktop, inspect the power and PMW quests and test one paid ARS room. Record the actual pacing and typical portal travel before changing progression again.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Prices](../../docs/20_Chapter_1_Kurtarma.md) · [Foundry](../../docs/08_Production_Chamber.md) · [Previous test](2026-12-28_desktop_compat.md) · [Handoff](../HANDOFF.md)
