# Multi-computer workflow

GitHub `main` is the canonical source for New World. Each computer keeps two local endpoints:

1. A Git clone used for versioning and collaboration.
2. A CurseForge instance used to launch and test the pack.

## Approach in 0.5.117.0

With the game closed, back up the profile. From .116 replace the core, both FTB quest language files and nine files under `kubejs/data/newworldcore/advancement/chapter1/` (`locker.json`, `clay_mix.json`, `pmw_base.json`, `patterns.json`, `casing_p.json`, `wire_p.json`, `rod.json`, `quartz.json` and `charger.json`). From the first .117 installation, update both quest language files and the eight JSON files after `locker.json`. If the first pour update is already installed, update both languages and only the last five JSON files. Preserve the ship, inventory and personal schematics. Verify the active JAR and lock. Never sync the test worlds, local driver or flight recordings. Laptop sync remains paused.

## Return flight in 0.5.116.0

Back up the closed profile. From .115 replace only NewWorldCore with the locked build. Do not copy the test world or test driver. Keep earlier migration steps for older profiles. Check the estimate under **N → Sefer → Köz hazırlığı**. The laptop remains paused.

## Safe door exits in 0.5.115.0

Keep one locked NewWorldCore JAR. Update both quest language files and the Chapter 1 advancement descriptions. Keep the .114 field update including `kubejs/server_scripts/echo.js`. Back up worlds and schematics first. No world conversion or new bridge template is needed. Laptop sync remains paused.

## Life deck in 0.5.114.0

Install the locked core together with the chapters, both language files and Chapter 1 advancements. Preserve the player's worlds and schematics. A fresh ship receives three stations on the middle deck. Older ships keep their layout. The former stove reward is now one honey bottle with the same claim ID. The tour route stays unchanged until the final interior is ready. Laptop sync remains paused.

## Preflight in 0.5.113.0

Laptop sync remains paused. Deploy the pinned core together with the FTB chapters, both language files and chapter 1 advancements. Keep each machine’s saves, schematics and player data. On .114, check the full canteen at the sink. See [Kurulum](Kurulum.md).

## Station 11 fieldwork in 0.5.112.0

Laptop sync remains paused. Keep the core, chapter order, both languages and advancement tree together. Follow [Kurulum](Kurulum.md). The shared site positions and drawers are saved in the Overworld. Keep each world's own data when upgrading. Never copy the test save over an existing world.

## Diagnostics and Station 11 in 0.5.111.0

Keep laptop sync paused. When requested, use the [upgrade list](Kurulum.md) for the two chapter files, two language files and two advancement files with the locked core. The first research order needs the field record. On board, players with console, lab or grid progress receive the record automatically. Preserve saves and hand-built decks.

## Clone recovery in 0.5.110.0

Laptop sync stays paused. For a requested upgrade from .109, follow [Kurulum](Kurulum.md). Back up saves, schematics and existing files first. Pair the locked core with the NeoSync config, FTB bridge page, both quest languages and the three new advancements. Keep DoctorWhoMod 5.8.22 and the existing NeoSync 1.7.8. No new layout or save is required. Test on a copy only.

## Expeditions in 0.5.109.0

From .108, close Minecraft and back up the instance, including the old skill definitions. Replace NewWorldCore and copy `kubejs/data/newworldcore/puffish_skills/categories/sefer/definitions.json` together. Update the server and client together because the timer uses new bit widths. Existing saves keep remaining seconds and skill IDs. Check F6 and N → Sefer aboard. Laptop sync remains paused.

## Ship alerts in 0.5.108.0

From .107, back up both project JARs, worlds and schematics with Minecraft closed. Replace only NewWorldCore and verify its hash against the lock. Test one field discovery and the return aboard in a separate copy. Keep the current DoctorWhoMod and ship layout. Laptop sync remains paused.

## Ship automation in 0.5.107.0

