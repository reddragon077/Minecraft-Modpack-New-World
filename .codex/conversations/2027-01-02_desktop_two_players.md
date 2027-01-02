# 2027-01-02 — desktop — Two local players

Status: verified on the integrated server • Stage 12 partial

Branch/commit: `main` / starting commit `049584323d032bdb952232995088389576bc0a09`

Builds unchanged

- `NewWorldCore-1.21.1-NeoForge-0.5.114.0-alpha-lifedeck.jar` • 9,219,563 bytes • SHA-256 `4dfb45c5682c8725b084279d8f8085ba3052770cadfad9465bef0c589168a36b`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` • 4,775,735 bytes • SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Continue the next open roadmap check after the starter life deck work.

## Starting state

Clean desktop main, fast-forward check current. The .114 starter stations are in the stock bridge. Their final tour stops await the player's layout. Stage 12 had single-player maintenance evidence and an open second-player permission check.

## Decisions

- Use two isolated copies of the desktop profile with synthetic players and an integrated server listening only on loopback. Keep personal worlds, the installed profile and the paused laptop untouched.
- Test a visitor on the current ownership model. The intended shared-ship start needs a separate crew decision before automatic provisioning.

## Changes

- Extended `src-patches/newworldcore/tools/PlayerAlerts0720SmokeTest.java` with two connections, different ship incidents, recipient checks, replacement player continuity, recovery and loss of ownership.
- Updated the roadmap, ship equipment guide, [test notes and screenshots](../../docs/18_Ship_Alerts_Runtime_Kabul.md), project memory, handoff, index and laptop resume instructions. No runtime, lock or save changes.

## Verification

### Passed

- `tools/test-newworld-instance.ps1` on the desktop New World instance verified NeoForge 21.1.268, 320 pinned add-ons, 312 active JARs, quests, KubeJS, JEI and portal settings.
- Compiled with Java 21 against the .114 JAR and ASM 9.8. Ran PlayerAlerts0720SmokeTest, DiscoveryAlertsSmokeTest, PlayerShipLink0680SmokeTest and PlayerOverview0670SmokeTest. All four passed, including invalid-frame rejection.
- Two assisted runs passed. In a disposable save, wait at least 450 guest ticks, confirm distinct owners, grant only the visitor's tour clearance and move both survival players within reach of the first engine controller at (-5,112,-20). Use the block with an empty main hand. Repeat on a complete test service station at (0,170,6). Only the owner opened a valid DeckMenu. Repeat as the same owner in spectator mode and verify neither opens. The server also refused the visitor's actions against the owner's open menu.
- Use the server menu to check the casing, arm and confirm a 12-second test, then reconnect early. Compare server histories, both clients' received events and the HUD. Only the first player received the motor warning and recovery. On the repeat, move the visitor home, lock the brake and set the second ship's target to the Nether with no drive. Restore the local target. Only the second player received the critical drive warning and recovery. Both histories ended with sequence 2 resolved above sequence 1 raised. Both processes exited with code 0 in each run.

### Failed

The first visit failed before the permission checks. The second player had their own ship and the unfinished tour returned them to it. The later runs used assisted clearance and positioning. No progression rules were changed.

### Not tested

Dedicated server, invited crew sharing a ship, manual tour completion, actual flight and an unaided second-seed return trip. The harness and logs remain local. No new release was built.

## Next executable step

Repeat the two-panel checks on an isolated dedicated server when available. For shared play, decide how an invite takes precedence over automatic ship creation, how to handle existing owners and which crew roles can maintain the motor or receive alerts.

## References

- [Current roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md)
- [Life deck](2027-01-02_desktop_lifedeck.md)
- [First jump and return](2027-01-02_desktop_preflight.md)
