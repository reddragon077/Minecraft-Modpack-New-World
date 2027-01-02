# 2027-01-02 — desktop — First steel

Status: in progress

Branch/commit: `main` / base `a8369fc9408f5b76956d6b8ec79a0a7be1109b7d`

Build: `NewWorldCore-1.21.1-NeoForge-0.5.117.0-alpha-approach.jar` · 9,225,133 bytes · SHA-256 `57b05e2abdd4e8897aa7cde4f301412af7a5f41405fde66ba3bd5dbde9b53a3a`

Unchanged: `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` · 4,775,735 bytes · SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`

## User goal

Continue the same Survival playthrough at normal speed. Finish the first powered steel line, keep research costs and the existing ship layout, and preserve the sandwich saved for the return. No crew or naming system. Laptop work remains paused.

## Starting state

REDDRAGON07 on NeoForge 21.1.268. Clean main matched origin after fetch and fast-forward pull. Continued the isolated Field115/saves/Voyager116 world, seed 270102116. First pour, paste, eight rods in each orientation and ten bars were already complete. No other save was opened.

## Decisions

- Use exploration rewards as an alternative to mining a geode. One L2 shard can go into samples or L3. The same shard cannot pay for both.
- Three casings, one orb, one starter rod and the first cable batch require 14 horizontal and seven vertical rods. Start with two horizontal batches and one vertical. Nine bars and 18 paste yield 16 and eight. Four more paste remain after basic capacitors. Leave at least one for the thermal liner.
- No recipe, progression, lock, timer, reward, schematic or binary changes. Keep Stage 12 partial.

## Changes

Updated `industry.py`, `journey.py` and `quests.py` under `tools/chapter1`. Both FTB language files still use Turkish quest prose. Five advancement descriptions changed under `kubejs/data/newworldcore/advancement/chapter1` (casing_p, wire_p, quartz, rod, charger). Added recipe and reward checks to `check.py` and updated the tools README. Updated the first pour and recovery guides, install and workspace notes, roadmap, project memory, handoff, laptop prompt and conversation index. The three guide screenshots come directly from this Survival run.

## Verification

### Passed

The private input driver operated a Normal Survival player at 20 ticks/s with cheats disabled. Used ordinary actions, visible resources and player-level pack commands. No item grants, time changes, terrain files, restores or player saves. Times refer to this session only.

- The test harness called for early returns at low health at ticks 3960 and 32076. The first yielded two raw iron. In between, ticks 5073–14136 covered about 7 min 33 s. Brought back another 12 raw iron, three raw gold and seven lapis. The pickaxe II harvested both metals. The field survey registered EXPLORATION PLANT (467,66,419). Paper analysis gave L2 at 14740 and the reward supplied the shard. Four glass and four sand with it produced two samples. A new blast furnace at (−4,124,−26) yielded two quartz.
- An empty casting table received 10 mB of meat when the tap opened, with a separate red layer visible under the metal in the controller. Sneak and use the empty bucket, keep the mold and pour again. No inference about how the fluid entered the foundry. Twelve raw iron produced 24 ingots, one raw gold produced two. The last two iron and a second gold were later cast for the AE2 phase.
- Crafted three casings, orb, 12 cables and starter rod. Connected the branch at (6,110,−29), rod at (6,110,−30), orb at (6,110,−31). Removed the cable at (8,110,−29), used the FE node at (9,110,−29) to select output, replaced cable. A gold and an iron ingot yielded two energized steel. Credit at 28720.
- Density ran from button tick 28933 to award tick 38520, about eight minutes. Continued during a field trip and emergency return. Two phase crystals received. The Charger recipe on the workbench at (−4,124,−23) had all five iron and two copper but no result at ticks 35863 and 36036. ME started at 38549 with one energized steel. Another steel was retained for the Inscriber.
- ME awarded six boards at tick 44540. The same workbench grid returned `ae2:charger` at 44632. See both unedited screenshots `docs/gorseller/tanik/ae2-chpre.png` and `ae2-chpost.png` and `powah-celik.png` in the recovery guide. Claiming rewards after picking up the Charger supplied two quartz and two shards. With one board these produced four Certus at 44781. Powered a Charger on the cable at (8,111,−29). After two single loads at 45491 there were two charged and two plain crystals.
- Used `python -B -X utf8 tools/chapter1/check_progress.py dist/playable/Field115/saves/Voyager116 --require metals kiln pmw_cast patterns casting iron copper red med_scan med_heal paste map gold quartz casing_p wire_p orb rod hotsteel density network charger` after shutdown. All 22 requested objectives passed, 64 matched, zero mismatches. Four waits remain (recover_item → clone_ready, recycle → r_tank, terminal → drive, tablet → automation).
- Generated the 37 pages independently, compared all 302 text files with the repository and checked the five description fields and both FTB language diffs. `python -B -X utf8 tools/chapter1/check.py --export dist/playable/Field115/audit --core dist/playable/pour117/core.jar` passed for 261 quests, 695 IDs and 203 crafting locks. `check_compat.py --export dist/playable/Field115/audit` and six `test_progress.py` cases passed. Temporary audit copies rejected a vertical rod substituted for a horizontal one in the cable, a missing coal and a clay ball substituted for coal. A reordered paste recipe passed.
- Ran `tools/build-curseforge-package.ps1` with the desktop mods as the local source of pinned dependencies. ZIP integrity passed. `dist/playable/steel117/release/New-World-development.zip` has 1,101 entries, 13,195,686 bytes, SHA-256 `6e27d7fac7af8e12409d0fcba8103bc17be8de6272e946ca7e85037d959ef406`. Exactly seven payloads differ from pour117. No save included.
- After the first clean exit, copied the seven files to the isolated test instance and ran `python -B -X utf8 pour117.py run` there. Reloaded the same world, rechecked the ten milestones and both completed studies in the console. All 27 slots in the third barrel matched their pre-exit values. The first barrel held the steel in slot 2, four paste in slot 4 and the reserved sandwich in slot 6. The two workbench captures from the first session have identical input slots 1–9. The registry probe matched 283 sampled recipes on restart. Repeated the live export checks, clean shutdown and the 22-key save check with the same result.
- With Java closed, verified previous file hashes, backed up seven files in `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-steel117-20270102-221134` and copied just the seven text files to `C:/Users/suley/curseforge/minecraft/Instances/New World`. `tools/test-newworld-instance.ps1` verified NeoForge 21.1.268, 320 pins, 312 active JARs, quests, KubeJS, JEI and portal settings. The player instance received no driver or test world.

### Failed

Low health interrupted two excursions. The third brought back no new ores. Do not count the earlier diamond attempt as a confirmed pickup. KubeJS reported 423 added, 471 removed and zero failed recipes. The original session logged 38 ERROR entries at startup, including EMI loading jeimultiblocks without the Immersive Engineering crusher template, the Ecologics pale moss loot table and JEI worldgen caches. These remain outside this progression change.

### Not tested

No completed processor, Electronics, protection chain, full return supplies or Köz trip on this world yet. No dedicated server acceptance, player-world test, translated English prose, manual quest layout review or laptop deployment.

## Next executable step

On REDDRAGON07 from `dist/playable` run `python -B -X utf8 pour117.py run` with the private driver. Use only Field115/saves/Voyager116. Last position inside (−1.50,124,−22.83), health 14.02, food 17, water 100, air 900 s, ship 2,250,000 FE and 300 WE. Exterior (424,75,408), brake released. Powah starter reactor idle. Get food and recover before the next outing. Preserve the sandwich in slot 6 of (−4,124,−21). The same barrel holds four paste and one energized steel. Keep one paste for the liner. The barrel at (−4,124,−19) has 64 cobble, three oak planks, two grid boards, three gold and slots 22–25 containing two plain Certus, two charged Certus, two phase crystals and five network boards. The barrel at (−4,124,−20) holds coal, a bucket, ten starter cables, a spare quartz and four pattern boards. The player has two copper ingots. Do not spend both phase crystals.

Aim for eight iron ingots, three redstone and six planks for the processor. Consider a fresh lava source as the foundry tank is nearly empty. A previous route went via (527,63,397), (545,45,397), (548,38,401), (529,19,401), (512,2,401) to the cave. Look for exposed iron near (489,13,379) and redstone around (497,13,388). Beware of hostile mobs. Make two pistons and an Inscriber. Its quest reward of four iron helps pay for two presses. Use the plain Certus for silicon. Make the logic processor and check Electronics. Keep the seed and timers intact.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [First processor](../../docs/20_Chapter_1_Kurtarma.md#ilk-mantık-işlemcisi) · [First pour](2027-01-02_desktop_pour.md) · [Solo verification](../../tools/chapter1/README.md)
