# 2026-12-31 — REDDRAGON07 — extended ship kit

Status: verified on desktop for the cases listed below

Branch/commit: main, following `53a15cf6f9a216ffbdd119555e223e7a01462abb`

Build: `NewWorldCore-1.21.1-NeoForge-0.5.98.0-alpha-outfit.jar` · 4,700,776 bytes · SHA-256 `6735375e5141ea29b4d22abf6d6ab228fa11107233a2ed0d1ff97080a8a51815`

## User goal

Make the 36 additional concepts on sheets D, E, F, G, H and S available in game. Leave the actual ship layout to the player.

## Starting state

Clean main matching GitHub on the desktop, .97 and DoctorWhoMod 5.8.22, 18 original fittings. Laptop sync remains paused.

## Decisions

- Keep one inventory entry per part with native states for details. Use the existing Güç research and require an existing handbrake for F3. Let the player switch styles with an empty main hand. Only the nameplate uses a custom text renderer.
- Automatic lighting samples each loaded interior once per second. It never debits energy. The chair, wall cabinet, cable tray, pipes and Witness cradle are decorative. Keep the templates and player saves intact.

## Changes

- Added InteriorKit and ShipLights. Updated ShipDecor, BridgeRenderer, ResearchStages and the patch manifest. Added outfit.py and updated decor, hardware, shipkit and check in tools/chapter1.
- Added the optional nw_dekor2 gallery to structures/nw_kit and the pack whitelist. Updated the lock, mod listing, guides, both readmes, roadmap and handoff. Six captures from a disposable game.
- Preserved .97 and the lock locally before replacement. Verified 5,404 backup files under `C:/Users/suley/curseforge/minecraft/Backups/NewWorld-decor98-20261231-154438` including 12 saves, 30 schematics and both custom JARs. Deployed only NewWorldCore and nw_dekor2. The 5,403 other files still matched their original hashes.
- `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge.jar` unchanged · SHA-256 `8387bb710118d7d9ed2bf5787bb2d161512817312251d5682568b0291573a048`
- `nw_dekor2.schem` SHA-256 `58189b407d0c6e40fea3080c50cef5ebfa0d44dada4d88b81f7bb4ba2aa910b4`

## Verification

### Passed

- `tools/build-newworldcore-geology-patch.ps1` from verified .57 and `shipkit.py --write`. Existing 28 layouts stayed byte-identical. New models cover 628 states across 138 distinct block models. Checked for duplicate shaped recipes including mirrored patterns within NewWorldCore.
- In a disposable NeoForge client, WorldEdit pasted 1,003 non-air blocks with all 36 new parts and four original fittings. All 54 were in the Turkish creative tab. The local probe checked 648 placement contexts, 750 shapes with rotation and mirror round trips and 54 pickaxe loot tables. Passed tests for E3/G1 joining and disconnecting, E4 redstone, G6 climbable tag, two-block half cleanup and no upper loot, F4 and S5 cycles, S1/S2 switching to fixed styles and back.
- Server audit found 281 shaped recipes. `check.py --core ... --export ...` passed including 231 quests, 203 crafting locks, 236 project items and ingredient closure. `check_compat.py --export ...` passed with 30 active and 15 optional integrations. Six KubeJS server scripts loaded with zero errors. No errors for the new models.
- `tools/build-curseforge-package.ps1` produced `dist/community98/New-World-development.zip`, SHA-256 `77e7315d22f5467cc8d235d915755218393844d288124cab4ce88933e15557e3`. CRC, manifest, 29 schematics and two custom JARs matched. No worlds, logs or test mod included.
- Full `tools/test-newworld-instance.ps1` passed after CurseForge refreshed. 316 pinned add-ons, 308 active JARs. All 29 public layouts matched on disk.

### Failed and corrected

- First test showed protruding bezel corners and cloudy seedling glass. Recessed the frame with four corner returns, cleared the pods and realigned the doorway and cable tray. Fixed an overlapping sample placement caught during generation. Captured the revised models in a second run.
- The initial profile check reported a stale launcher count. Repeated the complete check after indexing. Existing third-party resource and update-check warnings appeared on the test copy.

### Not tested

Live flight or alarm transitions and arrival planet updates, brake actuation, anvil text after reload, manual survival balance, shaders and laptop. No personal game save was loaded.

## Next executable step

Face south on an empty creative test copy and run `//schem load nw_dekor2` followed by `//paste -a`. Check the optional interactions above aboard a disposable ship. Wait for the player's layout before revising templates.

## References

[Roadmap](../../docs/12_Gelistirme_Yol_Haritasi.md) · [In-game gallery and controls](../../docs/Kopru_Dekor.md) · [Previous fittings](2026-12-31_desktop_decor.md)
