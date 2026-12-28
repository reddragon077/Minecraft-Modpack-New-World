# 2026-12-28 — desktop — Crew

Status: verified on desktop, laptop acceptance pending
Branch/commit: main, release following 1e2c74948536c19f976b9be156f1c309da9992b0
Build: NewWorldCore-1.21.1-NeoForge-0.5.80.0-alpha-crew.jar (3794803 bytes)
SHA-256 c43b62857c248bc0b4d030ba65a157f3767bee5197555c04b44949e032c510b4
DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.20-ProjectE.jar unchanged, SHA-256 b9354c7407fd9831e14b2c0f81925871b205e8221c9919e1af2122d32790a1b6

## User goal

The player completed the .79 tour in a fresh survival world. Remove the English skill tree, add Turkish skill pages, clear the clutter from the recovery rooms and introduce the lower matrices before the first exit.

## Starting state

Clean desktop main fast-forward checked at 1e2c749. Minecraft 1.21.1, NeoForge 21.1.268, Java 21. Desktop REDDRAGON07 builds, laptop REDDRAGON plays. All test worlds were disposable.

## Decisions

- Keep the Pufferfish engine and integration. Retire only the Adventurer Skills data addon (1397003 / 8010921, SHA1 cab679ae516f2b79d736690c12e8d67d09e2aadb). Keep the same Sefer IDs and logbook source. Five additional pages use independent stat or advancement budgets. No automatic mapping of legacy Adventurer selections.
- Existing clearance credits the three matrix lessons to preserve unlocked FTB dependencies. Replay teaches them without relocking the ship. New starts require all ten steps. Keep installed .79 rooms and contents intact. New ARS placement uses the updated plan.

## Changes

- Core patches in src-patches/newworldcore include CrewSkills, SkillJournal, Expedition, ExpeditionStatus, PlayerShipScreen, BridgeTraining, RecoveryRooms, ChapterOne, ExpeditionKit and ProductionChamber. Updated the embedded patch manifest, project JAR, mod list, pack-lock and manifest.
- Updated the chapter1 generators, checks and FTB rewrite hashes, KubeJS data and Turkish labels, three ARS structures, FTB bridge page and both locales. There are 36 shared file additions or changes. Documentation includes the player guide, chapter, mechanics, progression, foundry and sync notes.
- Saved the previous core with SHA-256 7f65cb926953e3d32612118dabb9be5326154396a3fd511952d33c00189a80de. Backed up the five desktop worlds (4393 files verified) and replaced files under CurseForge minecraft/Backups/NewWorld-crew-20261228. Archived both old JARs outside mods. Personal worlds stayed closed.

## Verification

### Passed

- Java 21 build-newworldcore-geology-patch.ps1 and bundled smoke suites passed. Ran echo.py, quests.py, rooms.py and check.py twice with stable output. check.py --export on each final world checked 156 project items and 33 gated outputs. The crafting probe resolved 192 shaped samples. All 361 prior FTB IDs survive. Both game rewrites have 367 IDs, 127 advancements and the same 32 normalized SNBT pairs. FTB loaded four groups and 30 pages.
- Isolated NeoForge client with integrated server, Turkish UI and a local test harness excluded from release. Both final runs exited normally. Fresh survival test checked the exit lock, station and matrix positions, Y 124 rejection, clearance at Y 128 and replay. Used scripted positioning, granted items, statistics and selected research prerequisites. All three room templates placed in sequence and passed chamber checks. The panels handled interaction and the lab spent 4000 FE charging. Reviewed screenshots. The route probe sampled all five destinations.
- Six categories loaded, seven connected skills each. Checked F6 and journal navigation. Movement, health and digging went from 0.10 to 0.103, 20 to 22 and 1 to 1.05. Spending all seven movement and mining points left zero in both on the next check. Full speed and digging bonuses reached 12% and 25%. Copper print cost 900 FE. Coal and the console hint both returned 13200 FE.
- A copy of an already progressed .79 test world retained Pulse, ship, armor, existing clearance and the old laboratory panel. The panel charged for 4000 FE. Client sneak and jump input moved Y 128 → 124 → 110 → 124 → 128. Between lift rides, scripted positions at the three doorways advanced replay 7 → 8 → 9 → 10.
- KubeJS startup 4/4, client 2/2, server 5/5, zero script errors and warnings on the fresh run. Recipes +309, −35, zero failures. test-newworld-instance.ps1 -PendingCurseForgeScan verified 319 pins, 312 active JARs and shared data. The package built by build-curseforge-package.ps1 contains 891 entries, 30 chapters, three verified override JARs and no harness or saves. ZIP SHA-256 f1299fd7a811b3f76678fdff63af8ba2c6f96696ba840ef857961aac6a781a33.

### Failed

- The first single-row FTB layout extended past the visible screen. Reworked it into two rows and checked the final screenshot. Corrected the stale coal hint. Logs still show third-party update checker, asset path and EMI alias messages. Neither final run stopped on them.

### Not tested

- Laptop deployment and user save, launcher catalogue refresh, all 42 effects individually, manual full-length progression and multiplayer. No world data is in Git.

## Next executable step

After backed-up laptop sync, check F6, N → Sefer → Beceri günlüğü and Gemi turunu tekrarla. Test one newly attached ARS room in an unused slot. Leave existing rooms intact.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [Guide](../../docs/21_Tanik_Sefer.md) · [Previous release](2026-12-28_desktop_bridge.md) · [Handoff](../HANDOFF.md)
