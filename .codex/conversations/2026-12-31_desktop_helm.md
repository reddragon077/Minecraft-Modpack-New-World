# 2026-12-31 — REDDRAGON07 — F1 bridge helm

Status: verified in an isolated desktop client and installed in the closed desktop profile
Branch/commit: `main`, following `00ff70dc20a6b04a58da148408d6ca0f7a21c780`
Build: `NewWorldCore-1.21.1-NeoForge-0.5.100.0-alpha-helm.jar` (8,924,639 bytes) SHA-256 `868adc7bf41c22df230cd686f735653895ee23bac250359c34b06f6d9fc86427`
Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Let the player operate the TARDIS through one right-click panel on the sloping bridge desk. Leave bridge construction to the player and avoid adding physical buttons.

## Starting state

Clean `main` at .99 after fetching and checking for a fast-forward. Desktop CurseForge New World had .99 surfaces and Bridge 5.8.22. The original console held the native monitor and sonic socket. Laptop sync remains paused.

## Decisions

- Leave the physical console intact. F1 uses one registered, loaded console in the owner's ship. It can be hidden behind the bridge or below it. A removed console invalidates the open session. There is no forced chunk load or separate inventory.
- Use the native control path for flight, materialization, shields and other operations. The action is checked again on the server. Changing the destination or landing settings invalidates a pending launch. Hull and flight have separate confirmations.
- The centre and wings work individually. Sneak with the main hand empty to change their shape. Existing schematics and worlds require no conversion.

## Changes

- Added `Helm.java` and `HelmPanel.java`. Connected the F1 interaction in `DeckBlocks`, `DeckMenu` and `DeckScreen`. Shared the travel estimate in `PlayerNavigation0690`. Added the usage hint in `InteriorKit` and `tools/chapter1/hardware.py`.
- Updated `tools/chapter1/check.py`, patch manifest, custom core, lock, mod list, READMEs, changelog, installation and bridge guides, screenshots, roadmap and handoff.
- Verified 5,405 files in the pre-install backup `NewWorld-helm100-20261231-195646` including 12 saves, 31 schematics and both project builds. The previous .99 core hash was `a72a04ec407c0314c4cd39e4deb5af96e39d6215c0c02f4c9e09e9116573d301`. Only the desktop core changed.

## Verification

### Passed

- Built with Java 21 via `tools/build-newworldcore-geology-patch.ps1`. Smoke checks passed. Ran `tools/chapter1/check.py` and `check_compat.py` against an in-game export. Compared all 29 control roles on both Toyota and Imperial against the 35 F1 actions. Verified 231 quests, 203 recipe locks and 54 fittings.
- Selected an isolated NWReload copy in a NeoForge 21.1.268 client. The Toyota console was 48 blocks below F1. Checked tour locks before simulating tour completion and unlocking the door in the creative fixture. Reopened a wing with the sonic screwdriver in the main hand. Stored and retrieved it from the console. Opened the native monitor and navigation terminal. Changed monitor pages, brake, door, light, fuel harvesting, master shield and the six shield options.
- Exercised dimension selection, position resets, random target, coordinate steps, all three axes, orientation and vertical scan. A changed target invalidated the first confirmation. The next confirmed Yeryüzü flight went from (-279, 80, 6) towards (-259, 80, 6) and landed at (-259, 77, 6). The 103 WE estimate matched the actual decrease from 300 to 197. Removing the original console in the disposable copy disabled F1 and a stale action left the brake unchanged.
- On a fresh copy, the centre section opened with the sonic tool in hand. Waited out the 300-tick confirmation window and tried the expired request. The hull stayed landed. Fresh confirmations dematerialized and rematerialized the hull at (-279, 80, 6) with WE still at 300. The native return reset the destination to the current location.
- Verified the development archive and project hashes, 285 gameplay data files and all 29 public layouts. After installation the other 5,404 backed-up files matched. The full `tools/test-newworld-instance.ps1` check passed with 316 pinned add-ons and 308 active JARs, including the launcher catalogue, quests, KubeJS and JEI.

### Failed

- An early build lost right-click to the native sonic tool. Resolved by prioritizing only F1 and retested with the tool in the main hand.
- Immediately after replacement the launcher catalogue count was stale. The full check passed after CurseForge refreshed it. Unrelated third-party log warnings remain.

### Not tested

- F1 interplanetary round trip with survival progression, Imperial controls in a live world, map and banner selection, room rebuild, multiplayer and personal worlds.

## Next executable step

In an isolated survival copy with the engine, research and chip prerequisites satisfied, fly to the first unlocked destination through F1 and check the return, costs and normal restrictions. Preserve the original console and the player's layout.

## References

[Bridge operation and screenshots](../../docs/Gemi_Donanimi.md#köprü-konsolu) · [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Previous desktop build](2026-12-31_desktop_surfaces.md)
