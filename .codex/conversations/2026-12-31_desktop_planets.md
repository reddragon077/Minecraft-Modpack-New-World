# 2026-12-31 — REDDRAGON07 — Planet conditions

Status: isolated client tests and desktop installation complete, balance pass open
Branch/commit: `main`, following `381efd6cf358d02e8df7d7f388f1ccacc3ecdefc`
Build: `NewWorldCore-1.21.1-NeoForge-0.5.101.0-alpha-planets.jar` (8,962,004 bytes) SHA-256 `dc97d051abb207dc7c9e3528e192bddeba55643741fa14cb473ddc7546393a96`
Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Give the five existing destinations their own gravity, hazards and upgrades. Keep the desktop as the development endpoint. The laptop sync remains stopped.

## Starting state

Clean main, .100 F1 helm installed. Existing crew timer, linked Quantum armor, powered exterior shield, gravity regulator, rinse and laboratory. The physical TARDIS console remains in place.

## Decisions

- Keep the first expedition on Earth unchanged. Personal equipment uses four dedicated Curios slots, without changing the armor. First landing equipment is optional. Three later studies require field samples.
- Gravity affects players and uses a transient modifier. The local regulator wins within the active shield. The surface meter separates local planetary flux, suit contamination and the actual Mekanism exposure. No persistent radiation sources.
- Environmental penalties consume the existing expedition budget. Leave recall available and protect the emergency FE reserve. No new third-party mod, recipe bypass, room or layout change.

## Changes

- NewWorldCore player package — SurfaceRules, Atmosphere, FieldGear, Auxiliary, DeckBlocks, DeckLife, Expedition, Research, StationScreen, PlayerShipScreen, BridgeFeed and BridgeRenderer.
- Updated patch manifest, build script and SurfaceRulesSmokeTest. Updated chapter1 hardware generation, ShipFinishes and check.py. Six 64 px items with labels and tooltips, slots, tags and internal research advancements.
- Player guide and two test screenshots, ship and expedition docs, installation, changelog, readmes, roadmap and sync records. Replaced the pinned project JAR and regenerated the mod list.
- Desktop backup `NewWorld-planet101-20261231-204000` holds 12 saves, 31 schematics and the .100 custom JARs. No personal world was loaded.

## Verification

### Passed

- `tools/build-newworldcore-geology-patch.ps1` with the preserved baseline and Java 21. SurfaceRulesSmokeTest covers gas and temperature boundaries, the 60 s gravity cycle, jump height, recovery and shield override.
- Isolated 1.21.1 NeoForge 21.1.268 client with a disposable crew save. Server research ticks were accelerated and route flags granted only there. Tested the scanner, six completions, 5,000 FE carbon reprint and six correct Curios item/slot pairings. The entry check retained the input. The second gate specifically rejected the frame without an Arşiv sample, preserving the mana steel.
- Survival teleports measured 125%, 65%, 85%, 150% and changing gravity on Yankı. Anchor on Köz gave 112%. A frame on Yarık restored 100% and stopped new dust. Returning to Earth restored 100%. On a simulated landing with powered 3×3×3 devices, 50% inside the field, no gas or cartridge drain, then 125% with drain outside.
- Accelerated thresholds in the test world — heat +240, cold −240, ground contamination 81 and toxins 82 each added one extra second of use. Poison applied, the cartridge emptied and the alert arrived. A rinse cleared dust. At two seconds of remaining support and 85% toxin load the player automatically returned to the ship and began refilling. A direct dose added 0.00008 Sv unarmored and zero with the bound Quantum suit.
- `tools/chapter1/check.py --core ... --export ...` and `check_compat.py` against the integrated server export. 242 project items, 203 crafting locks, 231 quests, 64 essence drops and 30 active compatibility checks. The six lab-only items have no ordinary crafting output. KubeJS reported 422 additions, 439 removals and zero failed recipes. The embedded patch manifest matches the source.
- `tools/build-curseforge-package.ps1` and ZIP integrity, manifest, both pinned JAR hashes and 29 layouts matched. All 285 prior data entries persisted and 15 new entries were added.
- `tools/test-newworld-instance.ps1` and desktop launcher checks. Only the project core changed. The 5,404 other backed-up files matched. The first catalogue check ran before CurseForge noticed the swap. Repeating the full check after the catalogue refresh passed.

### Failed

- The first disposable fixture lacked route permissions. The existing travel lock kept the character aboard. Later trials granted test advancements before travel. The original recipe audit expected only the three legacy items to have no crafting output. It now checks the exact additional six research items.
- The hidden client ignored the initial simulated jump key. A follow-up trial used the client jump method directly. Height went from Y 61 to 62.0699, with jump power 0.455 at 1.5 g. The frame restored normal jump power (0.42). A literal step climb with keyboard input is still untested.
- Existing third-party log entries include a Curios `example` slot and JEI startup timing messages also present in .100. During the transition back to Earth, the worker log contained 11 invalid minecraft:air item entries. A .100 control run with the same disposable seed, coordinates and 307 matching other game JARs reproduced all 11 entries. ItemStack tracing pinpoints ctov:village/mushroom/jobsite/gunsmith, where SC Guns 1.5 GunBenchBlockEntity reads empty slots. This remains separate from the older mechanic table correction. No crash or field module error observed.

### Not tested

Normal progression through all worlds, F1 interplanetary round trip, full wait times, long-session balance, multiplayer, existing personal worlds and laptop.

## Next executable step

On a copy, complete an ordinary Köz expedition. Compare a high landing against a low valley with a carbon cartridge, then return to rinse and inspect the next study. Keep laptop sync paused.

## References

[Player guide](../../docs/Gezegen_Kosullari.md) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Previous helm checks](2026-12-31_desktop_helm.md)
