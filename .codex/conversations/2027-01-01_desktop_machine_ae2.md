# 2027-01-01 — REDDRAGON07 — machine automation

**Status** · Single-player ME order verified. Multiplayer acceptance remains open.

**Branch** · `main` from `40a9cd69ede0822abd309536c17c74b993a9c5f2`

**Build** · `NewWorldCore-1.21.1-NeoForge-0.5.107.0-alpha-machine-ports.jar` · SHA-256 `38e6fac9e991c82c5cb572cb9c9a76db933d8272108064105d0419e320f157dd`

## User goal

Automate ship machinery through AE2 and actually order 64 Köprü Sandviçi from an ME terminal.

## Starting state

The [.106 inventory review](2027-01-01_desktop_ae2_slots.md) found temporary trays and manual food interactions. The desktop passed instance verification on NeoForge 21.1.268. Backed up the selected files to `NewWorld-auto107-20270101-120549` and compared 5,405 SHA-256 hashes, including 12 worlds, 31 schematics and both project JARs. Laptop synchronization remains paused.

## Decisions

- Use one saved inventory per ship interior and anchor. A provider inserts valid ingredients and an import bus extracts outputs or returns. Pin one live recipe per hob. Keep the existing manual food path.
- Run loaded machinery with a living online owner. Require the owner aboard for repeat lab operations. Leave initial research, target selection, treatment and installing permanent upgrades to the player. Retain the existing mining routing buffers. The fuel-free Ark has no item process.
- Keep actual station items on menu close. On removal release contents once. Reject stale handlers and simulated writes. Preserve the four active trays per ship.

## Changes

`ShipPorts`, `PortWork`, `PortMenu`, `PortScreen`, removal and radar mixins, shared recipe evaluation, deck and station screens, hydroponics and upgrade supplies. Updated the patch version, lock, release notes, player guides, [ME screenshots](../../docs/Gemi_Mutfagi.md#ae2-ile-64-sandviç) and `tools/chapter1` audit helpers. Test harness, saves and diagnostics stay outside Git.

## Verification

### Passed

- Built with `tools/build-newworldcore-geology-patch.ps1` on Java 21. Built-in protocol and layout checks passed. Ran the full pack in isolated desktop clients using disposable ship copies with one extra test-only mod. No changes to the player's ship.
- AE2 19.2.20 on a powered test grid with a creative AE energy cell, 4k CPU, drive, cell, terminal, processing provider and import bus. Used the client AUTO_CRAFT action and amount and confirmation menus. The live plan used 352 bytes. The supplied 64 each of bread, cooked salmon and carrots went to zero. The CPU became idle, the hob was empty and both server and client reported 64 sandwiches. The four related bag counts stayed zero. A test-only hook counted 64 successful 450 FE charges before the other recipes ran. The ship paid 28,800 FE for cooking, separate from AE network power.
- Tested full output, insufficient power, directional changes, pause button, simulated operations, invalid input and stale connections. Verified the galley selection button opened the slot menu. In a separate batch the handler and work method produced all 143 recipes with prerequisites unlocked for testing. Only the sandwich used the complete ME order path.
- Verified bottled water and empty bucket, full timed wheat growth with seed and glass returns, repeat lab press, refit pickaxe, scanner, WE catalyst, locked first research, manual treatment and rinse returns, and archive supply. Tested material insertion through seven assembled casings and two standalone instruments. Saved and reloaded a test copy with persistent slots and side settings.
- Ran `tools/chapter1/check.py --core ... --export ...` and `check_compat.py --export ...` on the live export. 201 JEI operations, 16 station links, 231 quests and 203 custom crafting locks checked. Compiled the extracted `MachineOrderAudit.java` helper. The original client harness ran the equivalent checks.
- `tools/build-curseforge-package.ps1 -OutputDirectory dist/community107` produced a ZIP with 320 manifest entries, 29 schematics and just the two expected project JARs. CRC and both custom hashes passed.

- On the final build after a reload, confirmed archive paper, an FE matrix module, blocked research input, medical and rinse returns and the directional setting. Three pre-existing mature trays plus a fresh planting occupied all four slots. The next planting waited.
- Compared the embedded patch manifest with the checked-in JSON. They match. No probe or audit classes shipped.
- On an empty test platform, four active trays were allowed. The fifth held all inputs and resumed on releasing a slot.
- Installed .107 on REDDRAGON07 with the game closed. Verified both active hashes with tools/test-newworld-instance.ps1 (320 pins, 312 JARs) and rehashed all 5,404 other backed up files with zero differences.

### Failed and investigated

- The first post-deploy check caught a transient CurseForge catalogue count mismatch. The repeat strict check passed without editing the catalogue or disabling any checks.

- The first four-tray test assumed an empty ship and stopped at its second new tray. Inspected the disposable saved ship and found three earlier planted trays already reserving slots. Used a clean test bed for the second check.
- A first compile needed missing Java class references. Corrected before testing. Review caught a button ID collision with archive result three. Assigned a dedicated ID to G/Ç.
- A repeat test mistook a fixture changed to laboratory housing for a fresh platform and counted pre-existing carrots on the floor. Rechecked the before/after difference on the saved copy. Five carrots were already present, and ten were present after removing a hob with five. The difference was exactly five.
- Existing AE2 Useful Utilities JEI bookmark mixin warning persists. Recipe lookup and AE2 orders worked.

### Not tested

Two concurrent players, dedicated servers, forced chunk unload during a job, in-flight jobs, live datapack changes and long production chains. The tests of the seven casings verified inventory routing, not every possible upgrade installation.

## Next executable step

In a survival copy, connect a second provider for a container recipe. Separate returns from the product bus. Stop the network, reload, restore power and check one delivery with the correct container count.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Wiring](../../docs/Gemi_Mutfagi.md#ae2-ile-64-sandviç) · [Test client](../../tools/chapter1/README.md)
