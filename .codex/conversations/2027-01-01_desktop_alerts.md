# 2027-01-01 — REDDRAGON07 — First field trip and ship notices

**Status** · Verified on the integrated server and deployed to the desktop

**Branch** · main from `f21e47fb61a353522f51a0c2e37970c5e313067f`

**Builds**

- `NewWorldCore-1.21.1-NeoForge-0.5.108.0-alpha-alert-session.jar` · 9,146,619 bytes · SHA-256 `b3220fde9ba22450e0442955fa0db12debc33f29a62e7d2c0b6d60541c406304`
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` · unchanged · SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Continue the saved plan from the desktop. Follow the interrupted order with a ration test, and advance the existing Stage 12 play checks.

## Starting state

Clean main, desktop .107 verified. Used disposable copies of the [completed order](2027-01-01_desktop_me_restart.md) with a local observer. No personal save, client settings or world layout used for the test. The ship's exterior in this fixture is in Köz. The player visited Yeryüzü through a test teleport. This exercises a cross-dimensional link.

## Decisions

- Track alert sequences by login on both sides. A dimension swap or a replacement player discards incomplete payloads and pending notices. A fresh connection clears history and cooldowns. Preserve alerts for the same ship and isolate different ships.
- Keep existing save data. Positive values in the tablet's last-seen field represent legacy game ticks. For Unix milliseconds, compute age once against server time, send negative seconds offset by one and advance using the client's monotonic clock. Zero means unknown.
- Keep translations in the display layer. Preserve the raw IDs and user labels. Keep mining-zone selection, fuel and flight outside the alert change.

## Changes

Updated PlayerAlerts0720, PlayerDiscoveries0650, HudText, their smoke tests, patch manifest, project JAR and lock. Updated the roadmap, technical overview, player and sync guides, screenshots and handoff. Left the laptop paused.

## Verification

### Passed

- On .107 in survival, withdrew one actual ME sandwich (64 → 63). The observer set water to 100, the five nutrients to 50 and the meal counter to zero. Sneak + Use aboard with full hunger gave 67/68/62/65/61. On a safe platform the movement bonus was +3% through second 89 and zero at 90. Two empty geology scans produced no discovery notice.
- Without sprinting, drinking or accelerating the game, the 60 and 15 second warnings appeared. Automatic recall occurred on support update 480. Water reached 69, diet 57/58/52/55/51 and suit dust 90 from 10. Seven seconds aboard restored support to 56 and paused the diet and water clocks.
- Ran `tools/build-newworldcore-geology-patch.ps1` from the pinned baseline. Ship, discovery, travel, favorites and snapshot tests passed. Ran `tools/build-curseforge-package.ps1`. Verified CRC, 320 pins, 29 schematics and both SHA-256 values inside the archive.

- Final .108 on a fresh copy, normal tick rate. Two 48-block structure surveys each found Exploration Mushroom and Tower Main. The two geological scans both verified natural zinc at 568,20,456 (8 matches from 59 checks, L3). Logged one structure, one geology and one critical drive notification. Sequence IDs 10, 11 and 5 were identical before and after `/sefer don` at second 88. The history screenshot shows one line per discovery. The observer exited normally after 101 samples.
- GUI scale 2 and 3 at 1600×900 showed Çinko Yatağı, 781 remaining, and 781/781 in Mining. Last seen advanced from 8 to 25 seconds. The two small HUD images are from the preceding .108 test. The desktop build supplied the history, geology and mining images.
- Ran `tools/chapter1/check.py --core <jar> --export <audit>` and `check_compat.py --export <audit>` on the final client's export. Passed 231 quest checks, 203 recipe locks, 9 JEI station categories, 132 recipes, 11 ship preparations, 13 seed pairs and 31 active compatibility checks.
- With the game closed, verified 5,405 backup files in `NewWorld-alerts108-20270101-151851` including 12 worlds, 31 schematics and the two installed project mods. Replaced the single .107 core. All other 5,404 files still matched. The first strict catalogue count was transient during launcher indexing. Repeated `tools/test-newworld-instance.ps1` with no skip flags after indexing and verified NeoForge 21.1.268, 320 pins, 312 active JARs and the exact final hash.

### Failed and retested

- .107 replayed one critical drive warning three times and one discovery twice. Changing dimensions had reset the client cursor. .108 keeps the cursor and the server history for that connection.
- An initial .108 observer assumed one sample per support update. After synchronous terrain loading it saw 452 remaining on sample 26 and stopped. Repeated with the observed support, diet and water counters checked together. The full-length timing test is the separate .107 run.
- The first two-scale comparison found a saturated 2,147,483,647 timestamp. The added decoder test initially replaced the favorites fixture before its assertions ran. It now runs separately after those assertions.

### Not tested

Dedicated server, co-op, actual reconnect, natural walk from the hatch, changing research level, low WE, full buffer, death, a new planet flight and an exhausted deposit in the UI. The observer places safe platforms near natural structures and the deposit. For the Mining view it sets only the mining phase dimension and chunk to the selected body. No ore is added or mined.

## Next executable step

Use a test copy to take one powered matrix offline and restore it from the normal control. Compare the notice and resolved history before the remaining [Stage 12 checks](../../docs/18_Ship_Alerts_Runtime_Kabul.md). Keep the next survival route on Yeryüzü.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Timer](../../docs/Nano_Vizor.md#bir-sandviçle-sekiz-dakika) · [ME cut and reload](2027-01-01_desktop_me_restart.md)
