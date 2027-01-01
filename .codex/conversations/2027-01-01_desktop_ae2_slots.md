# 2027-01-01 — REDDRAGON07 — AE2 machine inventories

Status: verified source and installed build, automation pending
Branch/commit: `main` at `c78ab2456f1f4334674bdcc99958be3845ee8343` before this documentation change
Build: `NewWorldCore-1.21.1-NeoForge-0.5.106.0-alpha-station-jei.jar` SHA-256 `5c3eb9d563d32ab64b852b6efebc5a6d2b5674ce0963d26f882ff25918df755d`

## User goal

Determine whether stations hold inputs and outputs. Consider AE2 automation in the design of every machine.

## Starting state

Desktop and GitHub main agreed on .106. Laptop sync paused.

## Verification

### Passed

- Compared the active JAR hash with the repository. Inspected source, capability references in the JAR and registration bytecode with javap. Network nodes and mining have their own item handlers. They do not expose the kitchen inventory.
- Galley.prepare reads the player's main inventory. Its six-slot handler is temporary recipe evaluation storage. DeckLife.give returns products to the player and can drop overflow. The sink, infirmary and rinse unit use player supplies.
- Hydroponics stores crop and growth state. Planting takes supplies from the player and manual harvest returns produce and seed to the player.
- StationMenu uses a per-menu StationSlots tray. Input, card and result availability varies by station. Menu close clears the tray. StationJei describes recipe slots for display.

### Not tested

No live AE2 order or automation test ran in this audit. Existing .106 tests covered JEI and player interactions.

## Decisions

Account for AE2 at design time across all machines. Separate item processing from personal actions such as healing and research authorization.

## Proposed acceptance tests

1. Start with the hob. The GUI and automation must share one persistent inventory per machine. Use a Pattern Provider to supply a processing pattern and an Import Bus to recover the product. Order one Köprü Sandviçi with the panel closed. Verify exactly one output, one FE charge and no player inventory changes.
2. Test a recipe with a returned vessel or tool. Route containers and byproducts separately. With blocked output or insufficient power, preserve the batch without charging, dropping items or duplicating anything. Reopen the world and retry. Check concurrent access by two crew members.
3. Test water bottles and empty bucket returns at the sink. For crops, test seed, water and bone meal inputs plus harvest, seed and glass returns. Maintain light, growth time and four active trays per ship across reloads.
4. Keep research and ship permissions authoritative. Decide which repeat operations can run unattended. Supplying materials alone must never grant research, choose a destination or trigger treatment on a crew member.

## Changes

Documentation only. Updated the kitchen guide, roadmap, handoff, memory and index. No runtime files, saves or ship layouts changed.

## Next executable step

Prototype the closed-panel sandwich order in an isolated test copy when implementation begins.

## References

[.106 verification](2027-01-01_desktop_station_jei.md) · [Player guide](../../docs/Gemi_Mutfagi.md#jei) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md)