Replace just NewWorldCore from .106 with the game closed. Back up worlds, schematics and both forks first. Keep the Minecraft, NeoForge, AE2 and DoctorWhoMod versions pinned. Inventories live in the ship dimension. Empty them before a downgrade. Use a disposable copy for the [ME terminal test](Gemi_Mutfagi.md#ae2-ile-64-sandviç). Laptop sync remains paused.

## JEI station pages in 0.5.106.0

From .105 only NewWorldCore changes. Back up both forks, saves and schematics with the game closed. Replace the core, keep JEI enabled and verify the whole instance. Use the recipe key on Köprü Sandviçi and the uses key on Sefer ocağı. The station pages are read-only. Laptop sync remains paused.

## Galley and hydroponics in 0.5.105.0

Keep laptop sync paused. When authorized to move from .104, close Minecraft and back up saves, schematics and both forks. Replace the core and install the four locked files for Farmer's Delight, Corn Delight, Mysterious Mountain Lib and Storage Delight together. Keep DoctorWhoMod 5.8.22. Wait for CurseForge to recognize the files before refreshing a lock from the launcher. Older installations also need all intervening changes. Use the full profile verifier. Existing ship layouts do not need another paste.

## Balanced meals in 0.5.104.0

Laptop sync is paused. A future approved upgrade from .103 changes only NewWorldCore. Preserve the existing nutrition history and field timer. Check **N → Voyage → Nutrition / Canteen → Diet effects** in a survival copy. At full hunger the suggested food works below 80 aboard, and at 25 or below in the field.

## Nutrition in 0.5.103.0

Laptop sync remains paused. An approved update from .102 requires only NewWorldCore. Keep the existing diet, hydration and meal history in the save. Check **N → Voyage → Nutrition / Canteen → Diet effects** on a survival copy. Effects pause aboard the owner's ship and resume on departure if the deficiency remains.

## Nano visor in 0.5.102.0

Laptop sync remains paused. A later approved .101 upgrade needs only NewWorldCore with the game closed and the usual backups. Check **N → Voyage → Nutrition**, the new Water slot and the remappable drink key on a survival copy. Keep personal key bindings, layouts and saves out of Git.

## Planet conditions in 0.5.101.0

Laptop sync remains paused. For a later requested update from .100, with the game closed, back up the worlds, schematics and two custom JARs. Only NewWorldCore changes. Keep the current Curios, Mekanism and DoctorWhoMod pins. Use a copy of a survival crew world to test **N → Sefer → Çevre** and the six lab studies. No extra scripts or layout changes are needed.

## F1 helm in 0.5.100.0

On a verified .99 profile, back up the worlds, schematics and two project JARs while the game is closed. Replace only NewWorldCore. Leave the original TARDIS console in a loaded part of the ship. Each existing F1 can operate it without replacing a block or pasting a schematic. The desk stores no copy of the screwdriver or destination.

## Connected ship surfaces in 0.5.99.0

For a .98 test profile, close the game, back up saves, both project JARs and WorldEdit work, then replace only NewWorldCore. Keep the existing DoctorWhoMod and both galleries. No new loader, resource pack, world migration or schematic paste is required. For older profiles also review the intervening updates below.

## Extended ship kit in 0.5.98.0

With Minecraft closed, back up the saves, both custom JARs and the WorldEdit folder. From .97 replace NewWorldCore and add `structures/nw_kit/nw_dekor2.schem` under `config/worldedit/schematics`. Verify the 29 public layout hashes and both custom JARs against the checkout. Keep the original gallery and all player files. The new gallery is opt-in.

## Interior fittings in 0.5.97.0

From a verified .96 installation with Minecraft closed, back up saves, both custom JARs and the WorldEdit folder. Replace only NewWorldCore, then install `structures/nw_kit/nw_dekor.schem` under `config/worldedit/schematics`. Check all 28 public layouts and both JAR hashes. Preserve personal files. The sample is optional and requires no world migration.

## Tanık instruments in 0.5.96.0

Only NewWorldCore changes on a matching .95 profile. Keep DoctorWhoMod 5.8.22 and all 27 layouts. Close Minecraft, back up the existing forks and saves, and verify both hashes against `pack-lock.json`. The .95 bridge test world can be reused in a copy. On the radar choose **Yükseltmeler**. On the route computer inspect **Uçuş planı** and **Sıçrama dizisi**. Check an entire sweep close to the navigation wall.

## Native displays introduced in 0.5.95.0

Keep the desktop as development host. The player paused laptop sync. Follow [the current handoff](../.codex/HANDOFF.md) before using an older note. For a .94 profile, back up the saves, schematics, settings, two forks and two retired mods with the game closed. Apply both new forks and the changed files together. Preserve personal schematics. Check the 27 public schematics and run `tools/test-newworld-instance.ps1`. The launcher catalogue can lag behind the file checks until CurseForge refreshes.

## Historical workshop update to 0.5.84.0

REDDRAGON07 is the active test endpoint. Keep the laptop untouched until requested. With the game closed, back up the saves and changed files, archive the .83 core outside mods and use the core pinned in pack-lock.json. Apply the changed KubeJS files, FTB book and config/emi.css together. Merge only the viewer settings from that CSS into a personalized file. Preserve options and maps. The ARS charge applies on the server and the display mixin on the client. Both endpoints need the same core. Check tools/test-newworld-instance.ps1 after the first launch. No third-party pins changed.

## Compatibility update to 0.5.83.0

REDDRAGON07 is the next player test machine. Keep the laptop unchanged until requested. On a closed, backed-up .81 or .82 profile with matching pins, archive the old core outside mods and install the current NewWorldCore. Copy the 68 recipe files in the aeallpattern, emijeicompat, justenoughbreeding and scguns directories under kubejs/data. Merge the two disabledWarnings entries from config/immersive_portals.json into the local equivalent, preserving unrelated settings. Retain enableWarning and the indirect loading radius cap of 6. No third-party pins change.

For a future .80 laptop update include the 24 shared tablet files described below as well. Use the same core build on both ends of multiplayer for the extended matrix menu. Verify the instance with tools/test-newworld-instance.ps1. See the [compatibility checks](../.codex/conversations/2026-12-28_desktop_compat.md) before changing a JEI, EMI, Mekanism or portal pin.

## Tablet files introduced after 0.5.80

For Tablet .81, build on REDDRAGON07. On REDDRAGON, close the game, back up the profile and saves, then fast-forward a clean main. Compare the shared files under kubejs and config/ftbquests/quests and the shared config/distraction_free_recipes-client.toml with .80. Preserve player data, local options and maps. Archive only the verified .80 NewWorldCore outside mods. Install the current core and changed shared files. Keep the same Doctor and third-party JARs. Check one active core, 319 pins, 312 active JARs, 30 chapters and 127 tasks. See the [handoff](../.codex/HANDOFF.md) for build hashes.

## Previous Logbook update from 0.5.77

Desktop builds and verifies releases. Laptop runs the player tests. Close the game, fast-forward a clean clone, back up the local profile and verify the copy. Apply the new core and shared changes in `kubejs` and `config/ftbquests/quests` together. Preserve the Doctor fork, options, map, player data and worlds. All third-party pins are unchanged. A .77 world can continue. Verify the profile again after the launcher indexes the new build. The exact FTB save rewrites are recorded in `tools/chapter1/ftb-rewrites.json`.

## December 28 migration from older versions

Back up local saves and close CurseForge fully before replacing instance metadata. Use the [Create-free pack and AE2 file list](maintenance/2026-12-28-echo.md). Import the new archive into a clean profile or reconcile the exact pins. Applying only the shared files leaves stale Create JARs behind. Do not launch a legacy save in place.

After restarting the launcher, run the read-only check against the correct local endpoint from the repository root.

```powershell
$machine = Get-Content -LiteralPath .\machines\laptop.json -Raw | ConvertFrom-Json
.\tools\test-newworld-instance.ps1 -InstanceRoot $machine.curseForgeInstanceRoot
```

Use `desktop.json` on the desktop. Expected result is NeoForge 21.1.268, 319 managed entries and 312 active JARs. Check REMI is disabled, and set the JVM locale flags described in the migration guide. No saves, launcher metadata or credentials belong in Git.

## Repository contents

- `manifest.json`: CurseForge-compatible, pinned project and file IDs.
- `pack-lock.json`: exact addon list, filenames, enabled state, and available hashes.
- `config/`, `defaultconfigs/`, `kubejs/`: shared pack behavior.
- `mods/NewWorldCore-*.jar` and `mods/DoctorWhoMod-*.jar`: the two project-owned fork builds.
- `machines/`: non-secret connection records for each development computer.

CurseForge resolves third-party files from `manifest.json`. Only the two project forks are in Git. Since .95, `externalMods` is empty and the packaging script needs no external download. Preserve an offline backup of the old profile and saves before removing CC and Advanced Peripherals. Do not restore these from stale launcher entries. The standard .94 monitor locations migrate on world load. Custom builds and inventory items from both removed mods can disappear.

The 30 November 2026 maintenance baseline is NeoForge 21.1.268, 271 CurseForge mod entries (one disabled), eight resource/shader entries, one Modrinth mod and two custom forks. Keep Sodium 0.8.12 and Forgified Fabric API 0.116.14 for the pending world-level Portal check; do not use Update all to overwrite those holds. See `docs/maintenance/2026-11-30-mod-updates.md`.

## Normal workflow

Before work:

1. Check the branch and working tree. Preserve local changes; reconcile them before pulling. With clean `main`, fetch and pull fast-forward only.
2. Read `.codex/HANDOFF.md`, `.codex/project-memory.md`, and the newest record listed in `.codex/conversations/INDEX.md`.
3. Compare the registered instance with the repository first. If runtime installation is needed, close the game, preserve known-good files/backups, review the scope and use `tools/apply-to-instance.ps1`. Documentation-only updates do not require a new build or broad runtime/config apply.
4. Launch and test through CurseForge.

After a successful change:

1. For tested runtime changes, inspect the scope of `tools/refresh-from-instance.ps1` and pass the registered machine name (`laptop` or `desktop`). Reconcile source/config differences; do not overwrite newer canonical work blindly. Documentation-only changes can be made directly in the repository.
2. If inventory changed, regenerate the readable inventory with `tools/update-mod-list.ps1` so it stays aligned with `pack-lock.json`. Do not churn locks/manifests or produce a new JAR for documentation-only edits.
3. Review `git status` and the diff.
4. Commit and push to `main`.

Before pausing or changing computers, even when a fix is not yet tested:

1. Replace `.codex/HANDOFF.md` with the exact current state and next executable step.
2. Create a dated summary from `.codex/conversations/TEMPLATE.md` and add it to `.codex/conversations/INDEX.md`.
3. Clearly separate `verified`, `failed`, and `not tested` statements.
4. Commit and push the code and context together. On the other computer, pull before opening or testing the pack.

The Git record stores compact project decisions and test evidence, not raw private transcripts. GitHub `main` is the handoff point; a Codex chat being visible in the same account is not required for continuity.

Do not sync worlds, saves, JourneyMap data, options, accounts, logs, crash reports, caches, or backups through GitHub.

## First setup on another computer

Build a CurseForge import archive with `tools/build-curseforge-package.ps1`, import the generated ZIP in CurseForge, clone this repository, and add a new machine record under `machines/`. Record each computer's actual paths rather than copying paths between machines.

Open the exact clone directory as the Codex/VS Code project (for example `E:\projects\Minecraft-Modpack-New-World`), not only its parent directory. This makes the repository guidance and handoff files discoverable immediately.
