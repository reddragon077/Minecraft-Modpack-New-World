# 2026-12-30 — desktop — Donanım Güvertesi

Status: verified in isolated single-player profiles, installed on RedDragon07
Branch: main from eafcc80
Build: `NewWorldCore-1.21.1-NeoForge-0.5.89.0-alpha-deck.jar` (4010387 bytes) SHA-256 `b8eb806fb1644847e5de302fc88ef97f28e7d2f0ba1199bc2971a8f49f408e4b`

## User goal

Implement the other equipment concepts, provide a new standalone inspection world, let the player decide the bridge layout in WorldEdit. Reuse the existing ARS destroyer for switchable, named stops.

## Starting state

Clean desktop main matched origin. .88 installed with both lab schematics. Eight saved worlds. [Previous tests](2026-12-30_desktop_workbench.md).

## Decisions

- Cancel the separate transit machine. Main-hand Tanık with an ARS reclaim block configures a stop. Standard ARS behaviour stays on the original block without the tablet. Only the owner in the same ship can travel. No forced loading of remote rooms.
- Keep CelesTech separate. Avoid editing the existing bridge, coordinates, ship tour or migration. The template footprints 11×11 + 9×9 + 7×9 total 265 blocks. The new shells total 75 across three rooms. Capacity and usable area depend on placement and modules.
- FE and WE rates and the ME/synthesis discounts are initial balance choices. The standalone creative gallery waives energy. Real ship panels require a ship. No sleep system, atmosphere or radiation simulation in this change.

## Changes

Fourteen NewWorldCore blocks and recipes after grid research, event-driven life support, archive and bridge interfaces, matrix instrumentation, three compact shells, [nine schematics](../../structures/nw_deck/README.md), [game captures](../../docs/Gemi_Donanimi.md) and the .88 lab pair. Room data is stored per dimension and bound to the specific block entity. Distance is rechecked at confirmation.

Desktop backup `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-deck-20261230-114301`. Eight worlds (4893 files checked), previous JAR and chapter script. New save `New World - Donanim .89 TEST` in the New World profile, title `New World - Donanım Güvertesi [TEST]`. No personal worlds or probe files in Git. Clean test archive and designs under `E:/projects/New-World-Tasarim`. Laptop unchanged.

## Verification

### Passed

- Built via tools/build-newworldcore-geology-patch.ps1 from pinned .57. Smoke tests passed. tools/chapter1/check.py and check_compat.py against the .89 single-player export passed. 175 project items, 80 custom locks, 231 quests, 64 essence outputs, no identical crafting inputs for equipment.
- Fresh survival ship in isolated NeoForge. Read 11 WorldEdit files. Paste/undo of nine additional templates at four rotations (36 passes). All three 5×5×5 controllers scanned and integrated. The star chart opened the archive. Bridge handbrake changed state and was restored. Galley cooked potato.
- ARS configuration opened, 15-block route worked. Replacement at identical coordinates rejected the old target. Same route quotations 675 FE / 7 WE, 608 / 6 and 507 / 5. Total bank delta includes passive consumption.
- Standalone creative world saved and reopened from a six-file clean copy. Spawn (0,201,15), Tanık in hand, eight bays and three matrices. Tablet trip to Matrisler, toggle, wheat harvest (scheduled ticks invoked directly), filling a flask, poison removal and healing. Final build repeated the trip, life-support and switch checks. A typed Turkish name (Kıç Bölüm) saved through the actual screen packet without enabling a disabled stop. No test inventory changes copied back.
- CurseForge override ZIP CRC, matching core and script. Eleven equipment schematics plus two pre-existing bridge files. test-newworld-instance.ps1 -PendingCurseForgeScan passed with 317 pinned add-ons and 310 active JARs. Gallery data and asset links checked across 24 tabs.

### Observations and limits

- No owned ship messages from the original survey resolver are expected in the isolated Overworld gallery. Launcher catalogue refresh is separate from file verification.
- No test of old-room teardown, low-energy rollback, distant chunks, shared crew, natural wait duration, interplanetary flight using the smaller rooms, or migration into personal saves. The preview has no TARDIS.

## Next executable step

Inspect the gallery and collect player placement decisions. Test future geometry against a copy including the tour, wiring and ship travel before changing any default layout. [Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md).
