# NewWorldCore geology patch source

The complete historical NewWorldCore source tree is not currently available in the workspace. This directory keeps the expanded-geology delta reproducible without pretending that a decompiled binary is the original project source.

## Current build

For .82.1 use Java 21 and ASM 9.10.1. The build tool accepts `-MinecraftInstall` pointing to the local CurseForge Minecraft Install directory. It reads 1.21.1 and the NeoForge version pinned by pack-lock, with client artifacts already installed. Only the patch classes and resources are overlaid on the verified baseline.

- `VillageTemplateMixin` repairs CTOV mechanic templates when loaded from data packs. Only empty air placeholders on PneumaticCraft display tables and shelves with the display table entity ID qualify. Recheck both block types and all 21 templates if CTOV or PneumaticCraft changes.
- `FETierDisplay.scanClientRoom` delegates to the client-only `MatrixDisplayScan`. The menu now appends four 16-bit words containing the server scan origin. Combine the origin with existing slots 9–11 and count the interior only. Match client and server builds. Keep the 24-block nearest-controller fallback when a menu cannot supply valid dimensions. `MethodIndex` stores reflection metadata per class. Run the build smoke tests and `python -B tools/chapter1/check.py --core <jar> --export <audit>` after a rebuild.
- `ChapterOne` handles lab and archive interactions, non-operator `/nw1`, progression evidence, and rebinds the three original bridge sockets when needed. Ship ownership and chapter data are required. Keep the matching KubeJS, FTB Quests and advancement files with this JAR.
- See [chapter generation and tests](../../tools/chapter1/README.md) and [desktop record](../../.codex/conversations/2026-12-27_desktop_chapter1.md).
- `DepositRuntime` replaces the three legacy chunk-load passes with one server-side generator, saved block positions, and a hook after the mining success branch. The generator never requests neighboring chunks. Missing slices or legacy terrain keep estimates. Use the matching zinc registrations and loot tables under KubeJS.
- `ProductionChamber` registers a server-side interaction on the KubeJS controller. Recipe and room setup are documented in [the room guide](../../docs/08_Production_Chamber.md).
- `PlayerAlerts0720` subscribes to discoveries in linked sessions. Two additional suites cover grouped events and deposit variations. Build checks are separate from runtime acceptance.
- See [the desktop record](../../.codex/conversations/2026-12-27_desktop_playable.md) for tests, backup scope and open issues.

## Earlier patches

- `.72.1-alpha-unified-ship-alerts`: all raw Overview warnings now feed the background history/HUD sampler, not its three clipped display rows. FE/WE thresholds come only from `overview.properties`; offline matrices/BUFFER_FULL follow Overview WARNING severity. Mining energy/wait and telemetry failures are covered; unknown operational faults never falsely resolve. Existing Collection/drive checks remain. Alert wire schema2 uses an int known-mask for 23 kinds; no persistent-save schema change. Basic FE/history/recovery runtime acceptance passed; HUD and GUI reopen confirmed by the user on 2026-09-29. Extended cases remain open. `.72.0` screenshot proved missing FE coverage. See `docs/18_Ship_Alerts_Runtime_Kabul.md`.

- changes Emergency destination in `.71.4` at the user's explicit request: inside the main entrance door, exactly where the normal portal arrives (`getEntrancePosition().relative(getEntranceFacing())`, bottom center and entrance yaw). Requires a live loaded registered door and safe arrival cell; no Teleporter Room or neighboring-cell fallback. The `.71.3` return succeeded in-game at 14:42:25, but its separate room was not the user's intended destination. Door arrival, cooldown countdown and world re-entry persistence accepted by user/screenshots/log; extended runtime cases remain open.

- replaces Beacon with confirmed owner-only emergency return. No Navigation target/route, ship flight, WE or existing discovery writes. Old Beacon request codes are rejected. Normal remote-link range/dimension limits do not disable rescue; ownership and fresh server telemetry still apply.
- persists a 30-real-minute successful-return cooldown in the vanilla/NeoForge PlayerPersisted player compound, including logout/death; offline time counts. Failed/vetoed returns do not charge. Existing cooldown is not reset by the destination update. Loaded chunks, air/solid floor, hazards, world border and collision are checked using the inherited-method-aware chunk helper; no terrain changes.
- passes 15 suites, the actual Doctor entrance portal bytecode contract, and the existing Doctor WE fixture. Adapter tests cover four facings, translated doors, exact bottom-center/yaw, missing/unloaded/blocked/hazard/collision, no fallback, veto and persisted cooldown. External game boundaries are fixtures; runtime acceptance remains separate (docs/17).
- includes accepted `.70.1` per-area persistent successful resource-block counts and confirmed Mining Shield OFF-only STOP; legacy counts remain explicitly untracked. Basic runtime user acceptance passed, broader edge tests remain open.

- adds the `.70.0` read-only Player Mining four-area view: runtime/scan center, resource-only progress, three item/type-slot buffers and routing mode/counters. Separate bounded frames, owner/link/stale guards and live `player-mining.properties`; no controls, buffer binding or chunk loading;
- verifies the mining adapter against actual shipped mining State classes, progress/hazard semantics, inherited chunk-check API, tab navigation, malformed protocol, config and layout fixtures. Build now runs twelve smoke suites plus the actual DoctorWhoMod WE formula fixture; full Minecraft runtime acceptance remains separate;

- recompiles the compatibility helpers under `java/`;
- patches the existing radar scan entry points so installed modded structures are read from Minecraft's live registry and searched through placement math without chunk generation;
- normalizes structure variants into shared discovery families;
- isolates Player Field Survey from geology records and scans actual nearby structure starts;
- selects the FE Matrix `ResourceLocation` registration overload deterministically;
- preserves the verified `0.5.57.0` JAR as its baseline;
- adds eight new data-driven deposit families;
- updates the existing Lead and Uranium physical palettes so those families are shared across installed mods;
- uses a new persistent chunk marker while preserving the older vanilla and Mekanism markers;
- records all template seeds and registry IDs in `patch-manifest.json`.
- upgrades the shared Discovery Database to schema v3 with persistent analysis level and last-seen fields;
- preserves first discovery time and stronger FIELD evidence on repeat observations;
- exposes one synchronous discovery event bus for later Research and Exploration XP listeners.
- enables the Player Survey geological card and routes its reserved mode through a short-range physical-evidence scan;
- verifies loaded deposit-template blocks before recording visited GEOLOGY/FIELD discoveries at the configured analysis level;
- exposes geological field-survey range, delay, result cap, verification budget, and match threshold in `player.properties`.
- adds the read-only Player Overview using owner-resolved server snapshots, shared FE/Warp/engine/Mining/Navigation sources and bounded independent network frames;
- observes actual non-simulated FE withdrawals without changing the original pool operation; counters are transient, isolated by pool/ship, and separate from sampled net FE change;
- supplies `overview.properties` for refresh, stale handling, health thresholds and session-warning rows, with protocol/config/geometry/meter regression tests.

Build with `tools/build-newworldcore-geology-patch.ps1`. The script verifies the baseline SHA-256 before producing a new JAR, then runs the config, field-survey, and Discovery schema/event smoke tests. It also needs matching ASM core and ASM tree JAR paths from the local NeoForge runtime.

This patch must eventually be folded back into the full NewWorldCore source project when that source is recovered.
